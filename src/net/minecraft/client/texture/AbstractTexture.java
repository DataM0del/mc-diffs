/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.texture;

import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.TriState;
import org.jetbrains.annotations.Nullable;

@Environment(value=EnvType.CLIENT)
public abstract class AbstractTexture
implements AutoCloseable {
    @Nullable
    protected GpuTexture glTexture;
    protected boolean bilinear;

    public void setClamp(boolean clamp) {
        if (this.glTexture == null) {
            throw new IllegalStateException("Texture does not exist, can't change its clamp before something initializes it");
        }
        this.glTexture.setAddressMode(clamp ? AddressMode.CLAMP_TO_EDGE : AddressMode.REPEAT);
    }

    public void setFilter(TriState bilinear, boolean mipmap) {
        this.setFilter(bilinear.asBoolean(this.bilinear), mipmap);
    }

    public void setFilter(boolean bilinear, boolean mipmap) {
        if (this.glTexture == null) {
            throw new IllegalStateException("Texture does not exist, can't get change its filter before something initializes it");
        }
        this.glTexture.setTextureFilter(bilinear ? FilterMode.LINEAR : FilterMode.NEAREST, mipmap);
    }

    @Override
    public void close() {
        if (this.glTexture != null) {
            this.glTexture.close();
            this.glTexture = null;
        }
    }

    public GpuTexture getGlTexture() {
        if (this.glTexture == null) {
            throw new IllegalStateException("Texture does not exist, can't get it before something initializes it");
        }
        return this.glTexture;
    }
}

