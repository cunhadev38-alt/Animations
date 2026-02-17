package com.animations.vampirismo;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.scoreboard.ScoreAccess;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;

public class VampirismoMod implements ModInitializer {
    public static final String MOD_ID = "vampirismo";
    private static final String BLOOD_OBJECTIVE = "vamp_sede";
    private static final String VAMPIRE_TAG = "vampiro";

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("vampiro")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("tornar")
                    .then(CommandManager.argument("ativo", BoolArgumentType.bool())
                        .executes(ctx -> {
                            boolean ativo = BoolArgumentType.getBool(ctx, "ativo");
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            setVampire(player, ativo);
                            ctx.getSource().sendFeedback(() -> Text.literal("Vampirismo de " + player.getName().getString() + ": " + ativo), true);
                            return 1;
                        })))
                .then(CommandManager.literal("alimentar")
                    .then(CommandManager.argument("valor", IntegerArgumentType.integer(1, 100))
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            int value = IntegerArgumentType.getInteger(ctx, "valor");
                            int thirst = Math.max(0, getThirst(player) - value);
                            setThirst(player, thirst);
                            ctx.getSource().sendFeedback(() -> Text.literal("Sede de sangue atual: " + thirst), false);
                            return 1;
                        })))
                .then(CommandManager.literal("status")
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        ctx.getSource().sendFeedback(() -> Text.literal(
                            "É vampiro: " + isVampire(player) + " | Sede: " + getThirst(player)
                        ), false);
                        return 1;
                    }))
            )
        );

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
            for (ServerPlayerEntity player : players) {
                if (!isVampire(player) || player.isCreative() || player.isSpectator()) {
                    continue;
                }

                if (server.getTicks() % 200 == 0) {
                    setThirst(player, Math.min(100, getThirst(player) + 2));
                }

                int thirst = getThirst(player);
                applyVampireBuffs(player, thirst);
                applySunPenalty(player);
            }
        });
    }

    private void applyVampireBuffs(ServerPlayerEntity player, int thirst) {
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, false, false, false));

        if (thirst < 50) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 220, 0, false, false, false));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 220, 0, false, false, false));
            return;
        }

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 220, 0, false, false, false));
        if (thirst >= 85) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 220, 0, false, false, false));
        }
    }

    private void applySunPenalty(ServerPlayerEntity player) {
        if (player.getWorld().isDay() && player.getWorld().isSkyVisible(player.getBlockPos())) {
            player.setOnFireFor(4);
        }
    }

    private void setVampire(ServerPlayerEntity player, boolean enabled) {
        if (enabled) {
            player.addCommandTag(VAMPIRE_TAG);
            setThirst(player, 20);
        } else {
            player.removeCommandTag(VAMPIRE_TAG);
            setThirst(player, 0);
        }
    }

    private boolean isVampire(ServerPlayerEntity player) {
        return player.getCommandTags().contains(VAMPIRE_TAG);
    }

    private int getThirst(ServerPlayerEntity player) {
        Scoreboard scoreboard = player.getScoreboard();
        ScoreboardObjective objective = getObjective(scoreboard);
        ScoreAccess score = scoreboard.getOrCreateScore(player, objective);
        return score.getScore();
    }

    private void setThirst(ServerPlayerEntity player, int value) {
        Scoreboard scoreboard = player.getScoreboard();
        ScoreboardObjective objective = getObjective(scoreboard);
        ScoreAccess score = scoreboard.getOrCreateScore(player, objective);
        score.setScore(value);
    }

    private ScoreboardObjective getObjective(Scoreboard scoreboard) {
        ScoreboardObjective objective = scoreboard.getNullableObjective(BLOOD_OBJECTIVE);
        if (objective == null) {
            objective = scoreboard.addObjective(
                BLOOD_OBJECTIVE,
                ScoreboardCriterion.DUMMY,
                Text.literal("Sede de Sangue"),
                ScoreboardCriterion.RenderType.INTEGER,
                true,
                null
            );
        }
        return objective;
    }
}
