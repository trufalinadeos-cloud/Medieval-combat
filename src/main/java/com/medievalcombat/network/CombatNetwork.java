package com.medievalcombat.network;

import com.medievalcombat.MedievalCombat;
import com.medievalcombat.combat.*;
import com.medievalcombat.registry.ModItems;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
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
            .clientAcceptedVersions(PROTOCOL::equals).serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();
    private static final Map<UUID, AttackDirection> GUARDS = new ConcurrentHashMap<>();
    private static final Map<UUID, PendingAttack> ACTIVE_ATTACKS = new ConcurrentHashMap<>();
    private static boolean registered;
    private static int staminaSyncCounter;

    private CombatNetwork() {}

    public static void register() {
        if (registered) return;
        CHANNEL.registerMessage(0, CombatInputPacket.class, CombatInputPacket::encode,
                CombatInputPacket::decode, CombatInputPacket::handle);
        CHANNEL.registerMessage(1, StaminaSyncPacket.class, StaminaSyncPacket::encode,
                StaminaSyncPacket::decode, StaminaSyncPacket::handle);
        CHANNEL.registerMessage(2, MeleeAnimationPacket.class, MeleeAnimationPacket::encode,
                MeleeAnimationPacket::decode, MeleeAnimationPacket::handle);
        registered = true;
    }

    public static void sendInput(AttackDirection attack, AttackDirection guard) {
        int attackId = attack == null ? -1 : attack.ordinal();
        int guardId = attack != null && guard == null ? UNCHANGED : guard == null ? -1 : guard.ordinal();
        CHANNEL.sendToServer(new CombatInputPacket(attackId, guardId));
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        GUARDS.remove(event.getEntity().getUUID());
        ACTIVE_ATTACKS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        staminaSyncCounter++;
        for (ServerPlayer online : server.getPlayerList().getPlayers()) {
            CombatStaminaManager.regenerate(online, GUARDS.containsKey(online.getUUID()));
            if (staminaSyncCounter % 5 == 0) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> online),
                        new StaminaSyncPacket((float) CombatStaminaManager.get(online),
                                BleedingManager.severity(online),
                                PersistentInjuryManager.highestSeverity(online),
                                PersistentInjuryManager.injuryCount(online)));
            }
        }
        if (ACTIVE_ATTACKS.isEmpty()) return;
        ACTIVE_ATTACKS.forEach((playerId, attack) -> {
            ServerPlayer player = server.getPlayerList().getPlayer(playerId);
            if (player == null || !player.isAlive()) {
                ACTIVE_ATTACKS.remove(playerId);
                return;
            }
            if (!attack.impactResolved) {
                attack.windupRemaining--;
                if (attack.windupRemaining <= 0) {
                    resolveAttack(player, attack.direction);
                    attack.impactResolved = true;
                    attack.recoveryRemaining = attack.recoveryTicks;
                }
            } else {
                attack.recoveryRemaining--;
                if (attack.recoveryRemaining <= 0) ACTIVE_ATTACKS.remove(playerId);
            }
        });
    }

    private static void resolveAttack(ServerPlayer player, AttackDirection attack) {
        WeaponProfile weapon = WeaponProfile.resolve(player.getMainHandItem());
        if (weapon == null) return;

        // Sample a small directional blade arc instead of relying on one center ray.
        EntityHitResult entityHit = CombatHitDetector.findTarget(player, weapon, attack);
        if (entityHit == null) return;

        Entity target = entityHit.getEntity();
        if (!(target instanceof LivingEntity livingTarget) || !target.isAlive()) return;

        BodyRegion region = AnatomyResolver.resolve(target, entityHit.getLocation());
        AttackDirection targetGuard = target instanceof Player targetPlayer
                ? GUARDS.get(targetPlayer.getUUID()) : null;
        ShieldProfile shield = target instanceof Player targetPlayer
                ? ShieldResolver.resolve(targetPlayer) : ShieldProfile.NONE;
        if (shield.present() && targetGuard == null) targetGuard = AttackDirection.FRONT;
        DamageType type = weapon.defaultDamageType() == DamageType.BLUNT
                ? DamageType.BLUNT
                : switch (attack) {
                    case THRUST -> DamageType.PIERCING;
                    case FRONT -> DamageType.BLUNT; // A short pommel/guard bash.
                    default -> weapon.defaultDamageType();
                };
        // The first physics pass estimates effective mass, impact energy, impulse
        // and torque. Player movement contributes a small amount to swing speed.
        double movementSpeed = player.getDeltaMovement().horizontalDistance();
        double swingSpeed = weapon.swingSpeed() + Math.min(2.0D, movementSpeed * 2.0D);
        double targetMass = Math.max(35.0D,
                Math.min(180.0D, livingTarget.getBbWidth() * livingTarget.getBbHeight() * 55.0D));
        double regionalOffset = switch (region) {
            case LEFT_ARM, RIGHT_ARM, LEFT_HAND, RIGHT_HAND -> 0.28D;
            case HEAD, NECK -> 0.12D;
            case LEFT_LEG, RIGHT_LEG -> 0.22D;
            default -> 0.18D;
        };
        double contactOffset = weapon.balancePointMeters() + regionalOffset;
        CombatPhysics.Impact impact = CombatPhysics.calculate(weapon.massKg(), swingSpeed, targetMass, contactOffset);
        // A shield replaces the ordinary weapon guard calculation and adds
        // its own directional coverage and blunt-energy transmission.
        AttackDirection weaponGuard = shield.present() ? null : targetGuard;
        DamageResult result = CombatResolver.resolve(weapon.baseDamage() * impact.damageMultiplier(), type, attack, weaponGuard,
                ArmorResolver.resolve(livingTarget, region), region);
        double shieldMultiplier = shield.present()
                ? ShieldResolver.damageMultiplier(shield, attack, targetGuard, type) : 1.0D;
        double finalDamage = result.finalDamage() * shieldMultiplier;
        if (finalDamage > 0.0D) {
            // ArmorResolver already calculated the mod's regional/material result.
            // Compensate for vanilla's later armor pass so armor is not applied twice.
            float vanillaInput = compensateVanillaArmor(livingTarget, finalDamage);
            boolean applied = livingTarget.hurt(player.damageSources().playerAttack(player),
                    vanillaInput);
            if (applied) {
                if (livingTarget.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    CombatFeedback.impact(serverLevel, entityHit.getLocation(), type, region,
                            finalDamage, shield.present() && shieldMultiplier < 1.0D);
                }
                ArmorResolver.damageArmorForHit(livingTarget, region, type, finalDamage);
                if (shield.present() && livingTarget instanceof Player blockingPlayer) {
                    ShieldResolver.damageShield(blockingPlayer, finalDamage);
                }
                Vec3 push = player.getLookAngle();
                livingTarget.knockback(Math.min(0.75D, impact.knockbackStrength() * weapon.knockbackScale()), -push.x, -push.z);
                if (livingTarget.isAlive()) {
                    FunctionalInjuryEffects.apply(livingTarget, region, finalDamage);
                    BleedingManager.addBleeding(livingTarget, type, finalDamage);
                }
            }
        }
    }

    private static float compensateVanillaArmor(LivingEntity target, double desiredPostArmorDamage) {
        if (!Double.isFinite(desiredPostArmorDamage) || desiredPostArmorDamage <= 0.0D) return 0.0F;
        float armor = target.getArmorValue();
        float toughness = (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        double input = desiredPostArmorDamage;
        for (int i = 0; i < 8; i++) {
            float afterVanilla = CombatRules.getDamageAfterAbsorb((float) input, armor, toughness);
            if (afterVanilla <= 1.0E-5F) return (float) Math.min(1000.0D, input * 2.0D);
            double multiplier = afterVanilla / input;
            if (multiplier >= 0.99999D) break;
            input = desiredPostArmorDamage / multiplier;
            input = Math.min(1000.0D, input);
        }
        return (float) input;
    }

    private static final class PendingAttack {
        private final AttackDirection direction;
        private final int recoveryTicks;
        private int windupRemaining;
        private int recoveryRemaining;
        private boolean impactResolved;

        private PendingAttack(AttackDirection direction, WeaponProfile weapon) {
            this.direction = direction;
            this.windupRemaining = Math.max(2, Math.min(8,
                    (int) Math.round(2.0D + weapon.massKg() * 1.5D)));
            this.recoveryTicks = Math.max(5, Math.min(16,
                    (int) Math.round(4.0D + weapon.massKg() * 3.0D)));
        }
    }



    private record MeleeAnimationPacket(int entityId, int directionId) {
        private static void encode(MeleeAnimationPacket packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.entityId);
            buffer.writeVarInt(packet.directionId);
        }
        private static MeleeAnimationPacket decode(FriendlyByteBuf buffer) {
            return new MeleeAnimationPacket(buffer.readVarInt(), buffer.readVarInt());
        }
        private static void handle(MeleeAnimationPacket packet,
                Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            var context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                var level = net.minecraft.client.Minecraft.getInstance().level;
                if (level == null) return;
                Entity entity = level.getEntity(packet.entityId);
                AttackDirection[] directions = AttackDirection.values();
                if (entity instanceof Player player && packet.directionId >= 0
                        && packet.directionId < directions.length) {
                    com.medievalcombat.client.DirectionalCombatAnimation.start(player.getUUID(),
                            directions[packet.directionId]);
                }
            }));
            context.setPacketHandled(true);
        }
    }

    private record StaminaSyncPacket(float stamina, int bleedingSeverity,
            int highestInjurySeverity, int injuryCount) {
        private static void encode(StaminaSyncPacket packet, FriendlyByteBuf buffer) {
            buffer.writeFloat(packet.stamina);
            buffer.writeVarInt(packet.bleedingSeverity);
            buffer.writeVarInt(packet.highestInjurySeverity);
            buffer.writeVarInt(packet.injuryCount);
        }
        private static StaminaSyncPacket decode(FriendlyByteBuf buffer) {
            return new StaminaSyncPacket(buffer.readFloat(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt());
        }
        private static void handle(StaminaSyncPacket packet,
                Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
            var context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.medievalcombat.client.ClientStaminaState.set(packet.stamina, packet.bleedingSeverity,
                            packet.highestInjurySeverity, packet.injuryCount)));
            context.setPacketHandled(true);
        }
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
                WeaponProfile weapon = WeaponProfile.resolve(player.getMainHandItem());
                if (attack == null || weapon == null || ACTIVE_ATTACKS.containsKey(player.getUUID())) return;
                if (!CombatStaminaManager.tryConsume(player, weapon, attack)) return;
                ACTIVE_ATTACKS.put(player.getUUID(), new PendingAttack(attack, weapon));
                CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                        new MeleeAnimationPacket(player.getId(), attack.ordinal()));
            });
            context.setPacketHandled(true);
        }
        private static AttackDirection directionFromId(int id) {
            AttackDirection[] values = AttackDirection.values();
            return id >= 0 && id < values.length ? values[id] : null;
        }
    }
}
