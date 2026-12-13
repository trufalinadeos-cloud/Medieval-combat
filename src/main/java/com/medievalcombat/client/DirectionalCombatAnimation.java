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
 * First custom directional animation pass. It layers a short windup, strike
 * and recovery motion over vanilla rendering without replacing player models.
 */
@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class DirectionalCombatAnimation {
    private static final int DURATION_TICKS = 12;
    private static int age = -1;
    private static AttackDirection direction = AttackDirection.FRONT;

    private DirectionalCombatAnimation() {}

    public static void start(AttackDirection attackDirection) {
        direction = attackDirection == null ? AttackDirection.FRONT : attackDirection;
        age = 0;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || age < 0) return;
        age++;
        if (age >= DURATION_TICKS) age = -1;
    }

    @SubscribeEvent
    public static void onRenderFirstPersonHand(RenderHandEvent event) {
        if (age < 0 || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND
                || !event.getItemStack().is(ModItems.LONGSWORD.get())) return;

        float swing = swingCurve(age + event.getPartialTick());
        float side = direction == AttackDirection.LEFT ? -1.0F
                : direction == AttackDirection.RIGHT ? 1.0F : 0.0F;
        float x = direction == AttackDirection.OVERHEAD ? -0.78F * swing
                : direction == AttackDirection.THRUST ? -0.18F * swing : 0.0F;
        float z = side * 0.82F * swing;
        float y = side * 0.24F * swing;

        var pose = event.getPoseStack();
        pose.translate(0.0D, -0.035D * Math.abs(swing), 0.025D * Math.abs(swing));
        pose.mulPose(Axis.ZP.rotation(z));
        pose.mulPose(Axis.XP.rotation(x));
        pose.mulPose(Axis.YP.rotation(y));
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (age < 0 || event.getEntity() != minecraft.player
                || !event.getEntity().getMainHandItem().is(ModItems.LONGSWORD.get())) return;

        float swing = swingCurve(age + event.getPartialTick());
        float side = direction == AttackDirection.LEFT ? -1.0F
                : direction == AttackDirection.RIGHT ? 1.0F : 0.0F;
        PlayerModel<?> model = event.getRenderer().getModel();
        model.rightArm.xRot += direction == AttackDirection.OVERHEAD ? -1.05F * swing
                : direction == AttackDirection.THRUST ? -0.32F * swing : -0.18F * swing;
        model.rightArm.yRot += side * 0.28F * swing;
        model.rightArm.zRot += side * 0.78F * swing;
        model.leftArm.xRot -= 0.16F * swing;
        model.leftArm.zRot -= side * 0.18F * swing;
    }

    private static float swingCurve(float tick) {
        if (tick < 4.0F) return -tick / 4.0F;
        if (tick < 7.0F) return -1.0F + ((tick - 4.0F) / 3.0F) * 2.0F;
        return Math.max(0.0F, 1.0F - (tick - 7.0F) / 5.0F);
    }
}
