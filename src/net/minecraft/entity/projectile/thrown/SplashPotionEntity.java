/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.entity.projectile.thrown;

import java.util.List;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class SplashPotionEntity
extends PotionEntity {
    public SplashPotionEntity(EntityType<? extends SplashPotionEntity> arg, World arg2) {
        super((EntityType<? extends PotionEntity>)arg, arg2);
    }

    public SplashPotionEntity(World world, LivingEntity owner, ItemStack stack) {
        super(EntityType.SPLASH_POTION, world, owner, stack);
    }

    public SplashPotionEntity(World world, double x, double y, double z, ItemStack stack) {
        super(EntityType.SPLASH_POTION, world, x, y, z, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SPLASH_POTION;
    }

    @Override
    public void spawnAreaEffectCloud(ServerWorld world, ItemStack stack, @Nullable Entity entityHit) {
        PotionContentsComponent lv = stack.getOrDefault(DataComponentTypes.POTION_CONTENTS, PotionContentsComponent.DEFAULT);
        float f = stack.getOrDefault(DataComponentTypes.POTION_DURATION_SCALE, Float.valueOf(1.0f)).floatValue();
        Iterable<StatusEffectInstance> iterable = lv.getEffects();
        Box lv2 = this.getBoundingBox().expand(4.0, 2.0, 4.0);
        List<LivingEntity> list = this.getWorld().getNonSpectatingEntities(LivingEntity.class, lv2);
        if (!list.isEmpty()) {
            Entity lv3 = this.getEffectCause();
            for (LivingEntity lv4 : list) {
                double d;
                if (!lv4.isAffectedBySplashPotions() || !((d = this.squaredDistanceTo(lv4)) < 16.0)) continue;
                double e = lv4 == entityHit ? 1.0 : 1.0 - Math.sqrt(d) / 4.0;
                for (StatusEffectInstance lv5 : iterable) {
                    RegistryEntry<StatusEffect> lv6 = lv5.getEffectType();
                    if (lv6.value().isInstant()) {
                        lv6.value().applyInstantEffect(world, this, this.getOwner(), lv4, lv5.getAmplifier(), e);
                        continue;
                    }
                    int i2 = lv5.mapDuration(i -> (int)(e * (double)i * (double)f + 0.5));
                    StatusEffectInstance lv7 = new StatusEffectInstance(lv6, i2, lv5.getAmplifier(), lv5.isAmbient(), lv5.shouldShowParticles());
                    if (lv7.isDurationBelow(20)) continue;
                    lv4.addStatusEffect(lv7, lv3);
                }
            }
        }
    }
}

