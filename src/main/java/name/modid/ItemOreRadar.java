package name.modid;

import net.minecraft.block.BlockState;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Reusable Exotic+ Ore Radar Gear: right-click in Luna Refuge to scan a 24-block radius
 * for exposed Exotic+ ores and guide you toward the rarest signature with glowing particles.
 */
public class ItemOreRadar extends Item {

    private static final int SCAN_RADIUS = 24;

    public ItemOreRadar(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack);
        if (!(user instanceof ServerPlayerEntity player)) return TypedActionResult.pass(stack);

        if (!ItemTeleport.isMiningDimension(world)) {
            player.sendMessage(Text.literal("§cOre Radar only functions inside a mining world!"), true);
            return TypedActionResult.fail(stack);
        }

        ServerWorld sw = (ServerWorld) world;
        BlockPos origin = player.getBlockPos();
        BlockPos bestPos = null;
        OreRegistry.OreDefinition bestOre = null;
        double bestDistSq = Double.MAX_VALUE;

        int minY = RngMiningListener.getMinMineY(world);
        BlockPos.Mutable mut = new BlockPos.Mutable();
        for (int dx = -SCAN_RADIUS; dx <= SCAN_RADIUS; dx++) {
            for (int dy = -SCAN_RADIUS; dy <= SCAN_RADIUS; dy++) {
                int y = origin.getY() + dy;
                if (y < minY || y > RngMiningListener.SURFACE_Y) continue;
                for (int dz = -SCAN_RADIUS; dz <= SCAN_RADIUS; dz++) {
                    int dSq = dx * dx + dy * dy + dz * dz;
                    if (dSq > SCAN_RADIUS * SCAN_RADIUS) continue;
                    mut.set(origin.getX() + dx, y, origin.getZ() + dz);
                    BlockState st = sw.getBlockState(mut);
                    if (st.isAir() || st.isOf(ModBlocks.UNREVEALED_ROCK)) continue;
                    OreRegistry.OreDefinition def = OreRegistry.getByBlock(st.getBlock());
                    if (def != null && def.tier().ordinal() >= OreTier.EXOTIC.ordinal()) {
                        if (bestOre == null
                                || def.baseRarity() > bestOre.baseRarity()
                                || (def.baseRarity() == bestOre.baseRarity() && dSq < bestDistSq)) {
                            bestOre = def;
                            bestPos = mut.toImmutable();
                            bestDistSq = dSq;
                        }
                    }
                }
            }
        }

        player.getItemCooldownManager().set(this, 60);

        if (bestPos == null || bestOre == null) {
            sw.playSound(null, origin, SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.PLAYERS, 0.7f, 0.7f);
            player.sendMessage(Text.literal("§7📡 Radar: No exposed Exotic+ signatures within " + SCAN_RADIUS + "m."), true);
            return TypedActionResult.success(stack);
        }

        int dist = (int) Math.round(Math.sqrt(bestDistSq));
        String dir = describeDirection(origin, bestPos);
        sw.playSound(null, origin, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0f, 1.4f);
        player.sendMessage(Text.literal("§d📡 Radar Ping: §e" + bestOre.tier().getDisplayName()
                + " §fsignature §b" + dist + "m " + dir + "!"), true);

        // Spawn a glowing guide trail pointing from player toward the target
        double sx = player.getX();
        double sy = player.getEyeY() - 0.1;
        double sz = player.getZ();
        double vx = (bestPos.getX() + 0.5) - sx;
        double vy = (bestPos.getY() + 0.5) - sy;
        double vz = (bestPos.getZ() + 0.5) - sz;
        double len = Math.max(0.01, Math.sqrt(vx * vx + vy * vy + vz * vz));
        int steps = Math.min(20, (int) (len * 2));
        for (int i = 1; i <= steps; i++) {
            double t = i / (double) steps;
            sw.spawnParticles(ParticleTypes.END_ROD, sx + vx * t, sy + vy * t, sz + vz * t, 1, 0, 0, 0, 0);
        }

        return TypedActionResult.success(stack);
    }

    private static String describeDirection(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX();
        int dy = to.getY() - from.getY();
        int dz = to.getZ() - from.getZ();
        StringBuilder sb = new StringBuilder();
        if (Math.abs(dz) > 2) sb.append(dz < 0 ? "North" : "South");
        if (Math.abs(dx) > 2) {
            if (!sb.isEmpty()) sb.append("-");
            sb.append(dx > 0 ? "East" : "West");
        }
        if (sb.isEmpty()) sb.append("Nearby");
        if (dy > 2) sb.append(" (above)");
        else if (dy < -2) sb.append(" (below)");
        return sb.toString();
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§dRight-click §7in Natura or Luna Refuge to scan §b24m §7for"));
        tooltip.add(Text.literal("§7exposed §eExotic+ §7ores with a glowing guide trail."));
        tooltip.add(Text.literal("§8Reusable Gear • 3s Cooldown"));
    }
}
