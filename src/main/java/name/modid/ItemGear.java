package name.modid;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Reusable passive REx-style Gear item. Carry in your hotbar or offhand inside Luna Refuge
 * to automatically receive its passive mining/movement bonus.
 */
public class ItemGear extends Item {

    private final String line1;
    private final String line2;

    public ItemGear(Settings settings, String line1, String line2) {
        super(settings);
        this.line1 = line1;
        this.line2 = line2;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal(line1));
        tooltip.add(Text.literal(line2));
        tooltip.add(Text.literal("§8Passive Gear • Keep in Hotbar or Offhand"));
    }
}
