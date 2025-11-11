/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.gl;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.util.TextureAllocationException;
import org.jetbrains.annotations.Nullable;

@Environment(value=EnvType.CLIENT)
public class WindowFramebuffer
extends Framebuffer {
    public static final int DEFAULT_WIDTH = 854;
    public static final int DEFAULT_HEIGHT = 480;
    static final Size DEFAULT = new Size(854, 480);

    public WindowFramebuffer(int width, int height) {
        super("Main", true);
        this.init(width, height);
    }

    private void init(int width, int height) {
        Size lv = this.findSuitableSize(width, height);
        if (this.colorAttachment == null || this.depthAttachment == null) {
            throw new IllegalStateException("Missing color and/or depth textures");
        }
        this.colorAttachment.setTextureFilter(FilterMode.NEAREST, false);
        this.colorAttachment.setAddressMode(AddressMode.CLAMP_TO_EDGE);
        this.colorAttachment.setTextureFilter(FilterMode.NEAREST, false);
        this.colorAttachment.setAddressMode(AddressMode.CLAMP_TO_EDGE);
        this.viewportWidth = lv.width;
        this.viewportHeight = lv.height;
        this.textureWidth = lv.width;
        this.textureHeight = lv.height;
    }

    private Size findSuitableSize(int width, int height) {
        RenderSystem.assertOnRenderThread();
        for (Size lv : Size.findCompatible(width, height)) {
            if (this.colorAttachment != null) {
                this.colorAttachment.close();
                this.colorAttachment = null;
            }
            if (this.depthAttachment != null) {
                this.depthAttachment.close();
                this.depthAttachment = null;
            }
            this.colorAttachment = this.createColorAttachment(lv);
            this.depthAttachment = this.createDepthAttachment(lv);
            if (this.colorAttachment == null || this.depthAttachment == null) continue;
            return lv;
        }
        throw new RuntimeException("Unrecoverable GL_OUT_OF_MEMORY (" + (this.colorAttachment == null ? "missing color" : "have color") + ", " + (this.depthAttachment == null ? "missing depth" : "have depth") + ")");
    }

    @Nullable
    private GpuTexture createColorAttachment(Size size) {
        try {
            return RenderSystem.getDevice().createTexture(() -> this.name + " / Color", TextureFormat.RGBA8, size.width, size.height, 1);
        } catch (TextureAllocationException lv) {
            return null;
        }
    }

    @Nullable
    private GpuTexture createDepthAttachment(Size size) {
        try {
            return RenderSystem.getDevice().createTexture(() -> this.name + " / Depth", TextureFormat.DEPTH32, size.width, size.height, 1);
        } catch (TextureAllocationException lv) {
            return null;
        }
    }

    @Environment(value=EnvType.CLIENT)
    static class Size {
        public final int width;
        public final int height;

        Size(int width, int height) {
            this.width = width;
            this.height = height;
        }

        static List<Size> findCompatible(int width, int height) {
            RenderSystem.assertOnRenderThread();
            int k = RenderSystem.getDevice().getMaxTextureSize();
            if (width <= 0 || width > k || height <= 0 || height > k) {
                return ImmutableList.of(DEFAULT);
            }
            return ImmutableList.of(new Size(width, height), DEFAULT);
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            Size lv = (Size)o;
            return this.width == lv.width && this.height == lv.height;
        }

        public int hashCode() {
            return Objects.hash(this.width, this.height);
        }

        public String toString() {
            return this.width + "x" + this.height;
        }
    }
}

