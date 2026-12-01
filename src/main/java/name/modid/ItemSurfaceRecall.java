package name.modid;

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
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Consumable utility item that teleports the player back to the Luna Refuge surface.
 */
public class ItemSurfaceRecall extends Item {

    public ItemSurfaceRecall(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(stack);
        }

        if (!(user instanceof ServerPlayerEntity player)) {
            return TypedActionResult.pass(stack);
        }

        if (!ItemTeleport.isMiningDimension(world)) {
            player.sendMessage(Text.literal("§cYou can only use Surface Recall inside a mining world!"), true);
            return TypedActionResult.fail(stack);
        }

        ServerWorld sw = (ServerWorld) world;
        boolean inNatura = world.getRegistryKey().equals(ItemTeleport.NATURA_KEY);
        sw.spawnParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY() + 1.0, player.getZ(), 35, 0.5, 0.8, 0.5, 0.15);

        if (inNatura) {
            player.teleport(sw, 0.5, 63.1, 28.5, 180.0f, 0.0f);
            sw.spawnParticles(ParticleTypes.END_ROD, 0.5, 64.5, 28.5, 25, 0.5, 0.8, 0.5, 0.08);
            player.sendMessage(Text.literal("§a✦ Recalled to the World 1 • Natura surface!"), true);
        } else {
            player.teleport(sw, 0.5, 66.0, 0.5, player.getYaw(), player.getPitch());
            sw.spawnParticles(ParticleTypes.END_ROD, 0.5, 67.0, 0.5, 25, 0.5, 0.8, 0.5, 0.08);
            player.sendMessage(Text.literal("§b✦ Recalled to the Luna Refuge surface!"), true);
        }
        player.fallDistance = 0.0f;

        sw.playSound(null, player.getBlockPos(),
                SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.9f, 1.2f);

        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        player.getItemCooldownManager().set(this, 40);
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§bRight-click §7in Natura or Luna Refuge to teleport"));
        tooltip.add(Text.literal("§7instantly back to the surface. §8(Consumable)"));
    }
}
