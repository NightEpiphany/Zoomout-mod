package com.moigferdsrte.zoomout;

import com.moigferdsrte.zoomout.network.ZoomoutNetworking;
import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Zoomout implements ModInitializer {
	public static final String MOD_ID = "zoomout";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ZoomoutNetworking.registerCommon();
		LOGGER.info("Zoomout initialized.");
	}
}