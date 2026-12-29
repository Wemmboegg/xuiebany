package ru.wizorigins;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WizOrigins implements ModInitializer {
    public static final AttachmentType<String> CLASS = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("wizorigins", "class"),
            b -> b.persistent(Codec.STRING).copyOnDeath());
    private static final Map<UUID, Long> READY = new HashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(Payloads.OpenMenu.TYPE, Payloads.OpenMenu.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Payloads.Choose.TYPE, Payloads.Choose.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Payloads.Cast.TYPE, Payloads.Cast.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (handler.getPlayer().getAttached(CLASS) == null) sender.sendPacket(new Payloads.OpenMenu());
        });

        ServerPlayNetworking.registerGlobalReceiver(Payloads.Choose.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MageClass chosen = MageClass.byName(payload.name());
            if (chosen == null) return;
            if (player.getAttached(CLASS) != null) {
                if (!player.isCreative()) {
                    player.sendSystemMessage(Component.literal("Класс уже выбран. Сменить можно только в креативе."));
                    return;
                }
                player.removeAllEffects();
            }
            player.setAttached(CLASS, chosen.name());
            player.sendSystemMessage(Component.literal("Твой класс: " + chosen.title));
        });

        ServerPlayNetworking.registerGlobalReceiver(Payloads.Cast.TYPE, (payload, context) -> cast(context.player()));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 40 != 0) return;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                MageClass c = MageClass.byName(p.getAttached(CLASS));
                if (c == null) continue;
                switch (c) {
                    case ARCANE -> { give(p, MobEffects.SPEED); give(p, MobEffects.NIGHT_VISION); }
                    case FIRE -> { give(p, MobEffects.FIRE_RESISTANCE); give(p, MobEffects.STRENGTH); }
                    case FROST -> give(p, MobEffects.RESISTANCE);
                    case NATURE -> { give(p, MobEffects.JUMP_BOOST); give(p, MobEffects.SLOW_FALLING); }
                }
            }
        });
    }

    private static void give(LivingEntity e, Holder<MobEffect> effect) {
        // 300 тиков, чтобы ночное зрение не мигало
        e.addEffect(new MobEffectInstance(effect, 300, 0, true, false, true));
    }

    private static void cast(ServerPlayer player) {
        MageClass c = MageClass.byName(player.getAttached(CLASS));
        if (c == null) return;
        ServerLevel level = (ServerLevel) player.level();
        long now = level.getServer().getTickCount();
        long ready = READY.getOrDefault(player.getUUID(), 0L);
        // ready далеко впереди = счётчик от прошлого мира
        if (now < ready && ready - now <= c.cooldown * 20L) {
            player.sendSystemMessage(Component.literal("Перезарядка: " + ((ready - now) / 20 + 1) + " с"));
            return;
        }
        READY.put(player.getUUID(), now + c.cooldown * 20L);

        switch (c) {
            case ARCANE -> {
                Vec3 look = player.getLookAngle();
                Vec3 best = Vec3.ZERO;
                for (int i = 1; i <= 8; i++) {
                    Vec3 step = look.scale(i);
                    if (!level.noCollision(player, player.getBoundingBox().move(step))) break;
                    best = step;
                }
                level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(), 40, 0.3, 0.6, 0.3, 0.1);
                player.teleportTo(player.getX() + best.x, player.getY() + best.y, player.getZ() + best.z);
                player.resetFallDistance();
            }
            case FIRE, FROST -> {
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(6), x -> x != player)) {
                    if (c == MageClass.FIRE) e.igniteForSeconds(5);
                    else e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 4));
                    level.sendParticles(c == MageClass.FIRE ? ParticleTypes.FLAME : ParticleTypes.SNOWFLAKE,
                            e.getX(), e.getY() + 1, e.getZ(), 25, 0.3, 0.5, 0.3, 0.02);
                }
            }
            case NATURE -> {
                player.heal(8);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1, player.getZ(), 30, 0.5, 0.8, 0.5, 0);
            }
        }
    }
}
