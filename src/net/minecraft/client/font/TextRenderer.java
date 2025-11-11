/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.font;

import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.BakedGlyph;
import net.minecraft.client.font.EmptyBakedGlyph;
import net.minecraft.client.font.FontStorage;
import net.minecraft.client.font.Glyph;
import net.minecraft.client.font.TextHandler;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.text.CharacterVisitor;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.text.TextVisitFactory;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

@Environment(value=EnvType.CLIENT)
public class TextRenderer {
    private static final float Z_INDEX = 0.001f;
    private static final float field_60693 = 0.001f;
    private static final float field_60694 = -0.001f;
    public static final float FORWARD_SHIFT = 0.003f;
    public static final int field_55090 = 0;
    public final int fontHeight = 9;
    public final Random random = Random.create();
    private final Function<Identifier, FontStorage> fontStorageAccessor;
    final boolean validateAdvance;
    private final TextHandler handler;

    public TextRenderer(Function<Identifier, FontStorage> fontStorageAccessor, boolean validateAdvance) {
        this.fontStorageAccessor = fontStorageAccessor;
        this.validateAdvance = validateAdvance;
        this.handler = new TextHandler((codePoint, style) -> this.getFontStorage(style.getFont()).getGlyph(codePoint, this.validateAdvance).getAdvance(style.isBold()));
    }

    FontStorage getFontStorage(Identifier id) {
        return this.fontStorageAccessor.apply(id);
    }

    public String mirror(String text) {
        try {
            Bidi bidi = new Bidi(new ArabicShaping(8).shape(text), 127);
            bidi.setReorderingMode(0);
            return bidi.writeReordered(2);
        } catch (ArabicShapingException arabicShapingException) {
            return text;
        }
    }

    public void draw(String string, float x, float y, int color, boolean shadow, Matrix4f matrix, VertexConsumerProvider vertexConsumers, TextLayerType layerType, int backgroundColor, int light) {
        GlyphDrawable lv = this.prepare(string, x, y, color, shadow, backgroundColor);
        lv.draw(GlyphDrawer.drawing(vertexConsumers, matrix, layerType, light));
    }

    public void draw(Text text, float x, float y, int color, boolean shadow, Matrix4f matrix, VertexConsumerProvider vertexConsumers, TextLayerType layerType, int backgroundColor, int light) {
        GlyphDrawable lv = this.prepare(text.asOrderedText(), x, y, color, shadow, backgroundColor);
        lv.draw(GlyphDrawer.drawing(vertexConsumers, matrix, layerType, light));
    }

    public void draw(OrderedText text, float x, float y, int color, boolean shadow, Matrix4f matrix, VertexConsumerProvider vertexConsumers, TextLayerType layerType, int backgroundColor, int light) {
        GlyphDrawable lv = this.prepare(text, x, y, color, shadow, backgroundColor);
        lv.draw(GlyphDrawer.drawing(vertexConsumers, matrix, layerType, light));
    }

    public void drawWithOutline(OrderedText text, float x, float y, int color, int outlineColor, Matrix4f matrix, VertexConsumerProvider vertexConsumers, int light) {
        Drawer lv = new Drawer(0.0f, 0.0f, outlineColor, false);
        for (int l = -1; l <= 1; ++l) {
            for (int m = -1; m <= 1; ++m) {
                if (l == 0 && m == 0) continue;
                float[] fs = new float[]{x};
                int n = l;
                int o = m;
                text.accept((index, style, codePoint) -> {
                    boolean bl = style.isBold();
                    FontStorage lv = this.getFontStorage(style.getFont());
                    Glyph lv2 = lv.getGlyph(codePoint, this.validateAdvance);
                    arg.x = fs[0] + (float)n * lv2.getShadowOffset();
                    arg.y = y + (float)o * lv2.getShadowOffset();
                    fs[0] = fs[0] + lv2.getAdvance(bl);
                    return lv.accept(index, style.withColor(outlineColor), codePoint);
                });
            }
        }
        GlyphDrawer lv2 = GlyphDrawer.drawing(vertexConsumers, matrix, TextLayerType.NORMAL, light);
        for (BakedGlyph.DrawnGlyph lv3 : lv.drawnGlyphs) {
            lv2.drawGlyph(lv3);
        }
        Drawer lv4 = new Drawer(x, y, color, false);
        text.accept(lv4);
        lv4.draw(GlyphDrawer.drawing(vertexConsumers, matrix, TextLayerType.POLYGON_OFFSET, light));
    }

    public GlyphDrawable prepare(String string, float x, float y, int color, boolean shadow, int backgroundColor) {
        if (this.isRightToLeft()) {
            string = this.mirror(string);
        }
        Drawer lv = new Drawer(x, y, color, backgroundColor, shadow);
        TextVisitFactory.visitFormatted(string, Style.EMPTY, (CharacterVisitor)lv);
        return lv;
    }

    public GlyphDrawable prepare(OrderedText text, float x, float y, int color, boolean shadow, int backgroundColor) {
        Drawer lv = new Drawer(x, y, color, backgroundColor, shadow);
        text.accept(lv);
        return lv;
    }

