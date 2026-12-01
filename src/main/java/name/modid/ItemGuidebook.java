package name.modid;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Interactive Create-style Ponder Guidebook for Gregvregs RNG.
 * Right-click (or press [K] anywhere) to open the animated blueprint Guidebook!
 */
public class ItemGuidebook extends Item {

    public static Runnable clientOpenGuidebook = () -> {};

    public ItemGuidebook(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) {
            clientOpenGuidebook.run();
        }
        return TypedActionResult.success(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§6✦ Create-Style Interactive Guidebook"));
        tooltip.add(Text.literal("§7Right-click or press §e[K] §7to open animated"));
        tooltip.add(Text.literal("§7Ponder tutorials, luck formulas & progression."));
    }
}
