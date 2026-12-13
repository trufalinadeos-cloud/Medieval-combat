package com.medievalcombat.network;

import com.medievalcombat.combat.DamageType;
import com.medievalcombat.combat.BodyRegion;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * Server-authoritative combat feedback. Effects are emitted at the actual
 * resolved contact point so nearby players receive consistent feedback.
 */
public final class CombatFeedback {
    private CombatFeedback() {}

    public static void impact(ServerLevel level, Vec3 position, DamageType type,
            BodyRegion region, double damage, boolean shielded) {
        if (shielded) {
            level.sendParticles(ParticleTypes.CRIT, position.x, position.y, position.z,
                    5, 0.18D, 0.18D, 0.18D, 0.08D);
            level.playSound(null, position.x, position.y, position.z,
                    SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.85F, 0.92F);
            return;
        }

        int count = Math.max(3, Math.min(12, (int) Math.ceil(damage * 1.4D)));
        switch (type) {
            case CUTTING -> {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, position.x, position.y,
                        position.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
                level.sendParticles(ParticleTypes.CRIT, position.x, position.y, position.z,
                        count, 0.16D, 0.20D, 0.16D, 0.12D);
                level.playSound(null, position.x, position.y, position.z,
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.75F, 0.85F);
            }
            case PIERCING -> {
                level.sendParticles(ParticleTypes.CRIT, position.x, position.y, position.z,
                        count + 2, 0.08D, 0.10D, 0.08D, 0.16D);
                level.playSound(null, position.x, position.y, position.z,
                        SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.9F, 1.18F);
            }
            case BLUNT -> {
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, position.x, position.y,
                        position.z, count, 0.18D, 0.22D, 0.18D, 0.08D);
                level.playSound(null, position.x, position.y, position.z,
                        SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.95F, 0.72F);
            }
        }

        if (region == BodyRegion.HEAD || region == BodyRegion.NECK) {
            level.sendParticles(ParticleTypes.CRIT, position.x, position.y, position.z,
                    4, 0.12D, 0.12D, 0.12D, 0.18D);
        }
    }
}
