package com.osinnanna.mortalburden.features;

import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;


public class DeathPenalty {
    private DeathPenalty() {}

    public static int percentFor(Difficulty difficulty, boolean hardcore) {
        return switch (difficulty) {
            case PEACEFUL -> 0;
            case EASY -> 20;
            case NORMAL -> 40;
            case HARD -> hardcore ? 80 : 60;
        };
    }

    public static boolean shouldDelete(Random random, int percent) {
        if (percent <= 0) return false;
        if (percent >= 100) return true;

        return random.nextInt(100) < percent;
    }
}
