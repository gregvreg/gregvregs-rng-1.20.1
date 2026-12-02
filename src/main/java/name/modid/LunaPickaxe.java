package name.modid;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LunaPickaxe extends PickaxeItem {

    public final String pickaxeId;
    public final int tier;
    public final float layerLuck;
    public final float caveOreLuck;
    public final float caveTypeLuck;
    public final int explosionType;
    public final int[] extraExplosionTypes;
    public final float procRate;
    public final String abilityDescription;

    public LunaPickaxe(
            String pickaxeId,
            int tier,
            ToolMaterial material,
            int attackDamage,
            float attackSpeed,
            Settings settings,
            float layerLuck,
            float caveOreLuck,
            float caveTypeLuck,
            int explosionType,
            float procRate,
            String abilityDescription
    ) {
        this(pickaxeId, tier, material, attackDamage, attackSpeed, settings,
                layerLuck, caveOreLuck, caveTypeLuck, explosionType, new int[0], procRate, abilityDescription);
    }

    public LunaPickaxe(
            String pickaxeId,
            int tier,
            ToolMaterial material,
            int attackDamage,
            float attackSpeed,
            Settings settings,
            float layerLuck,
            float caveOreLuck,
            float caveTypeLuck,
            int explosionType,
            int[] extraExplosionTypes,
            float procRate,
            String abilityDescription
    ) {
        super(material, attackDamage, attackSpeed, settings);
        this.pickaxeId = pickaxeId;
        this.tier = tier;
        this.layerLuck = layerLuck;
        this.caveOreLuck = caveOreLuck;
        this.caveTypeLuck = caveTypeLuck;
        this.explosionType = explosionType;
        this.extraExplosionTypes = extraExplosionTypes != null ? extraExplosionTypes : new int[0];
        this.procRate = procRate;
        this.abilityDescription = abilityDescription;
    }

    @Override
    public boolean isDamageable() {
        return false;
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("Tier " + tier + " Pickaxe").formatted(Formatting.GRAY));
        tooltip.add(Text.literal(String.format("Layer Luck: x%.1f", layerLuck)).formatted(Formatting.AQUA));
        tooltip.add(Text.literal(String.format("Cave Ore Luck: x%.1f  |  Cave Type Luck: x%.1f", caveOreLuck, caveTypeLuck))
                .formatted(Formatting.LIGHT_PURPLE));
        if (explosionType > 0 && procRate > 0.0f) {
            int denom = Math.max(1, Math.round(1.0f / procRate));
            tooltip.add(Text.literal("Ability: " + abilityDescription + " (1/" + denom + ")")
                    .formatted(Formatting.GOLD));
        }
        super.appendTooltip(stack, world, tooltip, context);
    }
}