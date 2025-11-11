/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.render.item.model.special;

import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.SkullBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.SkullBlockEntityModel;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.texture.PlayerSkinProvider;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@Environment(value=EnvType.CLIENT)
public class PlayerHeadModelRenderer
implements SpecialModelRenderer<Data> {
    private final Map<ProfileComponent, Data> profileCache = new HashMap<ProfileComponent, Data>();
    private final PlayerSkinProvider playerSkinProvider;
    private final SkullBlockEntityModel model;
    private final Data data;

    PlayerHeadModelRenderer(PlayerSkinProvider playerSkinProvider, SkullBlockEntityModel model, Data data) {
        this.playerSkinProvider = playerSkinProvider;
        this.model = model;
        this.data = data;
    }

    @Override
    public void render(@Nullable Data arg, ItemDisplayContext arg2, MatrixStack arg3, VertexConsumerProvider arg4, int i, int j, boolean bl) {
        Data lv = Objects.requireNonNullElse(arg, this.data);
        RenderLayer lv2 = lv.layer();
        SkullBlockEntityRenderer.renderSkull(null, 180.0f, 0.0f, arg3, arg4, i, this.model, lv2);
    }

    @Override
    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack lv = new MatrixStack();
        lv.translate(0.5f, 0.0f, 0.5f);
        lv.scale(-1.0f, -1.0f, 1.0f);
        this.model.getRootPart().collectVertices(lv, vertices);
    }

    @Override
    @Nullable
    public Data getData(ItemStack arg) {
        ProfileComponent lv = arg.get(DataComponentTypes.PROFILE);
        if (lv == null) {
            return null;
        }
        Data lv2 = this.profileCache.get(lv);
        if (lv2 != null) {
            return lv2;
        }
        ProfileComponent lv3 = lv.resolve();
        if (lv3 != null) {
            return this.createData(lv3);
        }
        return null;
    }

    @Nullable
    private Data createData(ProfileComponent profileComponent) {
        SkinTextures lv = this.playerSkinProvider.getSkinTextures(profileComponent.gameProfile(), null);
        if (lv != null) {
            Data lv2 = Data.of(lv);
            this.profileCache.put(profileComponent, lv2);
            return lv2;
        }
        return null;
    }

    @Override
    @Nullable
    public /* synthetic */ Object getData(ItemStack stack) {
        return this.getData(stack);
    }

    @Environment(value=EnvType.CLIENT)
    public record Data(RenderLayer layer) {
        static Data of(SkinTextures textures) {
            return new Data(SkullBlockEntityRenderer.getTranslucentRenderLayer(textures.texture()));
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Unbaked() implements SpecialModelRenderer.Unbaked
    {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(Unbaked::new);

        public MapCodec<Unbaked> getCodec() {
            return CODEC;
        }

        @Override
        @Nullable
        public SpecialModelRenderer<?> bake(LoadedEntityModels entityModels) {
            SkullBlockEntityModel lv = SkullBlockEntityRenderer.getModels(entityModels, SkullBlock.Type.PLAYER);
            if (lv == null) {
                return null;
            }
            return new PlayerHeadModelRenderer(MinecraftClient.getInstance().getSkinProvider(), lv, Data.of(DefaultSkinHelper.getSteve()));
        }
    }
}

