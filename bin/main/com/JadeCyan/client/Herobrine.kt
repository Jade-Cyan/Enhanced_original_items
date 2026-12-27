package com.JadeCyan.client

import com.JadeCyan.Enhanced_original_items.entities.HerobrineEntity
import net.minecraft.client.model.Dilation
import net.minecraft.client.model.ModelData
import net.minecraft.client.model.ModelPart
import net.minecraft.client.model.ModelPartBuilder
import net.minecraft.client.model.ModelTransform
import net.minecraft.client.model.TexturedModelData
import net.minecraft.client.render.VertexConsumer
import net.minecraft.client.render.entity.model.EntityModel
import net.minecraft.client.util.math.MatrixStack

class Herobrine(modelRoot: ModelPart) : EntityModel<HerobrineEntity>() {

    private val root: ModelPart = modelRoot.getChild("root")
    private val waist: ModelPart = root.getChild("waist")
    private val body: ModelPart = waist.getChild("body")
    private val cape: ModelPart = body.getChild("cape")
    private val head: ModelPart = body.getChild("head")
    private val helmet: ModelPart = head.getChild("helmet")
    private val rightArm: ModelPart = body.getChild("rightArm")
    private val rightItem: ModelPart = rightArm.getChild("rightItem")
    private val leftArm: ModelPart = body.getChild("leftArm")
    private val leftItem: ModelPart = leftArm.getChild("leftItem")
    private val rightLeg: ModelPart = root.getChild("rightLeg")
    private val leftLeg: ModelPart = root.getChild("leftLeg")

    override fun setAngles(
        entity: HerobrineEntity,
        limbSwing: Float,
        limbSwingAmount: Float,
        ageInTicks: Float,
        netHeadYaw: Float,
        headPitch: Float
    ) {
        head.yaw = netHeadYaw * (Math.PI.toFloat() / 180.0f)
        head.pitch = headPitch * (Math.PI.toFloat() / 180.0f)
    }

    override fun render(
        matrices: MatrixStack,
        vertexConsumer: VertexConsumer,
        light: Int,
        overlay: Int,
        red: Float,
        green: Float,
        blue: Float,
        alpha: Float
    ) {
        root.render(matrices, vertexConsumer, light, overlay, red, green, blue, alpha)
    }

    companion object {
        fun getTexturedModelData(): TexturedModelData {
            val modelData = ModelData()
            val modelPartData = modelData.root

            val root = modelPartData.addChild(
                "root",
                ModelPartBuilder.create(),
                ModelTransform.pivot(0.0f, 24.0f, 0.0f)
            )

            val waist = root.addChild(
                "waist",
                ModelPartBuilder.create(),
                ModelTransform.pivot(0.0f, -12.0f, 0.0f)
            )

            val body = waist.addChild(
                "body",
                ModelPartBuilder.create().uv(16, 16)
                    .cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, Dilation(0.0f)),
                ModelTransform.pivot(0.0f, -12.0f, 0.0f)
            )

            val cape = body.addChild(
                "cape",
                ModelPartBuilder.create(),
                ModelTransform.pivot(0.0f, 0.0f, 2.0f)
            )

            val head = body.addChild(
                "head",
                ModelPartBuilder.create().uv(0, 0)
                    .cuboid(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, Dilation(0.0f)),
                ModelTransform.pivot(0.0f, 0.0f, 0.0f)
            )

            val helmet = head.addChild(
                "helmet",
                ModelPartBuilder.create(),
                ModelTransform.pivot(0.0f, 24.0f, 0.0f)
            )

            val rightArm = body.addChild(
                "rightArm",
                ModelPartBuilder.create().uv(40, 16)
                    .cuboid(-3.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, Dilation(0.0f)),
                ModelTransform.pivot(-5.0f, 2.0f, 0.0f)
            )

            val rightItem = rightArm.addChild(
                "rightItem",
                ModelPartBuilder.create(),
                ModelTransform.pivot(-1.0f, 7.0f, 1.0f)
            )

            val leftArm = body.addChild(
                "leftArm",
                ModelPartBuilder.create().uv(32, 48)
                    .cuboid(-1.0f, -2.0f, -2.0f, 4.0f, 12.0f, 4.0f, Dilation(0.0f)),
                ModelTransform.pivot(5.0f, 2.0f, 0.0f)
            )

            val leftItem = leftArm.addChild(
                "leftItem",
                ModelPartBuilder.create(),
                ModelTransform.pivot(1.0f, 7.0f, 1.0f)
            )

            val rightLeg = root.addChild(
                "rightLeg",
                ModelPartBuilder.create().uv(0, 16)
                    .cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, Dilation(0.0f)),
                ModelTransform.pivot(-1.9f, -12.0f, 0.0f)
            )

            val leftLeg = root.addChild(
                "leftLeg",
                ModelPartBuilder.create().uv(16, 48)
                    .cuboid(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f, Dilation(0.0f)),
                ModelTransform.pivot(1.9f, -12.0f, 0.0f)
            )

            return TexturedModelData.of(modelData, 64, 64)
        }
    }
}