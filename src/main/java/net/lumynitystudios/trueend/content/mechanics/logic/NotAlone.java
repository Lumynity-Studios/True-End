package net.lumynitystudios.trueend.content.mechanics.logic;

import net.lumynitystudios.trueend.core.network.Variables;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import static net.lumynitystudios.trueend.core.registries.to_port.Dimensions.BTD;

public class NotAlone {
    public static void grantAdvancement(ServerPlayer player) {
        if (!((player.level().dimension()) == BTD)) return;
        if (!Variables.doRandomEvents) return;
        if (!(Math.random() < Variables.randomEventChance)) return;

        Advancement advancement = player.server.getAdvancements().getAdvancement(ResourceLocation.parse("true_end:not_alone"));
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
        if (!progress.isDone()) {
            for (String criteria : progress.getRemainingCriteria()) {
                player.getAdvancements().award(advancement, criteria);
            }
        }
    }
}
