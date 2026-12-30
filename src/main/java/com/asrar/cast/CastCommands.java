package com.asrar.cast;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import static net.minecraft.server.command.CommandManager.literal;

public final class CastCommands {
    private CastCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> registerCommands(dispatcher));
    }

    private static void registerCommands(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("cast").requires(source -> source.hasPermissionLevel(2))
                .then(literal("spawn")
                        .then(literal("adam").executes(ctx -> spawn(ctx.getSource(), AsrarCastMod.ADAM, "آدم", 0)))
                        .then(literal("saif").executes(ctx -> spawn(ctx.getSource(), AsrarCastMod.SAIF, "سيف", 1)))
                        .then(literal("layan").executes(ctx -> spawn(ctx.getSource(), AsrarCastMod.LAYAN, "ليان", 2)))
                        .then(literal("raed").executes(ctx -> spawn(ctx.getSource(), AsrarCastMod.RAED, "رائد", 3)))
                        .then(literal("unknown").executes(ctx -> spawn(ctx.getSource(), AsrarCastMod.UNKNOWN, "المجهول", 4)))
                        .then(literal("all").executes(ctx -> spawnAll(ctx.getSource()))))
                .then(literal("follow").executes(ctx -> setFollowing(ctx.getSource(), true)))
                .then(literal("stop").executes(ctx -> setFollowing(ctx.getSource(), false)))
                .then(literal("clear").executes(ctx -> clear(ctx.getSource())))
                .then(literal("help").executes(ctx -> help(ctx.getSource()))));
    }

    private static int spawn(ServerCommandSource source, EntityType<AsrarActor> type, String name, int offset) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ServerWorld world = source.getWorld();
        BlockPos pos = BlockPos.ofFloored(player.getX() + 1.5 + offset * 0.7, player.getY(), player.getZ() + 1.0);
        AsrarActor actor = type.spawn(world, pos, SpawnReason.COMMAND);
        if (actor == null) {
            source.sendError(Text.literal("تعذر إنشاء الشخصية هنا. جرّب مكاناً مفتوحاً."));
            return 0;
        }
        actor.setCustomName(Text.literal(name));
        actor.setCustomNameVisible(true);
        source.sendFeedback(() -> Text.literal("تم استدعاء " + name), false);
        return 1;
    }

    private static int spawnAll(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        spawn(source, AsrarCastMod.ADAM, "آدم", 0);
        spawn(source, AsrarCastMod.SAIF, "سيف", 1);
        spawn(source, AsrarCastMod.LAYAN, "ليان", 2);
        spawn(source, AsrarCastMod.RAED, "رائد", 3);
        spawn(source, AsrarCastMod.UNKNOWN, "المجهول", 4);
        return 1;
    }

    private static int setFollowing(ServerCommandSource source, boolean follow) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        var actors = source.getWorld().getEntitiesByClass(AsrarActor.class, player.getBoundingBox().expand(96), actor -> true);
        for (AsrarActor actor : actors) {
            if (follow) actor.follow(player); else actor.stopFollowing();
        }
        source.sendFeedback(() -> Text.literal(follow ? "الطاقم يتبعك الآن." : "توقف الطاقم عن اتباعك."), false);
        return actors.size();
    }

    private static int clear(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        var actors = source.getWorld().getEntitiesByClass(AsrarActor.class, player.getBoundingBox().expand(128), actor -> true);
        actors.forEach(AsrarActor::discard);
        source.sendFeedback(() -> Text.literal("تم حذف " + actors.size() + " من ممثلي أسرار المدينة."), false);
        return actors.size();
    }

    private static int help(ServerCommandSource source) {
        source.sendFeedback(() -> Text.literal("أوامر أسرار المدينة: /cast spawn all | /cast spawn adam | saif | layan | raed | unknown | /cast follow | /cast stop | /cast clear"), false);
        return 1;
    }
}
