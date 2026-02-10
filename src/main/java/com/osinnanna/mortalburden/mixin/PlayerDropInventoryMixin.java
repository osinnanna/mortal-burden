package com.osinnanna.mortalburden.mixin;

import com.osinnanna.mortalburden.features.DeathPenalty;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.world.rule.GameRules;
import com.osinnanna.mortalburden.features.ModGameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerDropInventoryMixin {

    @Inject(method = "dropInventory", at = @At("HEAD"))
    private void mortalburden$editMainBeforeDrop(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) {
            return;
        }

        var world = serverPlayer.getEntityWorld();

        boolean keepInv = world.getGameRules().getValue(GameRules.KEEP_INVENTORY);
        if (keepInv) return;
        // Respect mod gamerule toggle for inventory penalty when keepInventory is false (drop on death)
        boolean penaltyEnabled = world.getGameRules().getValue(ModGameRules.ENABLE_INVENTORY_PENALTY);
        if (!penaltyEnabled) {
            return;
        }

        Difficulty difficulty = world.getDifficulty();
        assert world.getServer() != null;
        boolean isHardcore = world.getServer().isHardcore();
        int deletePercent = DeathPenalty.percentFor(difficulty, isHardcore);
        Random random = serverPlayer.getRandom();

        PlayerInventory inv = serverPlayer.getInventory();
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