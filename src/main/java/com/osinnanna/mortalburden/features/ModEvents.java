package com.osinnanna.mortalburden.features;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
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
            boolean keepInv = newPlayer.getEntityWorld().getGameRules().getValue(GameRules.KEEP_INVENTORY);
            if (!keepInv) return;

            applyMainInventoryPenaltyOnRespawn(newPlayer, oldPlayer);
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
