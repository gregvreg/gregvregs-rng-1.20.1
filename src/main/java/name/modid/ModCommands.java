package name.modid;

import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/**
 * Admin & testing commands under /rng:
 * - /rng resetmine
 * - /rng event <meteor_shower|ion_storm|cave_surge|none>
 * - /rng cave <normal|frozen|geode|prismatic|gilded>
 * - /rng giveore <ore_id> <amount> [normal|ionized|spectral]
 */
public class ModCommands {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("rng")
                    .requires(source -> source.hasPermissionLevel(2))

                    .then(CommandManager.literal("resetmine")
                            .executes(ctx -> {
                                ServerPlayerEntity player = ctx.getSource().getPlayer();
                                if (player != null && player.getWorld().getRegistryKey().equals(ItemTeleport.NATURA_KEY)) {
                                    int chunks = NaturaSpawnGenerator.resetMine(player.getServerWorld());
                                    ctx.getSource().sendFeedback(
                                            () -> Text.literal("§aWorld 1 • Natura reset complete (" + chunks + " chunks regenerated)."),
                                            true
                                    );
                                    return 1;
                                }
                                ServerWorld luna = ctx.getSource().getServer().getWorld(ItemTeleport.LUNA_REFUGE_KEY);
                                if (luna == null) {
                                    ctx.getSource().sendError(Text.literal("Luna Refuge dimension not found."));
                                    return 0;
                                }
                                int chunks = LunaSpawnGenerator.resetMine(luna);
                                ctx.getSource().sendFeedback(
                                        () -> Text.literal("§aLuna Refuge reset complete (" + chunks + " chunks regenerated)."),
                                        true
                                );
                                return 1;
                            }))

                    .then(CommandManager.literal("event")
                            .then(CommandManager.argument("type", StringArgumentType.word())
                                    .executes(ctx -> {
                                        String typeId = StringArgumentType.getString(ctx, "type");
                                        ServerEventManager.ServerEventType type = ServerEventManager.ServerEventType.byId(typeId);
                                        ServerEventManager.startEvent(ctx.getSource().getServer(), type, 5 * 60 * 20);
                                        return 1;
                                    })))

                    .then(CommandManager.literal("cave")
                            .then(CommandManager.argument("type", StringArgumentType.word())
                                    .executes(ctx -> {
                                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                        ServerWorld world = player.getServerWorld();
                                        if (!ItemTeleport.isMiningDimension(world)) {
                                            ctx.getSource().sendError(Text.literal("You must be inside a mining world (Natura or Luna Refuge)."));
                                            return 0;
                                        }
                                        String name = StringArgumentType.getString(ctx, "type").toUpperCase();
                                        CaveType caveType;
                                        try {
                                            caveType = CaveType.valueOf(name);
                                        } catch (IllegalArgumentException e) {
                                            ctx.getSource().sendError(Text.literal("Unknown cave type. Use: normal, frozen, geode, prismatic, gilded."));
                                            return 0;
                                        }
                                        int carved = CaveGenerator.generateCave(
                                                world, player, player.getBlockPos().down(2), caveType, 2.0f, 1.5f
                                        );
                                        ctx.getSource().sendFeedback(
                                                () -> Text.literal("§aSpawned " + caveType.getDisplayName() + " (" + carved + " blocks carved)."),
                                                false
                                        );
                                        return 1;
                                    })))

                    .then(CommandManager.literal("testspawn")
                            .then(CommandManager.argument("ore_id", StringArgumentType.word())
                                    .executes(ctx -> {
                                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                                        String oreId = StringArgumentType.getString(ctx, "ore_id");
                                        OreRegistry.OreDefinition def = OreRegistry.getById(oreId);
                                        if (def == null) {
                                            ctx.getSource().sendError(Text.literal("Unknown ore id: " + oreId));
                                            return 0;
                                        }
                                        if (!def.tier().hasSpawnAnnouncement()) {
                                            ctx.getSource().sendError(Text.literal(def.displayName() + " is " + def.tier().getDisplayName() + " (spawn effects only trigger for Exotic+ tiers)."));
                                            return 0;
                                        }
                                        RngMiningListener.triggerTierSpawnEffects(
                                                player.getServerWorld(), player, def, player.getBlockPos().up()
                                        );
                                        return 1;
                                    })))

                    .then(CommandManager.literal("giveore")
                            .then(CommandManager.argument("ore_id", StringArgumentType.word())
                                    .then(CommandManager.argument("amount", LongArgumentType.longArg(1))
                                            .executes(ctx -> giveOre(
                                                    ctx.getSource().getPlayerOrThrow(),
                                                    StringArgumentType.getString(ctx, "ore_id"),
                                                    LongArgumentType.getLong(ctx, "amount"),
                                                    OreVariant.NORMAL
                                            ))
                                            .then(CommandManager.argument("variant", StringArgumentType.word())
                                                    .executes(ctx -> {
                                                        String v = StringArgumentType.getString(ctx, "variant").toUpperCase();
                                                        OreVariant variant;
                                                        try {
                                                            variant = OreVariant.valueOf(v);
                                                        } catch (IllegalArgumentException e) {
                                                            ctx.getSource().sendError(Text.literal("Invalid variant. Use: normal, ionized, spectral."));
                                                            return 0;
                                                        }
                                                        return giveOre(
                                                                ctx.getSource().getPlayerOrThrow(),
                                                                StringArgumentType.getString(ctx, "ore_id"),
                                                                LongArgumentType.getLong(ctx, "amount"),
                                                                variant
                                                        );
                                                    })))))
            );
        });
    }

    private static int giveOre(ServerPlayerEntity player, String oreId, long amount, OreVariant variant) {
        OreRegistry.OreDefinition def = OreRegistry.getById(oreId);
        if (def == null) {
            player.sendMessage(Text.literal("§cUnknown ore id: " + oreId), false);
            return 0;
        }
        OreInventoryState state = OreInventoryState.get(player.getServer());
        state.addOre(player.getUuid(), oreId, variant, amount);
        ModNetworking.syncPlayerOres(player);
        player.sendMessage(Text.literal("§aAdded " + amount + "x " + def.displayName()
                + (variant == OreVariant.NORMAL ? "" : " (" + variant.getDisplayName() + ")") + "."), false);
        return 1;
    }
}
