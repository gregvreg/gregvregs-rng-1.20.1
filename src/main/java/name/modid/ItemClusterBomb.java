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
 * Consumable mining explosive that carves a radius-4 sphere ahead of the player,
 * auto-collecting all normal ores while keeping Exotic+ ores 100% protected and revealed.
 */
public class ItemClusterBomb extends Item {

    public ItemClusterBomb(Settings settings) {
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

        if (!world.getRegistryKey().equals(ItemTeleport.LUNA_REFUGE_KEY)) {
            player.sendMessage(Text.literal("§cYou can only use Cluster Bombs inside Luna Refuge!"), true);
            return TypedActionResult.fail(stack);
        }

        Vec3d look = player.getRotationVec(1.0f);
        BlockPos center = BlockPos.ofFloored(
                player.getX() + look.x * 4.0,
                player.getEyeY() + look.y * 4.0,
                player.getZ() + look.z * 4.0
        );

        int broken = RngMiningListener.detonateClusterBomb((ServerWorld) world, player, center, 4);
        if (broken <= 0) {
            player.sendMessage(Text.literal("§cNo mineable rock in blast range!"), true);
            return TypedActionResult.fail(stack);
        }

        player.sendMessage(Text.literal("§6💥 Cluster Bomb excavated §e" + broken + " §6blocks!"), true);
        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        player.getItemCooldownManager().set(this, 30);
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§6Right-click §7inside Luna Refuge to blast a §er=4 sphere"));
        tooltip.add(Text.literal("§7ahead of you. §aExotic+ ores stay 100% protected! §8(Consumable)"));
    }
}
