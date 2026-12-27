package com.JadeCyan.client

import com.JadeCyan.Enhanced_original_items.entities.HerobrineEntity
import com.JadeCyan.client.Herobrine
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry
import net.minecraft.client.render.entity.model.EntityModelLayer
import net.minecraft.util.Identifier

object EnhancedOriginalItemsClient : ClientModInitializer {

    val HIM_LAYER = EntityModelLayer(Identifier("enhanced_original_items", "him"), "main")

    override fun onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(HIM_LAYER) { Herobrine.getTexturedModelData() }
        EntityRendererRegistry.register(HerobrineEntity.TYPE) { ctx -> HimRenderer(ctx) }
    }
}