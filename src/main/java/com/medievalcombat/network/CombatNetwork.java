package com.medievalcombat.network;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.combat.AttackDirection;
import com.medievalcombat.combat.ArmorProfile;
import com.medievalcombat.combat.CombatResolver;
import com.medievalcombat.combat.DamageResult;
import com.medievalcombat.combat.DamageType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID)
public final class CombatNetwork {
    private static final String PROTOCOL = "1";
    private static final int UNCHANGED = -2;
    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(MedievalCombat.MOD_ID, "combat"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();
    private static final Map<UUID, AttackDirection> GUARDS = new ConcurrentHashMap<>();
    private static boolean registered;

    private CombatNetwork() {
    }

    public static void register() {
        if (registered) return;
        CHANNEL.registerMessage(0, CombatInputPacket.class,
                CombatInputPacket::encode, CombatInputPacket::decode, CombatInputPacket::handle);
        registered = true;
    }

    /**
     * A null guard paired with an attack means "leave the current guard unchanged".
     * A packet with both fields null explicitly clears the guard.
     */
    public static void sendInput(AttackDirection attack, AttackDirection guard) {
        int attackId = attack == null ? -1 : attack.ordinal();
        int guardId = attack != null && guard == null
                ? UNCHANGED
                : guard == null ? -1 : guard.ordinal();
        CHANNEL.sendToServer(new CombatInputPacket(attackId, guardId));
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        GUARDS.remove(event.getEntity().getUUID());
    }

    private record CombatInputPacket(int attackDirection, int guardDirection) {
        private static void encode(CombatInputPacket packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.attackDirection);
            buffer.writeVarInt(packet.guardDirection);
        }

        private static CombatInputPacket decode(FriendlyByteBuf buffer) {
            return new CombatInputPacket(buffer.readVarInt(), buffer.readVarInt());
        }

        private static void handle(CombatInputPacket packet,
                                   Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) return;

                if (packet.guardDirection != UNCHANGED) {
                    AttackDirection guard = directionFromId(packet.guardDirection);
                    if (guard == null) GUARDS.remove(player.getUUID());
                    else GUARDS.put(player.getUUID(), guard);
                }

                AttackDirection attack = directionFromId(packet.attackDirection);
                if (attack == null || !player.getMainHandItem().is(com.medievalcombat.registry.ModItems.LONGSWORD.get())) {
                    return;
                }

                HitResult hit = player.pick(3.75D, 0.0F, false);
                if (!(hit instanceof EntityHitResult entityHit)) return;
                Entity target = entityHit.getEntity();
                if (!(target instanceof LivingEntity livingTarget) || target == player || !target.isAlive()) return;

                AttackDirection targetGuard = target instanceof Player targetPlayer
                        ? GUARDS.get(targetPlayer.getUUID()) : null;
                DamageResult result = CombatResolver.resolve(
                        6.0D, DamageType.CUTTING, attack, targetGuard, ArmorProfile.NONE
                );
                if (result.finalDamage() > 0.0D) {
                    livingTarget.hurt(player.damageSources().playerAttack(player), (float) result.finalDamage());
                }
            });
            context.setPacketHandled(true);
        }

        private static AttackDirection directionFromId(int id) {
            AttackDirection[] values = AttackDirection.values();
            return id >= 0 && id < values.length ? values[id] : null;
        }
    }
}
