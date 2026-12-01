package name.modid;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Consumable depth warp beacon: right-click in Luna Refuge to warp straight down
 * to the start of the next deeper layer (Moon Mantle -> Moon Core -> Rocc -> Surface),
 * carving a safe 3x3x3 landing chamber while protecting any Exotic+ ores.
 */
public class ItemDepthWarp extends Item {

    public ItemDepthWarp(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        if (!(user instanceof ServerPlayerEntity player)) return TypedActionResult.pass(stack);

        if (!ItemTeleport.isMiningDimension(world)) {
            player.sendMessage(Text.literal("§cDepth Warp Core can only be used inside a mining world!"), true);
            return TypedActionResult.fail(stack);
        }

        ServerWorld sw = (ServerWorld) world;
        boolean inNatura = world.getRegistryKey().equals(ItemTeleport.NATURA_KEY);
        int depth = MineLayer.depthFromY(player.getBlockY());
        int targetY;
        String targetName;

        if (inNatura) {
            NaturaLayer[] layers = NaturaLayer.values();
            NaturaLayer cur = NaturaLayer.atDepth(depth);
            int nextIdx = cur.ordinal() + 1;
            if (nextIdx >= layers.length) {
                player.teleport(sw, 0.5, 63.1, 26.5, 180.0f, 0.0f);
                player.fallDistance = 0.0f;
                sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.9f, 1.25f);
                player.sendMessage(Text.literal("§a✦ Warped back to §eWorld 1 • Natura Surface§a!"), true);
                if (!player.getAbilities().creativeMode) stack.decrement(1);
                player.getItemCooldownManager().set(this, 40);
                return TypedActionResult.success(stack);
            }
            NaturaLayer next = layers[nextIdx];
            int targetDepth = next.getMinDepth() + 5;
            targetY = RngMiningListener.SURFACE_Y - targetDepth;
            targetName = next.getDisplayName() + " (" + targetDepth + "m)";
        } else if (depth < 140) {
            targetY = RngMiningListener.SURFACE_Y - 145; // Moon Mantle (145m)
            targetName = "Moon Mantle (145m)";
        } else if (depth < 280) {
            targetY = RngMiningListener.SURFACE_Y - 285; // Moon Core (285m)
            targetName = "Moon Core (285m)";
        } else if (depth < 430) {
            targetY = RngMiningListener.SURFACE_Y - 435; // Rocc (435m)
            targetName = "Rocc (435m)";
        } else {
            // Already in Rocc -> warp cleanly back to surface
            player.teleport(sw, 0.5, 66.0, 0.5, player.getYaw(), player.getPitch());
            player.fallDistance = 0.0f;
            sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.9f, 1.25f);
            player.sendMessage(Text.literal("§b✦ Warped back to §eLuna Refuge Surface§b!"), true);
            if (!player.getAbilities().creativeMode) stack.decrement(1);
            player.getItemCooldownManager().set(this, 40);
            return TypedActionResult.success(stack);
        }

        int tx = player.getBlockX();
        int tz = player.getBlockZ();
        BlockPos dest = new BlockPos(tx, targetY, tz);

        // Carve a safe 3x3x3 chamber (never breaking Exotic+ ores!)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = dest.add(dx, dy, dz);
                    BlockState st = sw.getBlockState(p);
                    OreRegistry.OreDefinition def = OreRegistry.getByBlock(st.getBlock());
                    if (def != null && def.isProtected()) continue;
                    sw.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
                }
            }
        }
        // Ensure a solid floor block beneath the player matching the current dimension's layer!
        BlockPos floor = dest.down();
        if (sw.getBlockState(floor).isAir()) {
            int destDepth = MineLayer.depthFromY(targetY);
            OreRegistry.OreDefinition floorDef = inNatura
                    ? OreRegistry.getById(NaturaLayer.atDepth(destDepth).getDefaultOreId())
                    : OreRegistry.getLayerDefault(MineLayer.atDepth(destDepth));
            BlockState floorState = floorDef != null
                    ? floorDef.block().getDefaultState()
                    : (inNatura ? ModBlocks.NATURA_STONE.getDefaultState() : ModBlocks.MOON_STONE.getDefaultState());
            sw.setBlockState(floor, floorState, Block.NOTIFY_LISTENERS);
        }

        player.teleport(sw, tx + 0.5, targetY + 0.1, tz + 0.5, player.getYaw(), player.getPitch());
        player.fallDistance = 0.0f;
        sw.spawnParticles(ParticleTypes.PORTAL, tx + 0.5, targetY + 1.0, tz + 0.5, 45, 0.7, 0.8, 0.7, 0.15);
        sw.playSound(null, dest, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1.0f, 0.9f);
        player.sendMessage(Text.literal("§b✦ Warped down to §e" + targetName + "§b!"), true);

        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        player.getItemCooldownManager().set(this, 40);
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§bRight-click §7in Natura or Luna Refuge to warp directly"));
        tooltip.add(Text.literal("§7to the next deeper layer (carves safe chamber). §8(Consumable)"));
    }
}
