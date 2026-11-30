package com.hp.stalwartdungeonsbugfix.core;

import net.minecraft.world.entity.Entity;

/**
 * 孢子效果自然到期标记。
 * Forge 在 LivingEntity.tickEffects 中先发布 MobEffectEvent.Expired，紧接着同步调用 onEffectRemoved，
 * 进而触发 SporeMobEffect.removeAttributeModifiers。只有带此标记的调用才是自然到期；
 * 续期（onEffectUpdated）与牛奶/图腾/指令提前清除都不会经过 Expired 事件，因此不会生成下界疣茧。
 * 不再 Mixin LivingEntity，避免与其他改动 LivingEntity 的模组或混合服务端冲突。
 */
public final class SdEffectRenewalGuard {
    private static final ThreadLocal<Entity> EXPIRING = new ThreadLocal<>();

    private SdEffectRenewalGuard() {
    }

    public static void markNaturalExpiry(Entity entity) {
        EXPIRING.set(entity);
    }

    /** 若该实体刚刚自然到期则返回 true 并消耗标记。 */
    public static boolean consumeNaturalExpiry(Entity entity) {
        if (entity != null && EXPIRING.get() == entity) {
            EXPIRING.remove();
            return true;
        }
        return false;
    }

    public static void clear() {
        EXPIRING.remove();
    }
}
