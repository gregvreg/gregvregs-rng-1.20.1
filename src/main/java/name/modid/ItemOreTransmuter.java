package name.modid;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Consumable Alchemical Ore Transmuter:
 * Right-click any exposed Common -> Mythic ore in Natura or Luna Refuge to attempt
 * an in-world Ionization (35% Normal -> Ionized, or 15% Ionized -> Spectral)!
 */
public class ItemOreTransmuter extends Item {

    public ItemOreTransmuter(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (world.isClient) return ActionResult.SUCCESS;
        if (!(context.getPlayer() instanceof ServerPlayerEntity player)) return ActionResult.PASS;
        if (!ItemTeleport.isMiningDimension(world)) {
            player.sendMessage(Text.literal("§cOre Transmuter can only be used inside a mining world!"), true);
            return ActionResult.FAIL;
        }

        BlockPos pos = context.getBlockPos();
        BlockState state = world.getBlockState(pos);
        OreRegistry.OreDefinition def = OreRegistry.getByBlock(state.getBlock());
        if (def == null || def.tier() == OreTier.LAYER || def.caveBaseBlock()) {
            player.sendMessage(Text.literal("§cTarget an exposed ore block (Common → Mythic)!"), true);
            return ActionResult.FAIL;
        }
        if (def.tier().ordinal() >= OreTier.EXOTIC.ordinal()) {
            player.sendMessage(Text.literal("§cExotic+ ores are too unstable to transmute!"), true);
            return ActionResult.FAIL;
        }

        OreVariant current = RngOreBlock.getVariant(state);
        if (current == OreVariant.SPECTRAL) {
            player.sendMessage(Text.literal("§dThis ore is already 🌌 Spectral!"), true);
            return ActionResult.FAIL;
        }

        ServerWorld sw = (ServerWorld) world;
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;

        float chance = (current == OreVariant.NORMAL) ? 0.35f : 0.15f;
        boolean success = sw.getRandom().nextFloat() < chance;

        if (success) {
            OreVariant next = (current == OreVariant.NORMAL) ? OreVariant.IONIZED : OreVariant.SPECTRAL;
            sw.setBlockState(pos, def.block().withVariant(next), Block.NOTIFY_LISTENERS);
            sw.spawnParticles(next == OreVariant.SPECTRAL ? ParticleTypes.DRAGON_BREATH : ParticleTypes.ELECTRIC_SPARK,
                    cx, cy, cz, 32, 0.5, 0.5, 0.5, 0.08);
            sw.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0f, 1.4f);
            player.sendMessage(Text.literal("§a✦ Transmutation succeeded! §f" + def.displayName()
                    + " §ais now " + (next == OreVariant.SPECTRAL ? "§d🌌 Spectral" : "§b⚡ Ionized") + "§a!"), true);
        } else {
            sw.spawnParticles(ParticleTypes.SMOKE, cx, cy, cz, 18, 0.4, 0.4, 0.4, 0.03);
            sw.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.7f, 1.1f);
            player.sendMessage(Text.literal("§7✦ Transmutation fizzled — the ore remained unchanged."), true);
        }

        ItemStack stack = context.getStack();
        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        player.getItemCooldownManager().set(this, 20);
        return ActionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§dRight-click §7an exposed §fCommon → Mythic §7ore"));
        tooltip.add(Text.literal("§7for §b35% ⚡ Ionized §7or §d15% 🌌 Spectral §7upgrade! §8(Consumable)"));
    }
}
