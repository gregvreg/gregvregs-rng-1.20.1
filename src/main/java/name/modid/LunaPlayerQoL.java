package name.modid;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * REx-style Quality-of-Life features inside Luna Refuge:
 * - Automatic ambient Night Vision (no dark tunnels, no particle spam)
 * - No fall damage (safe vertical mining & dropping into deep caves)
 * - Automatic hunger saturation (infinite uninterrupted mining)
 * - Personal Cosmic Luck Elixir buff tracking (+100% Layer & Cave Ore Luck)
 */
public class LunaPlayerQoL {

    private static final Map<UUID, Integer> LUCK_BOOST_TICKS = new ConcurrentHashMap<>();
    private static int tickCounter = 0;

    public static void register() {
        // Prevent fall damage in Luna Refuge & World 1: Natura
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player
                    && ItemTeleport.isMiningDimension(player.getWorld())
                    && source.isOf(DamageTypes.FALL)) {
                return false;
            }
            return true;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;

            // Tick personal Luck Elixir timers
            if (!LUCK_BOOST_TICKS.isEmpty()) {
                Iterator<Map.Entry<UUID, Integer>> it = LUCK_BOOST_TICKS.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<UUID, Integer> entry = it.next();
                    int left = entry.getValue() - 1;
                    if (left <= 0) {
                        it.remove();
                        ServerPlayerEntity p = server.getPlayerManager().getPlayer(entry.getKey());
                        if (p != null) {
                            p.sendMessage(Text.literal("§7✦ Your §dCosmic Luck Elixir §7has worn off."), true);
                            ModNetworking.syncEventToPlayer(server, p);
                        }
                    } else {
                        entry.setValue(left);
                        if (tickCounter % 20 == 0) {
                            ServerPlayerEntity p = server.getPlayerManager().getPlayer(entry.getKey());
                            if (p != null) {
                                ModNetworking.syncEventToPlayer(server, p);
                            }
                        }
                    }
                }
            }

            // Refresh Night Vision, Saturation & Passive Gears every 40 ticks (2s) in mining dimensions
            if (tickCounter % 40 == 0) {
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    if (ItemTeleport.isMiningDimension(player.getWorld())) {
                        player.addStatusEffect(new StatusEffectInstance(
                                StatusEffects.NIGHT_VISION, 400, 0, true, false, false
                        ));
                        player.getHungerManager().setFoodLevel(20);
                        player.getHungerManager().setSaturationLevel(5.0f);

                        // Passive Gears (STRICTLY Offhand / Left Hand ONLY — 1 active gear at a time!)
                        if (hasGear(player, ModItems.SPEED_COIL)) {
                            player.addStatusEffect(new StatusEffectInstance(
                                    StatusEffects.SPEED, 100, 1, true, false, false
                            ));
                            player.addStatusEffect(new StatusEffectInstance(
                                    StatusEffects.HASTE, 100, 0, true, false, false
                            ));
                        }
                        if (hasGear(player, ModItems.GRAVITY_COIL)) {
                            player.addStatusEffect(new StatusEffectInstance(
                                    StatusEffects.JUMP_BOOST, 100, 2, true, false, false
                            ));
                        }
                        if (hasGear(player, ModItems.OVERCLOCK_CORE)) {
                            player.addStatusEffect(new StatusEffectInstance(
                                    StatusEffects.HASTE, 100, 1, true, false, false
                            ));
                        }
                    }
                }
            }
        });
    }

    /**
     * Strictly checks ONLY the player's Offhand (left hand) slot so only ONE passive gear can be active at a time!
     */
    public static boolean hasGear(PlayerEntity player, Item gear) {
        return player.getOffHandStack().isOf(gear);
    }

    public static float getGearLayerLuckBonus(PlayerEntity player) {
        return hasGear(player, ModItems.MAGNET_CORE) ? 1.25f : 1.0f;
    }

    public static float getGearVariantLuckBonus(PlayerEntity player) {
        if (hasGear(player, ModItems.MAGNET_CORE)) return 1.25f;
        if (hasGear(player, ModItems.VARIANT_CHARM)) return 1.50f;
        return 1.0f;
    }

    public static float getGearCaveSpawnBonus(PlayerEntity player) {
        return hasGear(player, ModItems.CAVE_COIL) ? 1.40f : 1.0f;
    }

    public static float getGearCaveOreLuckBonus(PlayerEntity player) {
        return hasGear(player, ModItems.CAVE_COIL) ? 1.35f : 1.0f;
    }

    public static float getGearProcRateBonus(PlayerEntity player) {
        return hasGear(player, ModItems.OVERCLOCK_CORE) ? 1.35f : 1.0f;
    }

    public static String getActiveOffhandGearLabel(PlayerEntity player) {
        if (hasGear(player, ModItems.SPEED_COIL)) return "§e⚡ Speed Coil (Spd II + Haste I)";
        if (hasGear(player, ModItems.GRAVITY_COIL)) return "§b🪽 Gravity Coil (Jump III)";
        if (hasGear(player, ModItems.MAGNET_CORE)) return "§d🧲 Singularity Magnet (+25% Luck)";
        if (hasGear(player, ModItems.VARIANT_CHARM)) return "§b✦ Variant Charm (+50% Variant)";
        if (hasGear(player, ModItems.CAVE_COIL)) return "§6⛰ Cave Coil (+40% Caves)";
        if (hasGear(player, ModItems.OVERCLOCK_CORE)) return "§c⚙ Overclock Core (+35% AoE)";
        return null;
    }

    public static void activateLuckBoost(ServerPlayerEntity player, int durationTicks) {
        UUID id = player.getUuid();
        int current = LUCK_BOOST_TICKS.getOrDefault(id, 0);
        // Stacks cleanly up to 10 minutes max
        int next = Math.min(10 * 60 * 20, current + durationTicks);
        LUCK_BOOST_TICKS.put(id, next);
        if (player.getServer() != null) {
            ModNetworking.syncEventToPlayer(player.getServer(), player);
        }
    }

    public static float getLuckMultiplier(UUID playerId) {
        return LUCK_BOOST_TICKS.getOrDefault(playerId, 0) > 0 ? 2.0f : 1.0f;
    }

    public static int getLuckBoostRemainingSeconds(UUID playerId) {
        int ticks = LUCK_BOOST_TICKS.getOrDefault(playerId, 0);
        return Math.max(0, (ticks + 19) / 20);
    }
}
