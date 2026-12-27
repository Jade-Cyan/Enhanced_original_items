package com.JadeCyan.Enhanced_original_items.entities

import com.JadeCyan.Enhanced_original_items.Enhanced_original_items
import net.minecraft.entity.EntityType
import net.minecraft.entity.EntityData
import net.minecraft.entity.SpawnReason
import net.minecraft.entity.attribute.DefaultAttributeContainer
import net.minecraft.entity.attribute.EntityAttributes
import net.minecraft.entity.damage.DamageSource
import net.minecraft.entity.effect.StatusEffectInstance
import net.minecraft.entity.effect.StatusEffects
import net.minecraft.entity.mob.MobEntity
import net.minecraft.entity.mob.PathAwareEntity
import net.minecraft.block.Blocks
import net.minecraft.block.entity.SignBlockEntity
import net.minecraft.nbt.NbtCompound
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.text.Text
import net.minecraft.util.math.MathHelper
import net.minecraft.world.LocalDifficulty
import net.minecraft.world.ServerWorldAccess
import net.minecraft.world.World
import java.util.UUID

class HerobrineEntity(type: EntityType<HerobrineEntity>, world: World) : PathAwareEntity(type, world) {
    private val lifetimeTicks = 200 + random.nextInt(201)
    private var livedTicks = 0
    private var nearbyPlayerTicks = 0
    private var vanished = false
    private var encounterPlayerUuid: UUID? = null
    private var appliedBlindness = false
    private var appliedSlowness = false
    private var lookTargetUuid: UUID? = null

    companion object {
        lateinit var TYPE: EntityType<HerobrineEntity>

        @JvmStatic
        fun createAttributes(): DefaultAttributeContainer.Builder =
            MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
        
    }

    override fun initialize(
        world: ServerWorldAccess,
        difficulty: LocalDifficulty,
        spawnReason: SpawnReason,
        entityData: EntityData?,
        entityNbt: NbtCompound?
    ): EntityData? {
        val data = super.initialize(world, difficulty, spawnReason, entityData, entityNbt)
        Enhanced_original_items.LOGGER.info("Herobrine joined the game.")
        return data
    }

    fun applyEncounterEffects(player: PlayerEntity) {
        encounterPlayerUuid = player.uuid
        if (!player.hasStatusEffect(StatusEffects.BLINDNESS)) {
            player.addStatusEffect(StatusEffectInstance(StatusEffects.BLINDNESS, lifetimeTicks + 20, 0, false, false))
            appliedBlindness = true
        }
        if (!player.hasStatusEffect(StatusEffects.SLOWNESS)) {
            player.addStatusEffect(StatusEffectInstance(StatusEffects.SLOWNESS, lifetimeTicks + 20, 3, false, false))
            appliedSlowness = true
        }
    }

    fun setLookTarget(player: PlayerEntity) {
        lookTargetUuid = player.uuid
    }

    override fun tick() {
        super.tick()
        if (world.isClient || vanished) return

        livedTicks++

        val player = lookTargetUuid?.let { targetUuid ->
            world.players.firstOrNull { it.uuid == targetUuid }
        } ?: world.getClosestPlayer(this, Double.MAX_VALUE)
        if (player != null) {
            lookControl.lookAt(player, 30.0f, 30.0f)
            val dx = player.x - x
            val dz = player.z - z
            val targetYaw = MathHelper.wrapDegrees(
                (MathHelper.atan2(dz, dx) * 180.0 / Math.PI - 90.0).toFloat()
            )
            yaw = targetYaw
            bodyYaw = targetYaw
            headYaw = targetYaw
            if (player.squaredDistanceTo(this) <= 100.0) {
                nearbyPlayerTicks++
            } else {
                nearbyPlayerTicks = 0
            }
        } else {
            nearbyPlayerTicks = 0
        }

        if (nearbyPlayerTicks >= 20 || livedTicks >= lifetimeTicks) disappear()
    }

    override fun hasNoGravity(): Boolean = true

    private fun disappear() {
        if (vanished) return
        vanished = true

        val affectedPlayer = encounterPlayerUuid?.let { uuid ->
            world.players.firstOrNull { it.uuid == uuid }
        }
        if (affectedPlayer != null) {
            if (appliedBlindness) affectedPlayer.removeStatusEffect(StatusEffects.BLINDNESS)
            if (appliedSlowness) affectedPlayer.removeStatusEffect(StatusEffects.SLOWNESS)
        }

        Enhanced_original_items.LOGGER.info("Herobrine left the game.")

        val pos = blockPos
        val outcome = random.nextFloat()
        if (outcome < 0.5f) {
            world.setBlockState(pos, Blocks.REDSTONE_TORCH.defaultState)
        } else if (outcome < 0.8f) {
            world.setBlockState(pos, Blocks.OAK_SIGN.defaultState)
            val sign = world.getBlockEntity(pos) as? SignBlockEntity
            sign?.let {
                val message = Text.literal(if (random.nextBoolean()) "I found you" else "I am looking at you")
                it.changeText({ text -> text.withMessage(0, message) }, true)
                it.markDirty()
            }
        }
        discard()
    }

    override fun isInvulnerableTo(source: DamageSource): Boolean = true

    override fun damage(source: DamageSource, amount: Float): Boolean = false

}