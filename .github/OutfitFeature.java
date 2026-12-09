package com.yukimod.client;

import com.yukimod.YukiMod;
import com.yukimod.entity.Legwear;
import com.yukimod.entity.Outfit;
import com.yukimod.entity.YukiEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Малює колготки та одяг поверх тіла (текстури лише у «зовнішньому» шарі скіна). */
public class OutfitFeature extends FeatureRenderer<YukiEntity, YukiModel> {
    public OutfitFeature(FeatureRendererContext<YukiEntity, YukiModel> ctx) { super(ctx); }

    @Override
    public void render(MatrixStack m, VertexConsumerProvider v, int light, YukiEntity e,
                       float limbAngle, float limbDistance, float tickDelta, float anim, float headYaw, float headPitch) {
        if (e.isInvisible()) return;
        Legwear lw = e.getLegwear();
        if (lw != Legwear.NONE) {
            renderModel(getContextModel(), new Identifier(YukiMod.MODID, "textures/entity/legwear/" + lw.id + ".png"), m, v, light, e, 1f, 1f, 1f);
        }
        Outfit o = e.getOutfit();
        renderModel(getContextModel(), new Identifier(YukiMod.MODID, "textures/entity/outfit/" + o.id + ".png"), m, v, light, e, 1f, 1f, 1f);
    }
}
