package name.modid;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * High-tier consumable mining bomb that blasts a massive radius-7 sphere ahead of the player,
 * auto-collecting all normal ores while keeping 100% of Exotic+ ores protected and revealed.
 */
public class ItemHypernovaBomb extends Item {

    public ItemHypernovaBomb(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        if (!(user instanceof ServerPlayerEntity player)) return TypedActionResult.pass(stack);

        if (!world.getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY)) {
            player.sendMessage(Text.literal("§cYou can only use Hypernova Bombs inside Luna Refuge!"), true);
            return TypedActionResult.fail(stack);
        }

        Vec3d look = player.getRotationVec(1.0f);
        BlockPos center = BlockPos.ofFloored(
                player.getX() + look.x * 6.5,
                player.getEyeY() + look.y * 6.5,
                player.getZ() + look.z * 6.5
        );

        int broken = RngMiningListener.detonateClusterBomb((ServerWorld) world, player, center, 7);
        if (broken <= 0) {
            player.sendMessage(Text.literal("§cNo mineable rock in Hypernova range!"), true);
            return TypedActionResult.fail(stack);
        }

        player.sendMessage(Text.literal("§d☄ Hypernova Bomb excavated §e" + broken + " §dblocks!"), true);
        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        player.getItemCooldownManager().set(this, 50);
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§dRight-click §7inside Luna Refuge to blast a massive §er=7 sphere"));
        tooltip.add(Text.literal("§7ahead of you. §aExotic+ ores stay 100% protected! §8(Consumable)"));
    }
}
