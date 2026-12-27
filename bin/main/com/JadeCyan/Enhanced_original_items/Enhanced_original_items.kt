package com.JadeCyan.Enhanced_original_items

import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricDefaultAttributeRegistry
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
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
import net.minecraft.item.Item
import net.minecraft.util.Hand
import net.minecraft.util.TypedActionResult
import net.minecraft.world.World
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import com.JadeCyan.Enhanced_original_items.entities.HerobrineEntity
import net.minecraft.entity.EntityType
import net.minecraft.entity.SpawnGroup
import net.minecraft.server.MinecraftServer
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.util.Identifier
import net.minecraft.util.math.Vec3d
import net.minecraft.world.Heightmap
import net.minecraft.world.RaycastContext
import net.minecraft.util.hit.HitResult
import net.minecraft.entity.SpawnReason
import net.minecraft.server.network.ServerPlayerEntity
import net.minecraft.server.world.ServerWorld
import net.minecraft.block.BedBlock
import net.minecraft.block.HorizontalFacingBlock
import net.minecraft.block.enums.BedPart
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

class Enhanced_original_items : ModInitializer {
    companion object {
        const val MOD_ID = "enhanced_original_items"
        val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)
        private const val HEROBRINE_ROLL_INTERVAL_NANOS = 60L * 60L * 1_000_000_000L
    }

    private var nextHerobrineRollAt = 0L

    override fun onInitialize() {
        LOGGER.info("Initializing Enhanced_original_items...")

        ServerLifecycleEvents.SERVER_STARTED.register {
            nextHerobrineRollAt = System.nanoTime() + HEROBRINE_ROLL_INTERVAL_NANOS
        }

        // 1. 注册服务器每 tick 事件，遍历所有玩家
        ServerTickEvents.END_SERVER_TICK.register { server ->
            val now = System.nanoTime()
            if (nextHerobrineRollAt != 0L && now >= nextHerobrineRollAt) {
                nextHerobrineRollAt = now + HEROBRINE_ROLL_INTERVAL_NANOS
                trySpawnHerobrine(server)
            }

            for (player in server.playerManager.playerList) {
                // 只在服务端逻辑中执行（ServerTickEvents 本身就是服务端，这里再保险判断一次）
                if (player.world.isClient) continue

                // --- EyeOfEnder 逻辑：末影之眼发光 + 夜视 ---
                if (player.age % 40 == 0) {
                    handleEyeOfEnder(player)
                }

                // --- FireItems 逻辑：每 tick 累积霜冻，烈焰效果仍按原频率处理 ---
                handleHotOrColdItems(player)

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
        
        val id = Identifier("enhanced_original_items", "herobrine")
        HerobrineEntity.TYPE = Registry.register(
            Registries.ENTITY_TYPE,
            id,
            EntityType.Builder.create(::HerobrineEntity, SpawnGroup.MONSTER).setDimensions(0.6f, 1.8f).build(id.toString())
        ) as EntityType<HerobrineEntity>
        FabricDefaultAttributeRegistry.register(HerobrineEntity.TYPE, HerobrineEntity.createAttributes())
    }

    private fun trySpawnHerobrine(
        server: MinecraftServer
    ) {
        if (server.worlds.any { world ->
                world.iterateEntities().any { it is HerobrineEntity }
            }
        ) {
            return
        }

        val players = server.playerManager.playerList
        if (players.isEmpty()) return
        val sleepingPlayers = players.filter { it.isSleeping }
        val player = if (sleepingPlayers.isNotEmpty()) {
            sleepingPlayers.random()
        } else {
            players.random()
        }

        val world = player.serverWorld
        val random = world.random

        if (player.isSleeping) {
            if (random.nextFloat() < 0.003f) {
                val bedPos = player.sleepingPosition.orElse(player.blockPos)
                val bedState = world.getBlockState(bedPos)
                val headPos = if (
                    bedState.block is BedBlock &&
                    bedState.get(BedBlock.PART) == BedPart.FOOT
                ) {
                    bedPos.offset(bedState.get(HorizontalFacingBlock.FACING))
                } else {
                    bedPos
                }
                spawnHerobrine(
                    world,
                    Vec3d(headPos.x + 0.5, headPos.y + 0.5625, headPos.z + 0.5),
                    player
                )
            }
            return
        }

        if (random.nextFloat() < 0.0005f) {
            val direction = player.getRotationVec(1.0f)
            val position = Vec3d(
                player.x + direction.x * 3.0,
                player.y + direction.y * 3.0,
                player.z + direction.z * 3.0
            )
            spawnHerobrine(world, position, player)?.applyEncounterEffects(player)
            return
        }

        if (world.isRaining) {
            if (random.nextFloat() < 0.01f) {
                spawnHerobrineAtRandomSurface(player, 70.0, 90.0)
            }
            return
        }

        val isDay = world.timeOfDay % 24000L < 12000L
        if (!isDay) {
            if (random.nextFloat() < 0.01f) {
                spawnHerobrineAtRandomSurface(player, 80.0, 100.0)
            }
            return
        }

        if (random.nextFloat() < 0.01f) {
            val shouldBeVisible = random.nextBoolean()
            val position = findDaytimePosition(player, shouldBeVisible)
            if (position != null) spawnHerobrine(world, position, player)
        }
    }

    private fun spawnHerobrineAtRandomSurface(
        player: ServerPlayerEntity,
        minRadius: Double,
        maxRadius: Double
    ) {
        val random = player.serverWorld.random
        repeat(16) {
            val radius = sqrt(
                random.nextDouble() * (maxRadius * maxRadius - minRadius * minRadius) +
                    minRadius * minRadius
            )
            val angle = random.nextDouble() * Math.PI * 2.0
            val x = floor(player.x + cos(angle) * radius).toInt()
            val z = floor(player.z + sin(angle) * radius).toInt()
            val y = player.serverWorld.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z)
            if (spawnHerobrine(
                    player.serverWorld,
                    Vec3d(x + 0.5, y.toDouble(), z + 0.5),
                    player
                ) != null
            ) {
                return
            }
        }
    }

    private fun findDaytimePosition(
        player: ServerPlayerEntity,
        shouldBeVisible: Boolean
    ): Vec3d? {
        val world = player.serverWorld
        repeat(24) {
            val radius = 16.0 + world.random.nextDouble() * 16.0
            val angle = world.random.nextDouble() * Math.PI * 2.0
            val x = floor(player.x + cos(angle) * radius).toInt()
            val z = floor(player.z + sin(angle) * radius).toInt()
            val y = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z)
            val position = Vec3d(x + 0.5, y.toDouble(), z + 0.5)
            val eyePosition = Vec3d(
                player.x,
                player.y + player.getEyeHeight(player.pose),
                player.z
            )
            val targetPosition = Vec3d(position.x, position.y + 1.0, position.z)
            val hit = world.raycast(
                RaycastContext(
                    eyePosition,
                    targetPosition,
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,
                    player
                )
            )
            val isVisible = hit.type == HitResult.Type.MISS
            if (isVisible == shouldBeVisible) return position
        }
        return null
    }

    private fun spawnHerobrine(
        world: ServerWorld,
        position: Vec3d,
        playerToLookAt: ServerPlayerEntity
    ): HerobrineEntity? {
        val entity = HerobrineEntity.TYPE.create(world) ?: return null
        entity.refreshPositionAndAngles(position.x, position.y, position.z, world.random.nextFloat() * 360.0f, 0.0f)
        if (!world.isSpaceEmpty(entity)) return null

        entity.setLookTarget(playerToLookAt)
        entity.initialize(
            world,
            world.getLocalDifficulty(entity.blockPos),
            SpawnReason.EVENT,
            null,
            null
        )
        return if (world.spawnEntity(entity)) entity else null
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
    private fun handleHotOrColdItems(player: PlayerEntity) {
        val mainHandItem = player.mainHandStack.item
        val offHandItem = player.offHandStack.item
        
        val isHoldingHotItem = mainHandItem == Items.BLAZE_ROD ||
                mainHandItem == Items.BLAZE_POWDER ||
                mainHandItem == Items.MAGMA_BLOCK ||
                offHandItem == Items.BLAZE_ROD ||
                offHandItem == Items.BLAZE_POWDER ||
                offHandItem == Items.MAGMA_BLOCK
        val isHoldingColdItem = mainHandItem == Items.SNOWBALL ||
                mainHandItem == Items.SNOW_BLOCK ||
                mainHandItem == Items.ICE ||
                mainHandItem == Items.PACKED_ICE||
                mainHandItem == Items.BLUE_ICE||
                mainHandItem == Items.SNOW||
                offHandItem == Items.SNOWBALL ||
                offHandItem == Items.SNOW_BLOCK ||
                offHandItem == Items.ICE||
                offHandItem == Items.PACKED_ICE||
                offHandItem == Items.BLUE_ICE ||
                offHandItem == Items.SNOW
        if (isHoldingHotItem && player.age % 20 == 0) {
            player.setOnFireFor(2)
        }
        if (isHoldingColdItem) {
            // 当玩家不处于寒冷生物群系时，frozenTicks 会自然衰减。
            // 每游戏刻递增玩家自身的值，而不是用共享计数器覆盖，
            // 因为共享计数器可能会重置或影响其他玩家。
            player.frozenTicks = (player.frozenTicks + 3).coerceAtMost(300)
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