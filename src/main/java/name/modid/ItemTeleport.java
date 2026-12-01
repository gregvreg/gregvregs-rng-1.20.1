package name.modid;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * REx Portal: right-click to open the World Selection HUD and travel between
 * World 1 (Natura), Subworld 1 (Luna Refuge), and the Overworld.
 */
public class ItemTeleport extends Item {

    public static final RegistryKey<World> LUNA_REFUGE_KEY = RegistryKey.of(
            RegistryKeys.WORLD,
            new Identifier("gregvregs_rng", "luna_refuge")
    );

    public static final RegistryKey<World> NATURA_KEY = RegistryKey.of(
            RegistryKeys.WORLD,
            new Identifier("gregvregs_rng", "natura")
    );

    /** Registered on the client by GregvregsRngClient to open WorldSelectScreen safely. */
    public static Runnable clientOpenWorldSelect = null;

    public ItemTeleport(Settings settings) {
        super(settings);
    }

    public static boolean isMiningDimension(World world) {
        if (world == null) return false;
        RegistryKey<World> key = world.getRegistryKey();
        return key.equals(LUNA_REFUGE_KEY) || key.equals(NATURA_KEY);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient()) {
            if (clientOpenWorldSelect != null) {
                clientOpenWorldSelect.run();
            }
            return TypedActionResult.success(stack);
        }
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§dRight-click §7to open the §eREx World Selector"));
        tooltip.add(Text.literal("§7Travel between §aWorld 1: Natura§7, §bSubworld 1: Luna Refuge§7, and §fOverworld§7."));
    }
}
