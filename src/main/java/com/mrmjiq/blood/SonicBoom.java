package com.mrmjiq.blood;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** A Warden-style Sonic Boom fired along the player's line of sight. */
public final class SonicBoom {

    public static final double RANGE = 20.0;
    public static final float DAMAGE = 10.0F;
    public static final int COOLDOWN_TICKS = 60; // 3 seconds

    public static void fire(ServerPlayer player, ItemStack blade) {
        ServerLevel level = player.level();

        Vec3 from = player.getEyePosition();
        Vec3 dir = player.getLookAngle().normalize();
        Vec3 maxEnd = from.add(dir.scale(RANGE));

        // The beam stops at solid blocks.
        HitResult blockHit = level.clip(new ClipContext(
                from, maxEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? maxEnd : blockHit.getLocation();
        double length = from.distanceTo(end);

        // Sound, same one the Warden uses.
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 3.0F, 1.0F);

        // Visible beam, same particle the Warden uses.
        for (int i = 1; i < Mth.floor(length) + 2; i++) {
            Vec3 p = from.add(dir.scale(i)).add(0.0, -0.3, 0.0);
            level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0.0, 0.0, 0.0, 0.0);
        }

        // Hit every living thing the beam passes through.
        AABB search = new AABB(from, end).inflate(1.5);
        List<LivingEntity> targets = level.getEntitiesOfClass(
                LivingEntity.class, search, e -> e != player && e.isAlive());

        for (LivingEntity target : targets) {
            AABB box = target.getBoundingBox().inflate(0.6);
            if (box.clip(from, end).isEmpty() && !box.contains(from)) {
                continue;
            }
            target.hurtServer(level, level.damageSources().sonicBoom(player), DAMAGE);

            double resist = 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            double vertical = 0.5 * resist;
            double horizontal = 2.5 * resist;
            target.push(dir.x * horizontal, dir.y * vertical, dir.z * horizontal);
            target.hurtMarked = true;
        }

        blade.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    private SonicBoom() {}
}
