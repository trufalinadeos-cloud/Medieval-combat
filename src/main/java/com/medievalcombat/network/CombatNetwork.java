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
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = MedievalCombat.MOD_ID)
public final class CombatNetwork {
    private static final String PROTOCOL = "1";
    private static final int UNCHANGED = -2;
    private static final int WINDUP_TICKS = 4;
    private static final int RECOVERY_TICKS = 8;
    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(MedievalCombat.MOD_ID, "combat"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals).serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();
    private static final Map<UUID, AttackDirection> GUARDS = new ConcurrentHashMap<>();
    private static final Map<UUID, PendingAttack> ACTIVE_ATTACKS = new ConcurrentHashMap<>();
    private static boolean registered;

    private CombatNetwork() {}

    public static void register() {
        if (registered) return;
        CHANNEL.registerMessage(0, CombatInputPacket.class, CombatInputPacket::encode,
                CombatInputPacket::decode, CombatInputPacket::handle);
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
        if (event.phase != TickEvent.Phase.END || ACTIVE_ATTACKS.isEmpty()) return;
        MinecraftServer server = event.getServer();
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
                    attack.recoveryRemaining = RECOVERY_TICKS;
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

        // Entity.pick() only performs a block ray trace. Use a server-side entity
        // ray trace and stop it at the first solid block to find actual targets.
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 fullEnd = start.add(look.scale(weapon.reach()));
        HitResult blockHit = player.level().clip(new ClipContext(start, fullEnd,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? fullEnd : blockHit.getLocation();

        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(weapon.reach())).inflate(1.0D);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, start, end, searchBox,
                entity -> entity instanceof LivingEntity && entity.isAlive()
                        && entity.isPickable() && entity != player,
                weapon.reach() * weapon.reach());
        if (entityHit == null) return;

        Entity target = entityHit.getEntity();
        if (!(target instanceof LivingEntity livingTarget) || !target.isAlive()) return;

        BodyRegion region = AnatomyResolver.resolve(target, entityHit.getLocation());
        AttackDirection targetGuard = target instanceof Player targetPlayer
                ? GUARDS.get(targetPlayer.getUUID()) : null;
        ShieldProfile shield = target instanceof Player targetPlayer
                ? ShieldResolver.resolve(targetPlayer) : ShieldProfile.NONE;
        DamageType type = weapon.defaultDamageType() == DamageType.BLUNT
                ? DamageType.BLUNT
                : switch (attack) {
                    case THRUST -> DamageType.PIERCING;
                    case FRONT -> DamageType.BLUNT; // A short pommel/guard bash.
                    default -> DamageType.CUTTING;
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
            boolean applied = livingTarget.hurt(player.damageSources().playerAttack(player),
                    (float) finalDamage);
            if (applied) {
                Vec3 push = player.getLookAngle();
                livingTarget.knockback(Math.min(0.75D, impact.knockbackStrength() * weapon.knockbackScale()), -push.x, -push.z);
                if (livingTarget.isAlive()) {
                    FunctionalInjuryEffects.apply(livingTarget, region, finalDamage);
                }
            }
        }
    }

    private static final class PendingAttack {
        private final AttackDirection direction;
        private int windupRemaining = WINDUP_TICKS;
        private int recoveryRemaining;
        private boolean impactResolved;

        private PendingAttack(AttackDirection direction) {
            this.direction = direction;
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
                if (attack == null || WeaponProfile.resolve(player.getMainHandItem()) == null) return;
                ACTIVE_ATTACKS.putIfAbsent(player.getUUID(), new PendingAttack(attack));
            });
            context.setPacketHandled(true);
        }
        private static AttackDirection directionFromId(int id) {
            AttackDirection[] values = AttackDirection.values();
            return id >= 0 && id < values.length ? values[id] : null;
        }
    }
}
