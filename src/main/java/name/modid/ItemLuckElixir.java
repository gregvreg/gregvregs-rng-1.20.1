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
 * Rare consumable elixir that grants x2.0 personal Layer Luck & Cave Ore Luck for 3 minutes.
 */
public class ItemLuckElixir extends Item {

    private static final int DURATION_TICKS = 3 * 60 * 20; // 3 minutes

    public ItemLuckElixir(Settings settings) {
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

        LunaPlayerQoL.activateLuckBoost(player, DURATION_TICKS);

        ServerWorld sw = (ServerWorld) world;
        sw.spawnParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 0.8, player.getZ(), 30, 0.5, 0.7, 0.5, 0.08);
        sw.playSound(null, player.getBlockPos(),
                SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.85f, 1.35f);
        player.sendMessage(Text.literal("§d✦ Cosmic Luck Elixir active! §ex2.0 Layer & Cave Luck §7(+3:00)"), true);

        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        player.getItemCooldownManager().set(this, 40);
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§dRight-click §7to gain §ex2.0 Layer & Cave Ore Luck"));
        tooltip.add(Text.literal("§7for §b3 minutes §7(stacks up to 10 min). §8(Consumable)"));
    }
}
