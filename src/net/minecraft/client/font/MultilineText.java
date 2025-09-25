/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.font;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Language;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

@Environment(value=EnvType.CLIENT)
public interface MultilineText {
    public static final MultilineText EMPTY = new MultilineText(){

        @Override
        public void drawCenterWithShadow(DrawContext context, int x, int y) {
        }

        @Override
        public void drawCenterWithShadow(DrawContext context, int x, int y, int lineHeight, int color) {
        }

        @Override
        public void drawWithShadow(DrawContext context, int x, int y, int lineHeight, int color) {
        }

        @Override
        public int draw(DrawContext context, int x, int y, int lineHeight, int color) {
            return y;
        }

        @Override
        @Nullable
        public Style getStyleAtCentered(int x, int y, int k, double mouseX, double mouseY) {
            return null;
        }

        @Override
        @Nullable
        public Style getStyleAtLeftAligned(int x, int y, int k, double mouseX, double mouseY) {
            return null;
        }

        @Override
        public int count() {
            return 0;
        }

        @Override
        public int getMaxWidth() {
            return 0;
        }
    };

    public static MultilineText create(TextRenderer renderer, Text ... texts) {
        return MultilineText.create(renderer, Integer.MAX_VALUE, Integer.MAX_VALUE, texts);
    }

    public static MultilineText create(TextRenderer renderer, int maxWidth, Text ... texts) {
        return MultilineText.create(renderer, maxWidth, Integer.MAX_VALUE, texts);
    }

    public static MultilineText create(TextRenderer renderer, Text text, int maxWidth) {
        return MultilineText.create(renderer, maxWidth, Integer.MAX_VALUE, text);
    }

    public static MultilineText create(final TextRenderer renderer, final int maxWidth, final int maxLines, final Text ... texts) {
        if (texts.length == 0) {
            return EMPTY;
        }
        return new MultilineText(){
            @Nullable
            private List<Line> lines;
            @Nullable
            private Language language;

            @Override
            public void drawCenterWithShadow(DrawContext context, int x, int y) {
                this.drawCenterWithShadow(context, x, y, renderer.fontHeight, -1);
            }

            @Override
            public void drawCenterWithShadow(DrawContext context, int x, int y, int lineHeight, int color) {
                int m = y;
                for (Line lv : this.getLines()) {
                    context.drawTextWithShadow(renderer, lv.text, x - lv.width / 2, m, color);
                    m += lineHeight;
                }
            }

            @Override
            public void drawWithShadow(DrawContext context, int x, int y, int lineHeight, int color) {
                int m = y;
                for (Line lv : this.getLines()) {
                    context.drawTextWithShadow(renderer, lv.text, x, m, color);
                    m += lineHeight;
                }
            }

            @Override
            public int draw(DrawContext context, int x, int y, int lineHeight, int color) {
                int m = y;
                for (Line lv : this.getLines()) {
                    context.drawText(renderer, lv.text, x, m, color, false);
                    m += lineHeight;
                }
                return m;
            }

            @Override
            @Nullable
            public Style getStyleAtCentered(int x, int y, int k, double mouseX, double mouseY) {
                List<Line> list = this.getLines();
                int l = MathHelper.floor((mouseY - (double)y) / (double)k);
                if (l < 0 || l >= list.size()) {
                    return null;
                }
                Line lv = list.get(l);
                int m = x - lv.width / 2;
                if (mouseX < (double)m) {
                    return null;
                }
                int n = MathHelper.floor(mouseX - (double)m);
                return renderer.getTextHandler().getStyleAt(lv.text, n);
            }

            @Override
            @Nullable
            public Style getStyleAtLeftAligned(int x, int y, int k, double mouseX, double mouseY) {
                if (mouseX < (double)x) {
                    return null;
                }
                List<Line> list = this.getLines();
                int l = MathHelper.floor((mouseY - (double)y) / (double)k);
                if (l < 0 || l >= list.size()) {
                    return null;
                }
                Line lv = list.get(l);
                int m = MathHelper.floor(mouseX - (double)x);
                return renderer.getTextHandler().getStyleAt(lv.text, m);
            }

            private List<Line> getLines() {
                Language lv = Language.getInstance();
                if (this.lines != null && lv == this.language) {
                    return this.lines;
                }
                this.language = lv;
                ArrayList<StringVisitable> list = new ArrayList<StringVisitable>();
                for (Text lv2 : texts) {
                    list.addAll(renderer.wrapLinesWithoutLanguage(lv2, maxWidth));
                }
                this.lines = new ArrayList<Line>();
                int i = Math.min(list.size(), maxLines);
                List list2 = list.subList(0, i);
                for (int j = 0; j < list2.size(); ++j) {
                    StringVisitable lv3 = (StringVisitable)list2.get(j);
                    OrderedText lv4 = Language.getInstance().reorder(lv3);
                    if (j == list2.size() - 1 && i == maxLines && i != list.size()) {
                        StringVisitable lv5 = renderer.trimToWidth(lv3, renderer.getWidth(lv3) - renderer.getWidth(ScreenTexts.ELLIPSIS));
                        StringVisitable lv6 = StringVisitable.concat(lv5, ScreenTexts.ELLIPSIS);
                        this.lines.add(new Line(Language.getInstance().reorder(lv6), renderer.getWidth(lv6)));
                        continue;
                    }
                    this.lines.add(new Line(lv4, renderer.getWidth(lv4)));
                }
                return this.lines;
            }

            @Override
            public int count() {
                return this.getLines().size();
            }

            @Override
            public int getMaxWidth() {
                return Math.min(maxWidth, this.getLines().stream().mapToInt(Line::width).max().orElse(0));
            }
        };
    }

    public void drawCenterWithShadow(DrawContext var1, int var2, int var3);

    public void drawCenterWithShadow(DrawContext var1, int var2, int var3, int var4, int var5);

    public void drawWithShadow(DrawContext var1, int var2, int var3, int var4, int var5);

    public int draw(DrawContext var1, int var2, int var3, int var4, int var5);

    @Nullable
    public Style getStyleAtCentered(int var1, int var2, int var3, double var4, double var6);

    @Nullable
    public Style getStyleAtLeftAligned(int var1, int var2, int var3, double var4, double var6);

    public int count();

    public int getMaxWidth();

    @Environment(value=EnvType.CLIENT)
    public record Line(OrderedText text, int width) {
    }
}

