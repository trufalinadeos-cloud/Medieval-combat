package com.medievalcombat.client;

import com.mojang.math.Axis;
import com.medievalcombat.MedievalCombat;
import com.medievalcombat.combat.AttackDirection;
import com.medievalcombat.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Directional longsword animation with distinct anticipation, impact and
 * follow-through phases. This is a procedural first-person/arm pose pass.
 */
@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class DirectionalCombatAnimation {
    private static final int DURATION_TICKS = 16;
    private static int age = -1;
    private static AttackDirection direction = AttackDirection.FRONT;
    private static final java.util.Map<java.util.UUID, AnimationState> REMOTE =
            new java.util.HashMap<>();
    private record AnimationState(AttackDirection direction, int age) {}
    private static java.util.UUID localPlayerId;

    private DirectionalCombatAnimation() {}

    public static void start(AttackDirection attackDirection) {
        var player = Minecraft.getInstance().player;
        if (player != null) start(player.getUUID(), attackDirection);
        else {
            direction = attackDirection == null ? AttackDirection.FRONT : attackDirection;
            age = 0;
        }
    }

    public static void start(java.util.UUID playerId, AttackDirection attackDirection) {
        AttackDirection safeDirection = attackDirection == null ? AttackDirection.FRONT : attackDirection;
        var local = Minecraft.getInstance().player;
        if (local != null && local.getUUID().equals(playerId)) {
            localPlayerId = playerId;
            direction = safeDirection;
            age = 0;
        } else {
            REMOTE.put(playerId, new AnimationState(safeDirection, 0));
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (age >= 0) {
            age++;
            if (age >= DURATION_TICKS) age = -1;
        }
        REMOTE.replaceAll((id, state) -> new AnimationState(state.direction(), state.age() + 1));
        REMOTE.entrySet().removeIf(entry -> entry.getValue().age() >= DURATION_TICKS);
    }

    @SubscribeEvent
    public static void onRenderFirstPersonHand(RenderHandEvent event) {
        if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        if (applyRangedFirstPersonPose(event)) return;
        var weaponProfile = com.medievalcombat.combat.WeaponProfile.resolve(event.getItemStack());
        if (weaponProfile == null) return;
        float weightScale = clamp((float) (weaponProfile.massKg() / 1.45D), 0.55F, 1.55F);
        if (age < 0) {
            AttackDirection guard = ClientCombatControls.getSelectedGuard();
            if (guard != null) applyFirstPersonGuardPose(event, guard);
            return;
        }

        float anticipation = inverseSmooth(age + event.getPartialTick(), 0.0F, 4.0F);
        float strike = smooth(age + event.getPartialTick(), 4.0F, 8.0F);
        float follow = inverseSmooth(age + event.getPartialTick(), 8.0F, 13.0F);
        float side = sideSign();

        float roll = side * (0.18F * anticipation - 0.95F * strike + 0.25F * follow) * weightScale;
        float pitch;
        if (direction == AttackDirection.OVERHEAD) {
            pitch = (-0.95F * anticipation + 1.15F * strike + 0.12F * follow) * weightScale;
        } else if (direction == AttackDirection.THRUST) {
            pitch = (-0.18F * anticipation + 0.35F * strike - 0.08F * follow) * weightScale;
        } else {
            pitch = (-0.35F * anticipation + 0.65F * strike + 0.10F * follow) * weightScale;
        }
        float yaw = direction == AttackDirection.THRUST
                ? 0.0F : side * (0.28F * anticipation - 0.22F * strike);

        var pose = event.getPoseStack();
        pose.translate(side * (-0.10D * anticipation + 0.07D * strike),
                -0.10D * anticipation + 0.045D * follow,
                0.12D * anticipation - 0.16D * strike + 0.04D * follow);
        pose.mulPose(Axis.YP.rotation(yaw));
        pose.mulPose(Axis.XP.rotation(pitch));
        pose.mulPose(Axis.ZP.rotation(roll));
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (applyRangedThirdPersonPose(event.getRenderer().getModel(), event.getEntity())) return;
        // Ranged use state is synchronized by Minecraft. Melee animation state
        // is received from the server for every tracking client.
        AnimationState remoteState = REMOTE.get(event.getEntity().getUUID());
        boolean localEntity = event.getEntity() == minecraft.player;
        if (!localEntity && remoteState == null) return;
        int previousAge = age;
        AttackDirection previousDirection = direction;
        if (!localEntity) {
            age = remoteState.age();
            direction = remoteState.direction();
        }
        var weaponProfile = com.medievalcombat.combat.WeaponProfile.resolve(event.getEntity().getMainHandItem());
        if (weaponProfile == null) return;
        float weightScale = clamp((float) (weaponProfile.massKg() / 1.45D), 0.55F, 1.55F);
        if (age < 0) {
            AttackDirection guard = ClientCombatControls.getSelectedGuard();
            if (guard != null) applyThirdPersonGuardPose(event.getRenderer().getModel(), guard);
            return;
        }

        float tick = age + event.getPartialTick();
        float anticipation = inverseSmooth(tick, 0.0F, 4.0F);
        float strike = smooth(tick, 4.0F, 8.0F);
        float follow = inverseSmooth(tick, 8.0F, 13.0F);
        float side = sideSign();

        PlayerModel<?> model = event.getRenderer().getModel();
        float basePitch = direction == AttackDirection.OVERHEAD ? -1.35F
                : direction == AttackDirection.THRUST ? -0.45F : -0.80F;
        float impactPitch = direction == AttackDirection.OVERHEAD ? 1.05F
                : direction == AttackDirection.THRUST ? 0.25F : 0.72F;

        float recoil = smooth(tick, 7.0F, 8.5F) * inverseSmooth(tick, 8.5F, 10.5F);
        float recovery = smooth(tick, 10.0F, 16.0F);
        float lateral = direction == AttackDirection.THRUST ? 0.0F : side;
        float torsoYaw = lateral * (0.20F * anticipation - 0.13F * strike + 0.05F * follow);
        float torsoLean = direction == AttackDirection.THRUST
                ? -0.12F * anticipation + 0.18F * strike
                : -0.08F * anticipation + 0.10F * strike;
        model.body.yRot += torsoYaw * weightScale;
        model.body.xRot += torsoLean * weightScale;
        model.head.yRot -= torsoYaw * 0.35F;
        model.head.xRot -= torsoLean * 0.25F;

        // Weapon arm: load, acceleration, contact recoil and controlled recovery.
        model.rightArm.xRot += (basePitch * anticipation + impactPitch * strike
                + 0.18F * follow - 0.20F * recoil) * weightScale;
        model.rightArm.yRot += direction == AttackDirection.THRUST
                ? -0.12F * anticipation - 0.08F * strike
                : lateral * (0.42F * anticipation - 0.24F * strike + 0.08F * follow);
        model.rightArm.zRot += lateral * (0.78F * anticipation - 0.58F * strike
                + 0.16F * follow) * weightScale;

        // Off-hand braces the torso and counterbalances weapon inertia.
        model.leftArm.xRot += 0.22F * anticipation - 0.12F * strike + 0.08F * recovery;
        model.leftArm.yRot -= lateral * (0.12F * strike + 0.06F * follow);
        model.leftArm.zRot -= lateral * (0.22F * anticipation - 0.10F * follow);

        // Subtle lower-body weight transfer makes heavy swings readable.
        float weightShift = (0.10F * anticipation - 0.07F * strike) * weightScale;
        model.rightLeg.xRot += weightShift;
        model.leftLeg.xRot -= weightShift * 0.65F;
        model.rightLeg.yRot += lateral * 0.035F * strike;
        model.leftLeg.yRot -= lateral * 0.025F * strike;
        if (!localEntity) {
            age = previousAge;
            direction = previousDirection;
        }
    }


    private static boolean applyRangedFirstPersonPose(RenderHandEvent event) {
        var player = Minecraft.getInstance().player;
        var stack = event.getItemStack();
        if (player == null || stack.isEmpty()) return false;
        boolean bow = stack.getItem() instanceof net.minecraft.world.item.BowItem;
        boolean crossbow = stack.getItem() instanceof net.minecraft.world.item.CrossbowItem;
        if (!bow && !crossbow) return false;
        float draw = player.isUsingItem() ? clamp(player.getTicksUsingItem() / (bow ? 20.0F : 25.0F)) : 0.0F;
        if (crossbow && net.minecraft.world.item.CrossbowItem.isCharged(stack)) draw = 1.0F;
        float eased = draw * draw * (3.0F - 2.0F * draw);
        var pose = event.getPoseStack();
        if (bow) {
            pose.translate(-0.06D * eased, -0.035D * eased, 0.10D * eased);
            pose.mulPose(Axis.XP.rotation(-0.16F * eased));
            pose.mulPose(Axis.ZP.rotation(-0.12F * eased));
        } else {
            pose.translate(-0.035D * eased, -0.025D * eased, 0.055D * eased);
            pose.mulPose(Axis.XP.rotation(-0.08F * eased));
        }
        return true;
    }

    private static boolean applyRangedThirdPersonPose(PlayerModel<?> model, net.minecraft.world.entity.player.Player player) {
        var stack = player.getMainHandItem();
        boolean bow = stack.getItem() instanceof net.minecraft.world.item.BowItem;
        boolean crossbow = stack.getItem() instanceof net.minecraft.world.item.CrossbowItem;
        if (!bow && !crossbow) return false;
        float draw = player.isUsingItem() ? clamp(player.getTicksUsingItem() / (bow ? 20.0F : 25.0F)) : 0.0F;
        if (crossbow && net.minecraft.world.item.CrossbowItem.isCharged(stack)) draw = 1.0F;
        float eased = draw * draw * (3.0F - 2.0F * draw);
        model.body.yRot += -0.08F * eased;
        model.body.xRot += 0.04F * eased;
        model.rightArm.xRot += -1.05F - 0.38F * eased;
        model.rightArm.yRot += -0.12F - 0.10F * eased;
        model.rightArm.zRot += -0.08F;
        model.leftArm.xRot += crossbow ? -1.05F - 0.25F * eased : -0.90F - 0.65F * eased;
        model.leftArm.yRot += crossbow ? 0.16F : 0.38F + 0.18F * eased;
        model.leftArm.zRot += 0.12F;
        return true;
    }

    private static void applyFirstPersonGuardPose(RenderHandEvent event, AttackDirection guard) {
        float yaw = switch (guard) {
            case LEFT -> -0.42F;
            case RIGHT -> 0.42F;
            default -> 0.0F;
        };
        float pitch = guard == AttackDirection.OVERHEAD ? -0.72F : -0.38F;
        var pose = event.getPoseStack();
        pose.translate(guard == AttackDirection.LEFT ? -0.10D
                        : guard == AttackDirection.RIGHT ? 0.10D : 0.0D,
                0.03D, -0.08D);
        pose.mulPose(Axis.YP.rotation(yaw));
        pose.mulPose(Axis.XP.rotation(pitch));
    }

    private static void applyThirdPersonGuardPose(PlayerModel<?> model, AttackDirection guard) {
        float yaw = switch (guard) {
            case LEFT -> -0.62F;
            case RIGHT -> 0.62F;
            default -> 0.0F;
        };
        model.rightArm.xRot += guard == AttackDirection.OVERHEAD ? -2.05F : -1.35F;
        model.rightArm.yRot += yaw;
        model.rightArm.zRot += guard == AttackDirection.LEFT ? -0.32F
                : guard == AttackDirection.RIGHT ? 0.32F : 0.08F;
        model.leftArm.xRot += -0.72F;
        model.leftArm.yRot -= yaw * 0.35F;
        model.leftArm.zRot -= 0.18F;
    }

    private static float sideSign() {
        return direction == AttackDirection.LEFT ? -1.0F
                : direction == AttackDirection.RIGHT ? 1.0F : 0.0F;
    }

    private static float smooth(float value, float start, float end) {
        float t = clamp((value - start) / (end - start));
        return t * t * (3.0F - 2.0F * t);
    }

    private static float inverseSmooth(float value, float start, float end) {
        return 1.0F - smooth(value, start, end);
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