    public int getWidth(String text) {
        return MathHelper.ceil(this.handler.getWidth(text));
    }

    public int getWidth(StringVisitable text) {
        return MathHelper.ceil(this.handler.getWidth(text));
    }

    public int getWidth(OrderedText text) {
        return MathHelper.ceil(this.handler.getWidth(text));
    }

    public String trimToWidth(String text, int maxWidth, boolean backwards) {
        return backwards ? this.handler.trimToWidthBackwards(text, maxWidth, Style.EMPTY) : this.handler.trimToWidth(text, maxWidth, Style.EMPTY);
    }

    public String trimToWidth(String text, int maxWidth) {
        return this.handler.trimToWidth(text, maxWidth, Style.EMPTY);
    }

    public StringVisitable trimToWidth(StringVisitable text, int width) {
        return this.handler.trimToWidth(text, width, Style.EMPTY);
    }

    public int getWrappedLinesHeight(String text, int maxWidth) {
        return 9 * this.handler.wrapLines(text, maxWidth, Style.EMPTY).size();
    }

    public int getWrappedLinesHeight(StringVisitable text, int maxWidth) {
        return 9 * this.handler.wrapLines(text, maxWidth, Style.EMPTY).size();
    }

    public List<OrderedText> wrapLines(StringVisitable text, int width) {
        return Language.getInstance().reorder(this.handler.wrapLines(text, width, Style.EMPTY));
    }

    public List<StringVisitable> wrapLinesWithoutLanguage(StringVisitable text, int width) {
        return this.handler.wrapLines(text, width, Style.EMPTY);
    }

    public boolean isRightToLeft() {
        return Language.getInstance().isRightToLeft();
    }

    public TextHandler getTextHandler() {
        return this.handler;
    }

    @Environment(value=EnvType.CLIENT)
    public static interface GlyphDrawable {
        public void draw(GlyphDrawer var1);

        @Nullable
        public ScreenRect getScreenRect();
    }

    @Environment(value=EnvType.CLIENT)
    public static interface GlyphDrawer {
        public static GlyphDrawer drawing(final VertexConsumerProvider vertexConsumers, final Matrix4f matrix, final TextLayerType layerType, final int light) {
            return new GlyphDrawer(){

                @Override
                public void drawGlyph(BakedGlyph.DrawnGlyph glyph) {
                    BakedGlyph lv = glyph.glyph();
                    VertexConsumer lv2 = vertexConsumers.getBuffer(lv.getLayer(layerType));
                    lv.draw(glyph, matrix, lv2, light, false);
                }

                @Override
                public void drawRectangle(BakedGlyph bakedGlyph, BakedGlyph.Rectangle rect) {
                    VertexConsumer lv = vertexConsumers.getBuffer(bakedGlyph.getLayer(layerType));
                    bakedGlyph.drawRectangle(rect, matrix, lv, light, false);
                }
            };
        }

        public void drawGlyph(BakedGlyph.DrawnGlyph var1);

        public void drawRectangle(BakedGlyph var1, BakedGlyph.Rectangle var2);
    }

    @Environment(value=EnvType.CLIENT)
    public static enum TextLayerType {
        NORMAL,
        SEE_THROUGH,
        POLYGON_OFFSET;

    }

