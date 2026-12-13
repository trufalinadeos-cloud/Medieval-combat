package com.medievalcombat.combat;

import com.medievalcombat.MedievalCombat;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.TamableAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * First differentiated reaction layer for vanilla creatures:
 * hostile humanoid monsters retaliate, while passive animals try to escape.
 */
@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID)
public final class CombatAIEvents {
    private CombatAIEvents() {}

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living
                ? living : null;
        if (attacker == null || attacker == event.getEntity()
                || event.getEntity().level().isClientSide) return;

        LivingEntity victim = event.getEntity();
        if (victim instanceof Monster monster) {
            // Hostile humanoid AI immediately remembers the attacker as its target.
            monster.setTarget(attacker);
            return;
        }

        if (victim instanceof Animal animal) {
            if (animal instanceof TamableAnimal tame && tame.isTame()
                    && tame.getOwner() == attacker) return;

            // Passive animals prioritize survival instead of trading melee hits.
            Vec3 away = animal.position().subtract(attacker.position());
            if (away.lengthSqr() < 0.001D) away = new Vec3(1.0D, 0.0D, 0.0D);
            Vec3 destination = animal.position().add(away.normalize().scale(8.0D));
            animal.getNavigation().moveTo(destination.x, destination.y, destination.z, 1.35D);
            animal.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,
                    60, 1, false, false, true));
        }
    }
}
