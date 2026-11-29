package com.JadeCyan.Enhanced_original_items

import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.event.player.UseItemCallback
import net.minecraft.entity.LivingEntity
import net.minecraft.entity.effect.StatusEffectInstance
import net.minecraft.entity.effect.StatusEffects
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.entity.projectile.ArrowEntity
import net.minecraft.entity.projectile.FireballEntity
import net.minecraft.entity.projectile.SpectralArrowEntity
import net.minecraft.item.ItemStack
import net.minecraft.item.Items
import net.minecraft.util.Hand
import net.minecraft.util.TypedActionResult
import net.minecraft.world.World
import org.slf4j.Logger
import org.slf4j.LoggerFactory

class Enhanced_original_items : ModInitializer {
    companion object {
        const val MOD_ID = "enhanced_original_items"
        val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)
    }

    override fun onInitialize() {
        LOGGER.info("Initializing Enhanced_original_items...")

        // 1. 注册服务器每 tick 事件，遍历所有玩家
        ServerTickEvents.END_SERVER_TICK.register { server ->
            for (player in server.playerManager.playerList) {
                // 只在服务端逻辑中执行（ServerTickEvents 本身就是服务端，这里再保险判断一次）
                if (player.world.isClient) continue

                // --- EyeOfEnder 逻辑：末影之眼发光 + 夜视 ---
                if (player.age % 40 == 0) {
                    handleEyeOfEnder(player)
                }

                // --- FireItems 逻辑：手持烈焰物品着火 ---
                if (player.age % 20 == 0) {
                    handleHotItems(player)
                }

                // ---Wearing 逻辑：全套下界合金盔甲抗火 ---
                if (player.age % 40 == 0) {
                    handleNetheriteArmor(player)
                }
            }
        }

        // 2. 注册 UseItemCallback
        UseItemCallback.EVENT.register { player, world, hand ->
            handleThrowableItems(player, world, hand)
        }
    }

    // ======================== EyeOfEnder ================================
    private fun handleEyeOfEnder(player: PlayerEntity) {
        val isHoldingEye = player.mainHandStack.item == Items.ENDER_EYE ||
                player.offHandStack.item == Items.ENDER_EYE
        if (!isHoldingEye) return

        val box = player.boundingBox.expand(100.0, 100.0, 100.0)
        val entities = player.world.getEntitiesByClass(
            LivingEntity::class.java, box
        ) { it != player && it.squaredDistanceTo(player) <= 100.0 * 100.0 }

        for (entity in entities) {
            entity.addStatusEffect(StatusEffectInstance(StatusEffects.GLOWING, 80, 0, false, false))
        }
        // 夜视只给玩家自己加一次，不用放在循环里
        player.addStatusEffect(StatusEffectInstance(StatusEffects.NIGHT_VISION, 9999, 0, false, false))
    }

    // ==================== FireItems ====================
    private fun handleHotItems(player: PlayerEntity) {
        val mainHandItem = player.mainHandStack.item
        val offHandItem = player.offHandStack.item
        val isHoldingHotItem = mainHandItem == Items.BLAZE_ROD ||
                mainHandItem == Items.BLAZE_POWDER ||
                mainHandItem == Items.MAGMA_BLOCK ||
                offHandItem == Items.BLAZE_ROD ||
                offHandItem == Items.BLAZE_POWDER ||
                offHandItem == Items.MAGMA_BLOCK

        if (isHoldingHotItem) {
            player.setOnFireFor(2)
        }
    }

    // ==================== Wearing ====================
    private fun handleNetheriteArmor(player: PlayerEntity) {
        val isWearingFullNetherite =
            player.inventory.armor[0].item == Items.NETHERITE_BOOTS &&
            player.inventory.armor[1].item == Items.NETHERITE_LEGGINGS &&
            player.inventory.armor[2].item == Items.NETHERITE_CHESTPLATE &&
            player.inventory.armor[3].item == Items.NETHERITE_HELMET

        if (isWearingFullNetherite) {
            player.addStatusEffect(StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 9999, 0, false, false))
        }
    }

    // ==================== throw ====================
    private fun handleThrowableItems(player: PlayerEntity, world: World, hand: Hand): TypedActionResult<ItemStack> {
        val stack = player.getStackInHand(hand)

        // 不在潜行状态，或者物品不匹配，就放行给原版逻辑
        if (!player.isSneaking || (
            stack.item != Items.FIRE_CHARGE &&
            stack.item != Items.ARROW &&
            stack.item != Items.SPECTRAL_ARROW &&
            stack.item != Items.TIPPED_ARROW
        )) {
            return TypedActionResult.pass(stack)
        }

        // 客户端只返回成功，让服务端去实际生成实体
        if (world.isClient) {
            return TypedActionResult.success(stack, true)
        }

        val direction = player.rotationVecClient
        val spawnX = player.x + direction.x
        val spawnY = player.y + player.getEyeHeight(player.pose) + direction.y
        val spawnZ = player.z + direction.z

        if (stack.item == Items.FIRE_CHARGE) {
            val fireball = FireballEntity(world, player, direction.x, direction.y, direction.z, 1)
            fireball.setPosition(spawnX, spawnY, spawnZ)
            fireball.setVelocity(direction.x, direction.y, direction.z, 1.5f, 0.0f)
            world.spawnEntity(fireball)
        } else {
            val projectile = when (stack.item) {
                Items.SPECTRAL_ARROW -> SpectralArrowEntity(world, player)
                else -> ArrowEntity(world, player)
            }

            if (stack.item == Items.TIPPED_ARROW && projectile is ArrowEntity) {
                projectile.initFromStack(stack)
            } else if (stack.item == Items.ARROW) {
                projectile.damage = 4.0
            }

            projectile.setPosition(spawnX, spawnY, spawnZ)
            projectile.setVelocity(direction.x, direction.y, direction.z, 2.5f, 0.0f)
            world.spawnEntity(projectile)
        }

        stack.decrement(1)
        return TypedActionResult.success(stack, false)
    }
}