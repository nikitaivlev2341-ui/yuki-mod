package com.yukimod.client;

import com.yukimod.entity.YukiEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.util.math.MathHelper;

/** Модель як у гравця (тонкі руки) + позинг під емоції та перенесення на руках. */
public class YukiModel extends PlayerEntityModel<YukiEntity> {
    public YukiModel(ModelPart root) { super(root, true); }

    @Override
    public void setAngles(YukiEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch) {
        super.setAngles(e, limbAngle, limbDistance, t, headYaw, headPitch);

        if (e.isCarried()) {
            // руки обіймають за шию, ноги звішуються вперед
            rightArm.pitch = -1.1f; rightArm.yaw = -0.6f; rightArm.roll = 0f;
            leftArm.pitch = -1.1f;  leftArm.yaw = 0.6f;  leftArm.roll = 0f;
            rightLeg.pitch = -0.5f; leftLeg.pitch = -0.5f;
            rightLeg.yaw = 0.05f;   leftLeg.yaw = -0.05f;
            head.roll = 0.12f;
        }

        switch (e.getEmotion()) {
            case HAPPY -> {
                rightArm.pitch = -2.7f; leftArm.pitch = -2.7f;
                rightArm.roll = -0.4f + MathHelper.sin(t * 0.6f) * 0.25f;
                leftArm.roll = 0.4f - MathHelper.sin(t * 0.6f) * 0.25f;
                head.roll = MathHelper.sin(t * 0.3f) * 0.1f;
            }
            case LOVE -> {
                if (!e.isCarried()) {
                    rightArm.pitch = -1.3f; leftArm.pitch = -1.3f;
                    rightArm.yaw = -0.5f + MathHelper.sin(t * 0.3f) * 0.15f;
                    leftArm.yaw = 0.5f - MathHelper.sin(t * 0.3f) * 0.15f;
                }
                head.pitch += 0.1f; head.roll = 0.15f;
            }
            case SHY -> {
                head.pitch = 0.35f; head.yaw += 0.35f;
                if (!e.isCarried()) {
                    rightArm.pitch = -0.95f; leftArm.pitch = -0.95f;
                    rightArm.yaw = -0.7f; leftArm.yaw = 0.7f;
                }
            }
            case ANGRY -> {
                rightArm.pitch = -0.9f; leftArm.pitch = -0.9f;
                rightArm.yaw = -1.1f; leftArm.yaw = 1.1f;
                head.yaw += 0.6f; head.pitch = -0.05f;
            }
            case SAD -> {
                head.pitch = 0.5f;
                rightArm.pitch = 0.1f; leftArm.pitch = 0.1f;
                rightArm.roll = 0.1f; leftArm.roll = -0.1f;
            }
            case COLD -> {
                rightArm.pitch = -0.9f; leftArm.pitch = -0.9f;
                rightArm.yaw = -0.9f; leftArm.yaw = 0.9f;
                head.yaw += MathHelper.sin(t * 3f) * 0.04f;
                body.yaw = MathHelper.sin(t * 2.8f) * 0.04f;
            }
            case SURPRISED -> {
                rightArm.pitch = -0.4f; leftArm.pitch = -0.4f;
                rightArm.roll = -0.5f; leftArm.roll = 0.5f;
                head.pitch = -0.15f;
            }
            case WAVE -> {
                rightArm.pitch = -2.9f;
                rightArm.roll = -0.15f + MathHelper.sin(t * 0.5f) * 0.6f;
            }
            default -> {}
        }

        // синхронізуємо шар одягу з основним
        hat.copyTransform(head);
        jacket.copyTransform(body);
        leftPants.copyTransform(leftLeg);
        rightPants.copyTransform(rightLeg);
        leftSleeve.copyTransform(leftArm);
        rightSleeve.copyTransform(rightArm);
    }
}