    @Environment(value=EnvType.CLIENT)
    class Drawer
    implements CharacterVisitor,
    GlyphDrawable {
        private final boolean shadow;
        private final int color;
        private final int backgroundColor;
        float x;
        float y;
        private float minX = Float.MAX_VALUE;
        private float minY = Float.MAX_VALUE;
        private float maxX = -3.4028235E38f;
        private float maxY = -3.4028235E38f;
        private float minBackgroundX = Float.MAX_VALUE;
        private float minBackgroundY = Float.MAX_VALUE;
        private float maxBackgroundX = -3.4028235E38f;
        private float maxBackgroundY = -3.4028235E38f;
        final List<BakedGlyph.DrawnGlyph> drawnGlyphs = new ArrayList<BakedGlyph.DrawnGlyph>();
        @Nullable
        private List<BakedGlyph.Rectangle> rectangles;

        public Drawer(float x, float y, int color, boolean shadow) {
            this(x, y, color, 0, shadow);
        }

        public Drawer(float x, float y, int color, int backgroundColor, boolean shadow) {
            this.x = x;
            this.y = y;
            this.shadow = shadow;
            this.color = color;
            this.backgroundColor = backgroundColor;
            this.updateBackgroundBounds(x, y, 0.0f);
        }

        private void updateTextBounds(float minX, float minY, float maxX, float maxY) {
            this.minX = Math.min(this.minX, minX);
            this.minY = Math.min(this.minY, minY);
            this.maxX = Math.max(this.maxX, maxX);
            this.maxY = Math.max(this.maxY, maxY);
        }

        private void updateBackgroundBounds(float x, float y, float width) {
            if (ColorHelper.getAlpha(this.backgroundColor) == 0) {
                return;
            }
            this.minBackgroundX = Math.min(this.minBackgroundX, x - 1.0f);
            this.minBackgroundY = Math.min(this.minBackgroundY, y - 1.0f);
            this.maxBackgroundX = Math.max(this.maxBackgroundX, x + width);
            this.maxBackgroundY = Math.max(this.maxBackgroundY, y + 9.0f);
            this.updateTextBounds(this.minBackgroundX, this.minBackgroundY, this.maxBackgroundX, this.maxBackgroundY);
        }

        private void addGlyph(BakedGlyph.DrawnGlyph glyph) {
            this.drawnGlyphs.add(glyph);
            this.updateTextBounds(glyph.getEffectiveMinX(), glyph.getEffectiveMinY(), glyph.getEffectiveMaxX(), glyph.getEffectiveMaxY());
        }

        private void addRectangle(BakedGlyph.Rectangle rectangle) {
            if (this.rectangles == null) {
                this.rectangles = new ArrayList<BakedGlyph.Rectangle>();
            }
            this.rectangles.add(rectangle);
            this.updateTextBounds(rectangle.getEffectiveMinX(), rectangle.getEffectiveMinY(), rectangle.getEffectiveMaxX(), rectangle.getEffectiveMaxY());
        }

        @Override
        public boolean accept(int i, Style arg, int j) {
            FontStorage lv = TextRenderer.this.getFontStorage(arg.getFont());
            Glyph lv2 = lv.getGlyph(j, TextRenderer.this.validateAdvance);
            BakedGlyph lv3 = arg.isObfuscated() && j != 32 ? lv.getObfuscatedBakedGlyph(lv2) : lv.getBaked(j);
            boolean bl = arg.isBold();
            TextColor lv4 = arg.getColor();
            int k = this.getRenderColor(lv4);
            int l = this.getShadowColor(arg, k);
            float f = lv2.getAdvance(bl);
            float g = i == 0 ? this.x - 1.0f : this.x;
            float h = lv2.getShadowOffset();
            if (!(lv3 instanceof EmptyBakedGlyph)) {
                float m = bl ? lv2.getBoldOffset() : 0.0f;
                this.addGlyph(new BakedGlyph.DrawnGlyph(this.x, this.y, k, l, lv3, arg, m, h));
            }
            this.updateBackgroundBounds(this.x, this.y, f);
            if (arg.isStrikethrough()) {
                this.addRectangle(new BakedGlyph.Rectangle(g, this.y + 4.5f - 1.0f, this.x + f, this.y + 4.5f, 0.001f, k, l, h));
            }
            if (arg.isUnderlined()) {
                this.addRectangle(new BakedGlyph.Rectangle(g, this.y + 9.0f - 1.0f, this.x + f, this.y + 9.0f, 0.001f, k, l, h));
            }
            this.x += f;
            return true;
        }

        @Override
        public void draw(GlyphDrawer glyphDrawer) {
            BakedGlyph lv = null;
            if (ColorHelper.getAlpha(this.backgroundColor) != 0) {
                BakedGlyph.Rectangle lv2 = new BakedGlyph.Rectangle(this.minBackgroundX, this.minBackgroundY, this.maxBackgroundX, this.maxBackgroundY, -0.001f, this.backgroundColor);
                lv = TextRenderer.this.getFontStorage(Style.DEFAULT_FONT_ID).getRectangleBakedGlyph();
                glyphDrawer.drawRectangle(lv, lv2);
            }
            for (BakedGlyph.DrawnGlyph lv3 : this.drawnGlyphs) {
                glyphDrawer.drawGlyph(lv3);
            }
            if (this.rectangles != null) {
                if (lv == null) {
                    lv = TextRenderer.this.getFontStorage(Style.DEFAULT_FONT_ID).getRectangleBakedGlyph();
                }
                for (BakedGlyph.Rectangle lv4 : this.rectangles) {
                    glyphDrawer.drawRectangle(lv, lv4);
                }
            }
        }

        private int getRenderColor(@Nullable TextColor override) {
            if (override != null) {
                int i = ColorHelper.getAlpha(this.color);
                int j = override.getRgb();
                return ColorHelper.withAlpha(i, j);
            }
            return this.color;
        }

        private int getShadowColor(Style style, int textColor) {
            Integer integer = style.getShadowColor();
            if (integer != null) {
                float f = ColorHelper.getAlphaFloat(textColor);
                float g = ColorHelper.getAlphaFloat(integer);
                if (f != 1.0f) {
                    return ColorHelper.withAlpha(ColorHelper.channelFromFloat(f * g), (int)integer);
                }
                return integer;
            }
            if (this.shadow) {
                return ColorHelper.scaleRgb(textColor, 0.25f);
            }
            return 0;
        }

        @Override
        @Nullable
        public ScreenRect getScreenRect() {
            if (this.minX >= this.maxX || this.minY >= this.maxY) {
                return null;
            }
            int i = MathHelper.floor(this.minX);
            int j = MathHelper.floor(this.minY);
            int k = MathHelper.ceil(this.maxX);
            int l = MathHelper.ceil(this.maxY);
            return new ScreenRect(i, j, k - i, l - j);
        }
    }
}

