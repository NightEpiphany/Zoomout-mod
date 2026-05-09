package com.moigferdsrte.zoomout;

import com.moigferdsrte.zoomout.client.ZoomoutClientZoomState;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ZoomoutClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ZoomoutClientZoomState.registerClient();
    }
}
