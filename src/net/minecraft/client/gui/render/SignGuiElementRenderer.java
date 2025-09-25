/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.gui.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.render.SpecialGuiElementRenderer;
import net.minecraft.client.gui.render.state.special.SignGuiElementRenderState;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;

@Environment(value=EnvType.CLIENT)
public class SignGuiElementRenderer
extends SpecialGuiElementRenderer<SignGuiElementRenderState> {
    public SignGuiElementRenderer(VertexConsumerProvider.Immediate arg) {
        super(arg);
    }

    @Override
    public Class<SignGuiElementRenderState> getElementClass() {
        return SignGuiElementRenderState.class;
    }

    @Override
    protected void render(SignGuiElementRenderState arg, MatrixStack arg2) {
        MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_FLAT);
        arg2.translate(0.0f, -0.75f, 0.0f);
        SpriteIdentifier lv = TexturedRenderLayers.getSignTextureId(arg.woodType());
        Model lv2 = arg.signModel();
        VertexConsumer lv3 = lv.getVertexConsumer(this.vertexConsumers, lv2::getLayer);
        lv2.render(arg2, lv3, 0xF000F0, OverlayTexture.DEFAULT_UV);
    }

    @Override
    protected String getName() {
        return "sign";
    }
}

