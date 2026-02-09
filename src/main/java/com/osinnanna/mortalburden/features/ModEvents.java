package com.osinnanna.mortalburden.features;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.rule.GameRules;

public final class ModEvents {
    public static void register() {
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            var world = newPlayer.getEntityWorld();
            var rules = world.getGameRules();

            // Inventory penalty applies only when keepInventory is true and our gamerule toggle is enabled
            boolean keepInv = rules.getValue(GameRules.KEEP_INVENTORY);
            boolean invPenaltyEnabled = rules.getValue(ModGameRules.ENABLE_INVENTORY_PENALTY);
            if (keepInv && invPenaltyEnabled) {
                applyMainInventoryPenaltyOnRespawn(newPlayer, oldPlayer);
            }

            // Feature 1: Burden Debuffs (Weakness + Mining Fatigue)
            if (rules.getValue(ModGameRules.ENABLE_BURDEN_DEBUFFS)) {
                int seconds = switch (world.getDifficulty()) {
                    case PEACEFUL -> 10;
                    case EASY -> 20;
                    case NORMAL -> 40;
                    case HARD -> 60;
                };
                int amp = world.getServer().isHardcore() ? 1 : 0; // amplifier 0 or 1
                newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, seconds * 20, amp));
                newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, seconds * 20, amp));
            }

            // Feature 2: Fragile Hearts (respawn with half health + Hunger)
            if (rules.getValue(ModGameRules.ENABLE_FRAGILE_HEARTS)) {
                float half = Math.max(1.0f, newPlayer.getMaxHealth() / 2.0f);
                newPlayer.setHealth(half);
                newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 20 * 30, 0));
            }

            // Feature 3: Grief Weight (Slowness based on inventory fullness)
            if (rules.getValue(ModGameRules.ENABLE_GRIEF_WEIGHT)) {
                PlayerInventory inv = newPlayer.getInventory();
                int filled = 0;
                int total = inv.size();
                for (int i = 0; i < total; i++) {
                    if (!inv.getStack(i).isEmpty()) filled++;
                }
                double fillRatio = total == 0 ? 0.0 : (double) filled / (double) total;
                int amp = Math.min(3, (int) Math.floor(fillRatio * 4)); // 0..3
                if (amp > 0) {
                    newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 20 * 45, amp - 1));
                }
            }

            // Feature 4: Memory Grace (short Night Vision + Resistance)
            if (rules.getValue(ModGameRules.ENABLE_MEMORY_GRACE)) {
                newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 20 * 15, 0));
                newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 20 * 10, 0));
            }
        });
    }

    private static void applyMainInventoryPenaltyOnRespawn(PlayerEntity target, PlayerEntity context) {
        var world = target.getEntityWorld();
        Difficulty difficulty = world.getDifficulty();
        boolean isHardCore = world.getServer().isHardcore();
        int deletePercent = DeathPenalty.percentFor(difficulty, isHardCore);

        Random random = target.getRandom();

        PlayerInventory inv = target.getInventory();
        DefaultedList<ItemStack> main = inv.getMainStacks();

        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (stack == null || stack.isEmpty()) continue;
            boolean delete = DeathPenalty.shouldDelete(random, deletePercent);
            if (delete) {
                main.set(i, ItemStack.EMPTY);
            }
        }
    }
}
