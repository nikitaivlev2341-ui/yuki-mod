package com.yukimod.client;

import com.yukimod.YukiMod;
import com.yukimod.entity.YukiEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class YukiRenderer extends BipedEntityRenderer<YukiEntity, YukiModel> {
    private static final Identifier TEXTURE = new Identifier(YukiMod.MODID, "textures/entity/yuki.png");

    public YukiRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new YukiModel(ctx.getPart(EntityModelLayers.PLAYER_SLIM)), 0.5f);
        addFeature(new OutfitFeature(this));
    }

    @Override
    public Identifier getTexture(YukiEntity entity) { return TEXTURE; }
}
