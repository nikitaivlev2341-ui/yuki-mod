package com.yukimod.client;

import com.yukimod.YukiMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class YukiClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(YukiMod.YUKI, YukiRenderer::new);
    }
}
