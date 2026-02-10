package com.osinnanna.mortalburden;

import com.osinnanna.mortalburden.features.ModCommands;
import com.osinnanna.mortalburden.features.ModEvents;
import com.osinnanna.mortalburden.features.ModGameRules;
import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MortalBurden implements ModInitializer {
	public static final String MOD_ID = "mortalburden";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("MOD {} is LOADED", MOD_ID);
        LOGGER.info("Loading ModEvents");
        ModEvents.register();
        ModGameRules.init();
        ModCommands.register();
	}
}