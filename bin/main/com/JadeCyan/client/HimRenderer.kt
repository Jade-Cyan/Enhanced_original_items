package com.JadeCyan.client

import com.JadeCyan.Enhanced_original_items.entities.HerobrineEntity
import com.JadeCyan.client.Herobrine
import net.minecraft.client.render.entity.EntityRendererFactory
import net.minecraft.client.render.entity.MobEntityRenderer
import net.minecraft.util.Identifier

class HimRenderer(context: EntityRendererFactory.Context) :
    MobEntityRenderer<HerobrineEntity, Herobrine>(
        context,
        Herobrine(context.getPart(EnhancedOriginalItemsClient.HIM_LAYER)),
        0.5f
    ) {
    override fun getTexture(entity: HerobrineEntity): Identifier =
        Identifier("enhanced_original_items", "textures/entity/him.png")
}