/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.font;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderLayerSet;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.text.Style;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

@Environment(value=EnvType.CLIENT)
public class BakedGlyph {
    public static final float Z_OFFSET = 0.001f;
    private final TextRenderLayerSet textRenderLayers;
    @Nullable
    private final GpuTextureView gpuTexture;
    private final float minU;
    private final float maxU;
    private final float minV;
    private final float maxV;
    private final float minX;
    private final float maxX;
    private final float minY;
    private final float maxY;

    public BakedGlyph(TextRenderLayerSet textRenderLayers, @Nullable GpuTextureView gpuTexture, float minU, float maxU, float minV, float maxV, float minX, float maxX, float minY, float maxY) {
        this.textRenderLayers = textRenderLayers;
        this.gpuTexture = gpuTexture;
        this.minU = minU;
        this.maxU = maxU;
        this.minV = minV;
        this.maxV = maxV;
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
    }

    public float getEffectiveMinX(DrawnGlyph glyph) {
        return glyph.x + this.minX + (glyph.style.isItalic() ? Math.min(this.getItalicOffsetAtMinY(), this.getItalicOffsetAtMaxY()) : 0.0f) - BakedGlyph.getXExpansion(glyph.style.isBold());
    }

    public float getEffectiveMinY(DrawnGlyph glyph) {
        return glyph.y + this.minY - BakedGlyph.getXExpansion(glyph.style.isBold());
    }

    public float getEffectiveMaxX(DrawnGlyph glyph) {
        return glyph.x + this.maxX + (glyph.hasShadow() ? glyph.shadowOffset : 0.0f) + (glyph.style.isItalic() ? Math.max(this.getItalicOffsetAtMinY(), this.getItalicOffsetAtMaxY()) : 0.0f) + BakedGlyph.getXExpansion(glyph.style.isBold());
    }

    public float getEffectiveMaxY(DrawnGlyph glyph) {
        return glyph.y + this.maxY + (glyph.hasShadow() ? glyph.shadowOffset : 0.0f) + BakedGlyph.getXExpansion(glyph.style.isBold());
    }

    public void draw(DrawnGlyph glyph, Matrix4f matrix, VertexConsumer vertexConsumer, int light, boolean fixedZ) {
        float l;
        float h;
        Style lv = glyph.style();
        boolean bl2 = lv.isItalic();
        float f = glyph.x();
        float g = glyph.y();
        int j = glyph.color();
        boolean bl3 = lv.isBold();
        float f2 = h = fixedZ ? 0.0f : 0.001f;
        if (glyph.hasShadow()) {
            int k = glyph.shadowColor();
            this.draw(bl2, f + glyph.shadowOffset(), g + glyph.shadowOffset(), 0.0f, matrix, vertexConsumer, k, bl3, light);
            if (bl3) {
                this.draw(bl2, f + glyph.boldOffset() + glyph.shadowOffset(), g + glyph.shadowOffset(), h, matrix, vertexConsumer, k, true, light);
            }
            l = fixedZ ? 0.0f : 0.003f;
        } else {
            l = 0.0f;
        }
        this.draw(bl2, f, g, l, matrix, vertexConsumer, j, bl3, light);
        if (bl3) {
            this.draw(bl2, f + glyph.boldOffset(), g, l + h, matrix, vertexConsumer, j, true, light);
        }
    }

    private void draw(boolean italic, float x, float y, float z, Matrix4f matrix, VertexConsumer vertexConsumer, int color, boolean bold, int light) {
        float k = x + this.minX;
        float l = x + this.maxX;
        float m = y + this.minY;
        float n = y + this.maxY;
        float o = italic ? this.getItalicOffsetAtMinY() : 0.0f;
        float p = italic ? this.getItalicOffsetAtMaxY() : 0.0f;
        float q = BakedGlyph.getXExpansion(bold);
        vertexConsumer.vertex(matrix, k + o - q, m - q, z).color(color).texture(this.minU, this.minV).light(light);
        vertexConsumer.vertex(matrix, k + p - q, n + q, z).color(color).texture(this.minU, this.maxV).light(light);
        vertexConsumer.vertex(matrix, l + p + q, n + q, z).color(color).texture(this.maxU, this.maxV).light(light);
        vertexConsumer.vertex(matrix, l + o + q, m - q, z).color(color).texture(this.maxU, this.minV).light(light);
    }

