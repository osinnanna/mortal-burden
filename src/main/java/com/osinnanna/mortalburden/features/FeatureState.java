package com.osinnanna.mortalburden.features;

import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory state for per-player feature data.
 * This avoids persistence complexity while providing functional gameplay.
 */
public final class FeatureState {
    private FeatureState() {}

    public static final class DeathEchoPayload {
        public final BlockPos pos;
        public final long expiresAtTick;
        public final List<ItemStack> deletedStacks; // shallow copies

        public DeathEchoPayload(BlockPos pos, long expiresAtTick, List<ItemStack> deletedStacks) {
            this.pos = pos;
            this.expiresAtTick = expiresAtTick;
            this.deletedStacks = deletedStacks;
        }
    }

    // Last death payload by player UUID
    public static final Map<UUID, DeathEchoPayload> DEATH_PAYLOADS = new ConcurrentHashMap<>();

    // Soulbound: track bound main-inventory slot indices per player
    public static final Map<UUID, Set<Integer>> SOULBOUND_SLOTS = new ConcurrentHashMap<>();

    // Burden score per player (0..100)
    public static final Map<UUID, Integer> BURDEN_SCORE = new ConcurrentHashMap<>();

    public static int getBurden(UUID id) {
        return BURDEN_SCORE.getOrDefault(id, 0);
    }
    public static void setBurden(UUID id, int value) {
        BURDEN_SCORE.put(id, Math.max(0, Math.min(100, value)));
    }

    public static void clearAllFor(UUID id) {
        DEATH_PAYLOADS.remove(id);
        // do not clear soulbound here; it is semi-permanent until changed
    }
}
