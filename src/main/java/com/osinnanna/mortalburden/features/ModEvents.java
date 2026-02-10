package com.osinnanna.mortalburden.features;

import com.osinnanna.mortalburden.MortalBurden;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.rule.GameRules;

import java.util.*;

public final class ModEvents {
    public static void register() {
        // Register tick handler for Death Echo expiration and Burden Score decay
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long currentTick = server.getTicks();
            
            // Process Death Echo expirations
            Iterator<UUID> iterator = FeatureState.DEATH_PAYLOADS.keySet().iterator();
            while (iterator.hasNext()) {
                UUID playerId = iterator.next();
                FeatureState.DeathEchoPayload payload = FeatureState.DEATH_PAYLOADS.get(playerId);
                if (payload != null && currentTick >= payload.expiresAtTick) {
                    iterator.remove();
                    ServerPlayerEntity player = server.getPlayerManager().getPlayer(playerId);
                    if (player != null) {
                        player.sendMessage(net.minecraft.text.Text.literal("§7Your Death Echo has faded..."), false);
                    }
                }
            }
            
            // Burden Score decay every minute (1200 ticks)
            if (currentTick % 1200 == 0) {
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    UUID playerId = player.getUuid();
                    int decay = player.getEntityWorld().getGameRules().getValue(ModGameRules.BURDEN_DECAY_PER_MIN);
                    int current = FeatureState.getBurden(playerId);
                    if (current > 0) {
                        FeatureState.setBurden(playerId, current - decay);
                    }
                }
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            var world = newPlayer.getEntityWorld();
            var rules = world.getGameRules();

            // Inventory penalty applies only when keepInventory is true and our gamerule toggle is enabled
            boolean keepInv = rules.getValue(GameRules.KEEP_INVENTORY);
            boolean invPenaltyEnabled = rules.getValue(ModGameRules.ENABLE_INVENTORY_PENALTY);
            boolean soulboundEnabled = rules.getValue(ModGameRules.ENABLE_SOULBOUND);
//            boolean soulboundConsumes = rules.getValue(ModGameRules.SOULBOUND_CONSUMES_ON_SAVE);
            
            List<ItemStack> deletedStacks = new ArrayList<>();
            if (keepInv && invPenaltyEnabled) {
                deletedStacks = applyMainInventoryPenaltyOnRespawn(newPlayer, oldPlayer, soulboundEnabled);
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

            // Feature: Death Echo (full implementation with reclaim)
            if (rules.getValue(ModGameRules.ENABLE_DEATH_ECHO) && !deletedStacks.isEmpty()) {
                var deathPos = oldPlayer.getBlockPos();
                try {
                    var serverWorld = newPlayer.getEntityWorld();
                    long lifespanTicks = rules.getValue(ModGameRules.DEATH_ECHO_LIFESPAN_TICKS);
                    assert serverWorld.getServer() != null;
                    long expiresAt = serverWorld.getServer().getTicks() + lifespanTicks;
                    
                    // Store death echo payload
                    FeatureState.DeathEchoPayload payload = new FeatureState.DeathEchoPayload(
                        deathPos, expiresAt, new ArrayList<>(deletedStacks)
                    );
                    FeatureState.DEATH_PAYLOADS.put(newPlayer.getUuid(), payload);
                    
                    // Visual marker
                    double x = deathPos.getX() + 0.5;
                    double y = deathPos.getY() + 0.5;
                    double z = deathPos.getZ() + 0.5;
                    serverWorld.spawnParticles(net.minecraft.particle.ParticleTypes.SOUL, x, y, z, 80, 0.8, 0.8, 0.8, 0.01);
                    
                    int seconds = (int) (lifespanTicks / 20);
                    newPlayer.sendMessage(net.minecraft.text.Text.literal(
                        "§7A Death Echo lingers at §f" + deathPos.getX() + ", " + deathPos.getY() + ", " + deathPos.getZ() + 
                        " §7(~" + seconds + "s). Use /reclaim to recover some items."), false);
                } catch (Exception e) {
                    MortalBurden.LOGGER.warn("[MortalBurden] Failed to create Death Echo: {}", e.toString());
                }
            }

            // Feature: Burden Score (increment on death)
            if (rules.getValue(ModGameRules.ENABLE_BURDEN_SCORE)) {
                UUID playerId = newPlayer.getUuid();
                int current = FeatureState.getBurden(playerId);
                int perDeath = rules.getValue(ModGameRules.BURDEN_PER_DEATH);
                int cap = rules.getValue(ModGameRules.BURDEN_CAP);
                int newBurden = Math.min(cap, current + perDeath);
                FeatureState.setBurden(playerId, newBurden);
                
                // Apply burden effects based on thresholds
                int minorThreshold = rules.getValue(ModGameRules.BURDEN_MINOR_THRESHOLD);
                int majorThreshold = rules.getValue(ModGameRules.BURDEN_MAJOR_THRESHOLD);
                
                if (newBurden >= majorThreshold) {
                    newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 20 * 60, 1));
                    newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 20 * 60, 1));
                    newPlayer.sendMessage(net.minecraft.text.Text.literal("§4Your burden weighs heavily... (" + newBurden + "/" + cap + ")"), false);
                } else if (newBurden >= minorThreshold) {
                    newPlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 20 * 30, 0));
                    newPlayer.sendMessage(net.minecraft.text.Text.literal("§6You feel burdened... (" + newBurden + "/" + cap + ")"), false);
                }
            }
        });
    }

    private static List<ItemStack> applyMainInventoryPenaltyOnRespawn(PlayerEntity target, ServerPlayerEntity context, boolean soulboundEnabled) {
        var world = target.getEntityWorld();
        Difficulty difficulty = world.getDifficulty();
        boolean isHardCore = Objects.requireNonNull(world.getServer()).isHardcore();
        int deletePercent = DeathPenalty.percentFor(difficulty, isHardCore);

        Random random = target.getRandom();
        PlayerInventory inv = target.getInventory();
        DefaultedList<ItemStack> main = inv.getMainStacks();
        
        List<ItemStack> deletedStacks = new ArrayList<>();
        UUID playerId = target.getUuid();
        
        for (int i = 0; i < main.size(); i++) {
            ItemStack stack = main.get(i);
            if (stack == null || stack.isEmpty()) continue;
            
            // Check if slot is soulbound
            if (soulboundEnabled && FeatureState.SOULBOUND_SLOTS.containsKey(playerId)) {
                if (FeatureState.SOULBOUND_SLOTS.get(playerId).contains(i)) {
                    continue; // Skip soulbound items
                }
            }
            
            boolean delete = DeathPenalty.shouldDelete(random, deletePercent);
            if (delete) {
                deletedStacks.add(stack.copy());
                main.set(i, ItemStack.EMPTY);
            }
        }
        
        return deletedStacks;
    }
}