    private static float getXExpansion(boolean bold) {
        return bold ? 0.1f : 0.0f;
    }

    private float getItalicOffsetAtMaxY() {
        return 1.0f - 0.25f * this.maxY;
    }

    private float getItalicOffsetAtMinY() {
        return 1.0f - 0.25f * this.minY;
    }

    public void drawRectangle(Rectangle rectangle, Matrix4f matrix, VertexConsumer vertexConsumer, int light, boolean fixedZ) {
        float f;
        float f2 = f = fixedZ ? 0.0f : rectangle.zIndex;
        if (rectangle.hasShadow()) {
            this.drawRectangle(rectangle, rectangle.shadowOffset(), f, rectangle.shadowColor(), vertexConsumer, light, matrix);
            f += fixedZ ? 0.0f : 0.003f;
        }
        this.drawRectangle(rectangle, 0.0f, f, rectangle.color, vertexConsumer, light, matrix);
    }

    private void drawRectangle(Rectangle rectangle, float shadowOffset, float zOffset, int color, VertexConsumer vertexConsumer, int light, Matrix4f matrix) {
        vertexConsumer.vertex(matrix, rectangle.minX + shadowOffset, rectangle.maxY + shadowOffset, zOffset).color(color).texture(this.minU, this.minV).light(light);
        vertexConsumer.vertex(matrix, rectangle.maxX + shadowOffset, rectangle.maxY + shadowOffset, zOffset).color(color).texture(this.minU, this.maxV).light(light);
        vertexConsumer.vertex(matrix, rectangle.maxX + shadowOffset, rectangle.minY + shadowOffset, zOffset).color(color).texture(this.maxU, this.maxV).light(light);
        vertexConsumer.vertex(matrix, rectangle.minX + shadowOffset, rectangle.minY + shadowOffset, zOffset).color(color).texture(this.maxU, this.minV).light(light);
    }

    @Nullable
    public GpuTextureView getTexture() {
        return this.gpuTexture;
    }

    public RenderPipeline getPipeline() {
        return this.textRenderLayers.guiPipeline();
    }

    public RenderLayer getLayer(TextRenderer.TextLayerType layerType) {
        return this.textRenderLayers.getRenderLayer(layerType);
    }

    @Environment(value=EnvType.CLIENT)
    public record DrawnGlyph(float x, float y, int color, int shadowColor, BakedGlyph glyph, Style style, float boldOffset, float shadowOffset) {
        public float getEffectiveMinX() {
            return this.glyph.getEffectiveMinX(this);
        }

        public float getEffectiveMinY() {
            return this.glyph.getEffectiveMinY(this);
        }

        public float getEffectiveMaxX() {
            return this.glyph.getEffectiveMaxX(this);
        }

        public float getEffectiveMaxY() {
            return this.glyph.getEffectiveMaxY(this);
        }

        boolean hasShadow() {
            return this.shadowColor() != 0;
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Rectangle(float minX, float minY, float maxX, float maxY, float zIndex, int color, int shadowColor, float shadowOffset) {
        public Rectangle(float minX, float minY, float maxX, float maxY, float zIndex, int color) {
            this(minX, minY, maxX, maxY, zIndex, color, 0, 0.0f);
        }

        public float getEffectiveMinX() {
            return this.minX;
        }

        public float getEffectiveMinY() {
            return this.minY;
        }

        public float getEffectiveMaxX() {
            return this.maxX + (this.hasShadow() ? this.shadowOffset : 0.0f);
        }

        public float getEffectiveMaxY() {
            return this.maxY + (this.hasShadow() ? this.shadowOffset : 0.0f);
        }

        boolean hasShadow() {
            return this.shadowColor() != 0;
        }
    }
}

