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
    public static GameRule<Boolean> ENABLE_INVENTORY_PENALTY;
    public static GameRule<Boolean> ENABLE_BURDEN_DEBUFFS;
    public static GameRule<Boolean> ENABLE_FRAGILE_HEARTS;
    public static GameRule<Boolean> ENABLE_GRIEF_WEIGHT;
    public static GameRule<Boolean> ENABLE_MEMORY_GRACE;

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
    }
}