/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.entity.player;

import net.minecraft.nbt.NbtCompound;

public class PlayerAbilities {
    private static final boolean DEFAULT_INVULNERABLE = false;
    private static final boolean DEFAULT_FLYING = false;
    private static final boolean DEFAULT_ALLOW_FLYING = false;
    private static final boolean DEFAULT_CREATIVE_MODE = false;
    private static final boolean DEFAULT_ALLOW_MODIFY_WORLD = true;
    private static final float DEFAULT_FLY_SPEED = 0.05f;
    private static final float DEFAULT_WALK_SPEED = 0.1f;
    public boolean invulnerable;
    public boolean flying;
    public boolean allowFlying;
    public boolean creativeMode;
    public boolean allowModifyWorld = true;
    private float flySpeed = 0.05f;
    private float walkSpeed = 0.1f;

    public void writeNbt(NbtCompound nbt) {
        NbtCompound lv = new NbtCompound();
        lv.putBoolean("invulnerable", this.invulnerable);
        lv.putBoolean("flying", this.flying);
        lv.putBoolean("mayfly", this.allowFlying);
        lv.putBoolean("instabuild", this.creativeMode);
        lv.putBoolean("mayBuild", this.allowModifyWorld);
        lv.putFloat("flySpeed", this.flySpeed);
        lv.putFloat("walkSpeed", this.walkSpeed);
        nbt.put("abilities", lv);
    }

    public void readNbt(NbtCompound nbt) {
        NbtCompound lv = nbt.getCompoundOrEmpty("abilities");
        this.invulnerable = lv.getBoolean("invulnerable", false);
        this.flying = lv.getBoolean("flying", false);
        this.allowFlying = lv.getBoolean("mayfly", false);
        this.creativeMode = lv.getBoolean("instabuild", false);
        this.flySpeed = lv.getFloat("flySpeed", 0.05f);
        this.walkSpeed = lv.getFloat("walkSpeed", 0.1f);
        this.allowModifyWorld = lv.getBoolean("mayBuild", true);
    }

    public float getFlySpeed() {
        return this.flySpeed;
    }

    public void setFlySpeed(float flySpeed) {
        this.flySpeed = flySpeed;
    }

    public float getWalkSpeed() {
        return this.walkSpeed;
    }

    public void setWalkSpeed(float walkSpeed) {
        this.walkSpeed = walkSpeed;
    }
}

