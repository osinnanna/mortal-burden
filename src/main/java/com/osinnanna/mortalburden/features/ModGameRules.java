package com.osinnanna.mortalburden.features;

import com.osinnanna.mortalburden.MortalBurden;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.world.rule.GameRule;
import net.minecraft.world.rule.GameRuleCategory;

/**
 * Registers custom gamerules for the MortalBurden mod using the Registry-based Builder.
 */
public final class ModGameRules {
    private ModGameRules() {}

    // Existing toggles
    public static GameRule<Boolean> ENABLE_INVENTORY_PENALTY;
    public static GameRule<Boolean> ENABLE_BURDEN_DEBUFFS;
    public static GameRule<Boolean> ENABLE_FRAGILE_HEARTS;
    public static GameRule<Boolean> ENABLE_GRIEF_WEIGHT;
    public static GameRule<Boolean> ENABLE_MEMORY_GRACE;

    // New Feature: Death Echo
    public static GameRule<Boolean> ENABLE_DEATH_ECHO;
    public static GameRule<Boolean> DEATH_ECHO_SPAWNS_WRAITHS;
    public static GameRule<Integer> DEATH_ECHO_LIFESPAN_TICKS;
    public static GameRule<Integer> DEATH_ECHO_RECLAIM_PERCENT;

    // New Feature: Burden Score
    public static GameRule<Boolean> ENABLE_BURDEN_SCORE;
    public static GameRule<Integer> BURDEN_PER_DEATH;
    public static GameRule<Integer> BURDEN_DECAY_PER_MIN;
    public static GameRule<Integer> BURDEN_MINOR_THRESHOLD;
    public static GameRule<Integer> BURDEN_MAJOR_THRESHOLD;
    public static GameRule<Integer> BURDEN_CAP;

    // New Feature: Soulbound Charms
    public static GameRule<Boolean> ENABLE_SOULBOUND;
    public static GameRule<Boolean> SOULBOUND_CONSUMES_ON_SAVE;
    public static GameRule<Integer> SOULBOUND_SLOTS;

    public static void init() {
        MortalBurden.LOGGER.info("Registering MortalBurden gamerules");

        ENABLE_INVENTORY_PENALTY = GameRuleBuilder.forBoolean(true)
                .category(GameRuleCategory.DROPS)
                .buildAndRegister(Identifier.of("mortalburden", "enable_inventory_penalty"));

        ENABLE_BURDEN_DEBUFFS = GameRuleBuilder.forBoolean(true)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "enable_burden_debuffs"));

        ENABLE_FRAGILE_HEARTS = GameRuleBuilder.forBoolean(true)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "enable_fragile_hearts"));

        ENABLE_GRIEF_WEIGHT = GameRuleBuilder.forBoolean(true)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "enable_grief_weight"));

        ENABLE_MEMORY_GRACE = GameRuleBuilder.forBoolean(true)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "enable_memory_grace"));

        // Death Echo gamerules
        ENABLE_DEATH_ECHO = GameRuleBuilder.forBoolean(true)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "enable_death_echo"));
        DEATH_ECHO_SPAWNS_WRAITHS = GameRuleBuilder.forBoolean(false)
                .category(GameRuleCategory.SPAWNING)
                .buildAndRegister(Identifier.of("mortalburden", "death_echo_spawns_wraiths"));
        DEATH_ECHO_LIFESPAN_TICKS = GameRuleBuilder.forInteger(20 * 120)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "death_echo_lifespan_ticks"));
        DEATH_ECHO_RECLAIM_PERCENT = GameRuleBuilder.forInteger(20)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "death_echo_reclaim_percent"));

        // Burden Score gamerules
        ENABLE_BURDEN_SCORE = GameRuleBuilder.forBoolean(true)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "enable_burden_score"));
        BURDEN_PER_DEATH = GameRuleBuilder.forInteger(10)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "burden_per_death"));
        BURDEN_DECAY_PER_MIN = GameRuleBuilder.forInteger(1)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "burden_decay_per_min"));
        BURDEN_MINOR_THRESHOLD = GameRuleBuilder.forInteger(20)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "burden_minor_threshold"));
        BURDEN_MAJOR_THRESHOLD = GameRuleBuilder.forInteger(50)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "burden_major_threshold"));
        BURDEN_CAP = GameRuleBuilder.forInteger(100)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "burden_cap"));

        // Soulbound gamerules
        ENABLE_SOULBOUND = GameRuleBuilder.forBoolean(true)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "enable_soulbound"));
        SOULBOUND_CONSUMES_ON_SAVE = GameRuleBuilder.forBoolean(true)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "soulbound_consumes_on_save"));
        SOULBOUND_SLOTS = GameRuleBuilder.forInteger(1)
                .category(GameRuleCategory.PLAYER)
                .buildAndRegister(Identifier.of("mortalburden", "soulbound_slots"));
    }
}