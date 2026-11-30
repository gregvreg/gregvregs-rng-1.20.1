package name.modid;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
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
 * Rare consumable item that triggers a random Topbar Server Event if no event is currently active.
 */
public class ItemEventCatalyst extends Item {

    public ItemEventCatalyst(Settings settings) {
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

        MinecraftServer server = player.getServer();
        if (server == null) {
            return TypedActionResult.fail(stack);
        }

        if (ServerEventManager.getActiveEvent() != ServerEventManager.ServerEventType.NONE) {
            player.sendMessage(Text.literal("§cA server event is already active! Wait for it to end."), true);
            return TypedActionResult.fail(stack);
        }

        ServerEventManager.ServerEventType triggered = ServerEventManager.triggerRandomEvent(server);
        if (triggered == ServerEventManager.ServerEventType.NONE) {
            return TypedActionResult.fail(stack);
        }

        ServerWorld sw = (ServerWorld) world;
        sw.spawnParticles(ParticleTypes.FIREWORK,
                player.getX(), player.getY() + 1.2, player.getZ(), 45, 0.8, 0.8, 0.8, 0.15);
        sw.spawnParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.6, 0.8, 0.6, 0.1);
        sw.playSound(null, player.getBlockPos(),
                SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 1.3f);

        server.getPlayerManager().broadcast(
                Text.literal("§d✦ §f" + player.getName().getString() + " §dignited an §eEvent Catalyst§d!"),
                false
        );

        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        player.getItemCooldownManager().set(this, 60);
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§dRight-click §7to trigger a random §eServer Event"));
        tooltip.add(Text.literal("§7if no event is currently active. §8(Consumable)"));
    }
}
