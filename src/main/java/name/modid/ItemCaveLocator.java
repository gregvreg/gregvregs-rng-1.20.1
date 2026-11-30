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
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Consumable utility item that carves a random themed cave directly ahead of the player
 * in Luna Refuge, scaled by the player's pickaxe Cave Type Luck and active events.
 */
public class ItemCaveLocator extends Item {

    public ItemCaveLocator(Settings settings) {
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
            player.sendMessage(Text.literal("§cYou can only use Cave Locator inside Luna Refuge!"), true);
            return TypedActionResult.fail(stack);
        }

        if (player.getBlockY() > RngMiningListener.SURFACE_Y - 3) {
            player.sendMessage(Text.literal("§cDig a few blocks underground before using Cave Locator!"), true);
            return TypedActionResult.fail(stack);
        }

        ServerWorld sw = (ServerWorld) world;
        float caveTypeLuck = 1.5f;
        float caveOreLuck = 1.5f;
        // Check offhand or hotbar for best LunaPickaxe
        for (int i = 0; i < 9; i++) {
            ItemStack s = player.getInventory().getStack(i);
            if (s.getItem() instanceof LunaPickaxe pick) {
                caveTypeLuck = Math.max(caveTypeLuck, pick.caveTypeLuck);
                caveOreLuck = Math.max(caveOreLuck, pick.caveOreLuck);
            }
        }

        ServerEventManager.ServerEventType activeEvent = ServerEventManager.getActiveEvent();
        float personalLuck = LunaPlayerQoL.getLuckMultiplier(player.getUuid());
        CaveType rolled = CaveType.rollCaveType(sw.getRandom(), caveTypeLuck * activeEvent.getCaveTypeMult() * 1.4f);

        CaveGenerator.generateCave(
                sw, player, player.getBlockPos(), rolled,
                caveOreLuck * personalLuck, activeEvent.getVariantLuckMult()
        );

        if (!player.getAbilities().creativeMode) {
            stack.decrement(1);
        }
        player.getItemCooldownManager().set(this, 60);
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§dRight-click §7underground in Luna Refuge to uncover"));
        tooltip.add(Text.literal("§7a themed cave ahead of you (boosted Cave Type Luck). §8(Consumable)"));
    }
}
