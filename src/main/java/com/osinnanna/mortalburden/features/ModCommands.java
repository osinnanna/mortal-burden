package com.osinnanna.mortalburden.features;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class ModCommands {
    private ModCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            registerReclaimCommand(dispatcher);
            registerSoulboundCommand(dispatcher);
            registerBurdenCommand(dispatcher);
        });
    }

    private static void registerReclaimCommand(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("reclaim")
            .executes(context -> {
                ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                UUID playerId = player.getUuid();
                
                FeatureState.DeathEchoPayload payload = FeatureState.DEATH_PAYLOADS.get(playerId);
                if (payload == null) {
                    player.sendMessage(Text.literal("§cNo Death Echo to reclaim."), false);
                    return 0;
                }
                
                // Check if player is near death location
                double distance = player.getBlockPos().toCenterPos().distanceTo(payload.pos.toCenterPos());
                if (distance > 5.0) {
                    player.sendMessage(Text.literal("§cYou must be within 5 blocks of your Death Echo (at " + 
                        payload.pos.getX() + ", " + payload.pos.getY() + ", " + payload.pos.getZ() + ")"), false);
                    return 0;
                }
                
                // Calculate reclaim percentage
                int reclaimPercent = player.getEntityWorld().getGameRules().getValue(ModGameRules.DEATH_ECHO_RECLAIM_PERCENT);
                int itemsRecovered = 0;
                
                for (ItemStack stack : payload.deletedStacks) {
                    if (player.getRandom().nextInt(100) < reclaimPercent) {
                        if (player.getInventory().insertStack(stack.copy())) {
                            itemsRecovered++;
                        }
                    }
                }
                
                FeatureState.DEATH_PAYLOADS.remove(playerId);
                player.sendMessage(Text.literal("§aReclaimed " + itemsRecovered + " items from your Death Echo."), false);
                
                // Visual feedback
                var serverWorld = player.getEntityWorld();
                serverWorld.spawnParticles(net.minecraft.particle.ParticleTypes.SOUL_FIRE_FLAME,
                    payload.pos.getX() + 0.5, payload.pos.getY() + 0.5, payload.pos.getZ() + 0.5, 
                    50, 0.5, 0.5, 0.5, 0.05);
                
                return 1;
            })
        );
    }

    private static void registerSoulboundCommand(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("soulbound")
            .then(CommandManager.argument("slot", IntegerArgumentType.integer(0, 35))
                .executes(context -> {
                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                    
                    if (!player.getEntityWorld().getGameRules().getValue(ModGameRules.ENABLE_SOULBOUND)) {
                        player.sendMessage(Text.literal("§cSoulbound is disabled."), false);
                        return 0;
                    }
                    
                    int slot = IntegerArgumentType.getInteger(context, "slot");
                    UUID playerId = player.getUuid();
                    
                    Set<Integer> soulboundSlots = FeatureState.SOULBOUND_SLOTS.computeIfAbsent(playerId, k -> new HashSet<>());
                    int maxSlots = player.getEntityWorld().getGameRules().getValue(ModGameRules.SOULBOUND_SLOTS);
                    
                    if (soulboundSlots.contains(slot)) {
                        soulboundSlots.remove(slot);
                        player.sendMessage(Text.literal("§7Slot " + slot + " is no longer soulbound."), false);
                    } else {
                        if (soulboundSlots.size() >= maxSlots) {
                            player.sendMessage(Text.literal("§cYou can only bind " + maxSlots + " slot(s). Unbind a slot first."), false);
                            return 0;
                        }
                        soulboundSlots.add(slot);
                        player.sendMessage(Text.literal("§aSlot " + slot + " is now soulbound! (" + soulboundSlots.size() + "/" + maxSlots + ")"), false);
                    }
                    
                    return 1;
                })
            )
            .executes(context -> {
                ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                UUID playerId = player.getUuid();
                
                Set<Integer> soulboundSlots = FeatureState.SOULBOUND_SLOTS.get(playerId);
                if (soulboundSlots == null || soulboundSlots.isEmpty()) {
                    player.sendMessage(Text.literal("§7You have no soulbound slots."), false);
                } else {
                    player.sendMessage(Text.literal("§aSoulbound slots: " + soulboundSlots), false);
                }
                return 1;
            })
        );
    }

    private static void registerBurdenCommand(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("burden")
            .executes(context -> {
                ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                UUID playerId = player.getUuid();
                
                if (!player.getEntityWorld().getGameRules().getValue(ModGameRules.ENABLE_BURDEN_SCORE)) {
                    player.sendMessage(Text.literal("§cBurden Score is disabled."), false);
                    return 0;
                }
                
                int burden = FeatureState.getBurden(playerId);
                int cap = player.getEntityWorld().getGameRules().getValue(ModGameRules.BURDEN_CAP);
                
                player.sendMessage(Text.literal("§7Your current burden: §f" + burden + "/" + cap), false);
                return 1;
            })
        );
    }
}
