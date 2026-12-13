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
        var player = event.getEntity();
        if (applyRangedThirdPersonPose(event.getRenderer().getModel(), player)) return;

        AnimationState remoteState = REMOTE.get(player.getUUID());
        boolean localEntity = player == minecraft.player;
        if (!localEntity && remoteState == null) return;

        int savedAge = age;
        AttackDirection savedDirection = direction;
        try {
            if (!localEntity) {
                age = remoteState.age();
                direction = remoteState.direction();
            }
            var weapon = com.medievalcombat.combat.WeaponProfile.resolve(player.getMainHandItem());
            if (weapon == null) return;
            PlayerModel<?> model = event.getRenderer().getModel();
            if (age < 0) {
                if (localEntity) {
                    AttackDirection guard = ClientCombatControls.getSelectedGuard();
                    if (guard != null) applyThirdPersonGuardPose(model, guard);
                }
                return;
            }

            // Authored attack timeline: load -> acceleration -> contact -> recovery.
            // Curves are evaluated independently so the motion does not snap between phases.
            float t = age + event.getPartialTick();
            float load = inverseSmooth(t, 0.0F, 4.5F);
            float drive = smooth(t, 3.0F, 8.0F);
            float release = smooth(t, 7.0F, 10.0F) * inverseSmooth(t, 10.0F, 13.5F);
            float recover = smooth(t, 9.0F, 16.0F);
            float recoil = (float) Math.sin(Math.PI * clamp((t - 7.5F) / 3.0F));
            float side = sideSign();
            float mass = clamp((float) (weapon.massKg() / 1.65D), 0.38F, 1.55F);
            float speed = clamp((float) (5.5D / weapon.swingSpeed()), 0.68F, 1.35F);
            float inertia = mass * speed;
            boolean polearm = player.getMainHandItem().is(com.medievalcombat.registry.ModItems.SPEAR.get());
            boolean blunt = player.getMainHandItem().is(com.medievalcombat.registry.ModItems.MACE.get())
                    || player.getMainHandItem().is(com.medievalcombat.registry.ModItems.WARHAMMER.get());
            boolean axe = player.getMainHandItem().is(com.medievalcombat.registry.ModItems.BATTLEAXE.get());
            float style = polearm ? 0.72F : blunt ? 1.22F : axe ? 1.12F : 1.0F;
            float lateral = direction == AttackDirection.THRUST ? 0.0F : side;
            float overhead = direction == AttackDirection.OVERHEAD ? 1.0F : 0.0F;
            float thrust = direction == AttackDirection.THRUST ? 1.0F : 0.0F;

            // Torso rotation leads the weapon; the head counter-rotates to keep the
            // fighter visually focused on the opponent.
            float torsoTurn = lateral * (0.30F * load - 0.18F * drive + 0.08F * release);
            float torsoPitch = -0.10F * load + (0.13F + 0.08F * overhead) * drive
                    - 0.05F * recover;
            model.body.yRot += torsoTurn * style;
            model.body.xRot += torsoPitch * (0.75F + inertia * 0.25F);
            model.head.yRot -= torsoTurn * 0.48F;
            model.head.xRot -= torsoPitch * 0.30F;

            // Distinct attack paths: horizontal cuts, overhead chops and linear thrusts.
            float armLoad = overhead * -0.95F + (1.0F - overhead) * -0.58F - thrust * 0.22F;
            float armDrive = overhead * 1.42F + (1.0F - overhead) * 0.88F + thrust * -0.30F;
            float armRecovery = overhead * 0.22F + (1.0F - overhead) * 0.12F;
            model.rightArm.xRot += (armLoad * load + armDrive * drive
                    + armRecovery * release - 0.18F * recoil) * inertia;
            model.rightArm.yRot += thrust > 0.5F
                    ? -0.16F * load + 0.05F * drive
                    : lateral * (0.50F * load - 0.34F * drive + 0.12F * release) * style;
            model.rightArm.zRot += lateral * (0.92F * load - 0.72F * drive
                    + 0.20F * release) * style;

            // Off-hand counterbalance changes with weapon length and mass.
            float brace = polearm ? 1.25F : 1.0F;
            model.leftArm.xRot += brace * (0.34F * load - 0.24F * drive + 0.10F * recover);
            model.leftArm.yRot -= lateral * (0.18F * drive + 0.08F * release);
            model.leftArm.zRot -= lateral * (0.28F * load - 0.14F * release);

            // A readable step/weight transfer follows the swing direction.
            float shift = (0.12F * load - 0.09F * drive + 0.025F * recover) * inertia;
            model.rightLeg.xRot += shift;
            model.leftLeg.xRot -= shift * 0.72F;
            model.rightLeg.yRot += lateral * 0.045F * drive;
            model.leftLeg.yRot -= lateral * 0.035F * drive;
            model.rightLeg.zRot += lateral * 0.035F * drive;
            model.leftLeg.zRot -= lateral * 0.025F * drive;
        } finally {
            age = savedAge;
            direction = savedDirection;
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
