/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.render.entity;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityHitbox;
import net.minecraft.client.render.entity.state.EntityHitboxAndView;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAttachmentType;
import net.minecraft.entity.Leashable;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.ExperimentalMinecartController;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

@Environment(value=EnvType.CLIENT)
public abstract class EntityRenderer<T extends Entity, S extends EntityRenderState> {
    protected static final float field_32921 = 0.025f;
    public static final int field_52257 = 24;
    public static final float field_60152 = 0.05f;
    protected final EntityRenderDispatcher dispatcher;
    private final TextRenderer textRenderer;
    protected float shadowRadius;
    protected float shadowOpacity = 1.0f;
    private final S state = this.createRenderState();

    protected EntityRenderer(EntityRendererFactory.Context context) {
        this.dispatcher = context.getRenderDispatcher();
        this.textRenderer = context.getTextRenderer();
    }

    public final int getLight(T entity, float tickProgress) {
        BlockPos lv = BlockPos.ofFloored(((Entity)entity).getClientCameraPosVec(tickProgress));
        return LightmapTextureManager.pack(this.getBlockLight(entity, lv), this.getSkyLight(entity, lv));
    }

    protected int getSkyLight(T entity, BlockPos pos) {
        return ((Entity)entity).getWorld().getLightLevel(LightType.SKY, pos);
    }

    protected int getBlockLight(T entity, BlockPos pos) {
        if (((Entity)entity).isOnFire()) {
            return 15;
        }
        return ((Entity)entity).getWorld().getLightLevel(LightType.BLOCK, pos);
    }

    public boolean shouldRender(T entity, Frustum frustum, double x, double y, double z) {
        Leashable lv2;
        Entity lv3;
        if (!((Entity)entity).shouldRender(x, y, z)) {
            return false;
        }
        if (!this.canBeCulled(entity)) {
            return true;
        }
        Box lv = this.getBoundingBox(entity).expand(0.5);
        if (lv.isNaN() || lv.getAverageSideLength() == 0.0) {
            lv = new Box(((Entity)entity).getX() - 2.0, ((Entity)entity).getY() - 2.0, ((Entity)entity).getZ() - 2.0, ((Entity)entity).getX() + 2.0, ((Entity)entity).getY() + 2.0, ((Entity)entity).getZ() + 2.0);
        }
        if (frustum.isVisible(lv)) {
            return true;
        }
        if (entity instanceof Leashable && (lv3 = (lv2 = (Leashable)entity).getLeashHolder()) != null) {
            Box lv4 = this.dispatcher.getRenderer(lv3).getBoundingBox(lv3);
            return frustum.isVisible(lv4) || frustum.isVisible(lv.union(lv4));
        }
        return false;
    }

    protected Box getBoundingBox(T entity) {
        return ((Entity)entity).getBoundingBox();
    }

    protected boolean canBeCulled(T entity) {
        return true;
    }

    public Vec3d getPositionOffset(S state) {
        if (((EntityRenderState)state).positionOffset != null) {
            return ((EntityRenderState)state).positionOffset;
        }
        return Vec3d.ZERO;
    }

    public void render(S state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        if (((EntityRenderState)state).leashDatas != null) {
            for (EntityRenderState.LeashData lv : ((EntityRenderState)state).leashDatas) {
                EntityRenderer.renderLeash(matrices, vertexConsumers, lv);
            }
        }
        if (((EntityRenderState)state).displayName != null) {
            this.renderLabelIfPresent(state, ((EntityRenderState)state).displayName, matrices, vertexConsumers, light);
        }
    }

    private static void renderLeash(MatrixStack matrices, VertexConsumerProvider vertexConsumers, EntityRenderState.LeashData leashData) {
        int l;
        float f = (float)(leashData.endPos.x - leashData.startPos.x);
        float g = (float)(leashData.endPos.y - leashData.startPos.y);
        float h = (float)(leashData.endPos.z - leashData.startPos.z);
        float i = MathHelper.inverseSqrt(f * f + h * h) * 0.05f / 2.0f;
        float j = h * i;
        float k = f * i;
        matrices.push();
        matrices.translate(leashData.offset);
        VertexConsumer lv = vertexConsumers.getBuffer(RenderLayer.getLeash());
        Matrix4f matrix4f = matrices.peek().getPositionMatrix();
        for (l = 0; l <= 24; ++l) {
            EntityRenderer.renderLeashSegment(lv, matrix4f, f, g, h, 0.05f, 0.05f, j, k, l, false, leashData);
        }
        for (l = 24; l >= 0; --l) {
            EntityRenderer.renderLeashSegment(lv, matrix4f, f, g, h, 0.05f, 0.0f, j, k, l, true, leashData);
        }
        matrices.pop();
    }

    private static void renderLeashSegment(VertexConsumer vertexConsumer, Matrix4f matrix, float leashedEntityX, float leashedEntityY, float leashedEntityZ, float i, float j, float k, float l, int segment, boolean bl, EntityRenderState.LeashData leashData) {
        float n = (float)segment / 24.0f;
        int o = (int)MathHelper.lerp(n, (float)leashData.leashedEntityBlockLight, (float)leashData.leashHolderBlockLight);
        int p = (int)MathHelper.lerp(n, (float)leashData.leashedEntitySkyLight, (float)leashData.leashHolderSkyLight);
        int q = LightmapTextureManager.pack(o, p);
        float r = segment % 2 == (bl ? 1 : 0) ? 0.7f : 1.0f;
        float s = 0.5f * r;
        float t = 0.4f * r;
        float u = 0.3f * r;
        float v = leashedEntityX * n;
        float w = leashData.field_60161 ? (leashedEntityY > 0.0f ? leashedEntityY * n * n : leashedEntityY - leashedEntityY * (1.0f - n) * (1.0f - n)) : leashedEntityY * n;
        float x = leashedEntityZ * n;
        vertexConsumer.vertex(matrix, v - k, w + j, x + l).color(s, t, u, 1.0f).light(q);
        vertexConsumer.vertex(matrix, v + k, w + i - j, x - l).color(s, t, u, 1.0f).light(q);
    }

    protected boolean hasLabel(T entity, double squaredDistanceToCamera) {
        return ((Entity)entity).shouldRenderName() || ((Entity)entity).hasCustomName() && entity == this.dispatcher.targetedEntity;
    }

    public TextRenderer getTextRenderer() {
        return this.textRenderer;
    }

    protected void renderLabelIfPresent(S state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        Vec3d lv = ((EntityRenderState)state).nameLabelPos;
        if (lv == null) {
            return;
        }
        boolean bl = !((EntityRenderState)state).sneaking;
        int j = "deadmau5".equals(text.getString()) ? -10 : 0;
        matrices.push();
        matrices.translate(lv.x, lv.y + 0.5, lv.z);
        matrices.multiply(this.dispatcher.getRotation());
        matrices.scale(0.025f, -0.025f, 0.025f);
        Matrix4f matrix4f = matrices.peek().getPositionMatrix();
        TextRenderer lv2 = this.getTextRenderer();
        float f = (float)(-lv2.getWidth(text)) / 2.0f;
        int k = (int)(MinecraftClient.getInstance().options.getTextBackgroundOpacity(0.25f) * 255.0f) << 24;
        lv2.draw(text, f, (float)j, -2130706433, false, matrix4f, vertexConsumers, bl ? TextRenderer.TextLayerType.SEE_THROUGH : TextRenderer.TextLayerType.NORMAL, k, light);
        if (bl) {
            lv2.draw(text, f, (float)j, -1, false, matrix4f, vertexConsumers, TextRenderer.TextLayerType.NORMAL, 0, LightmapTextureManager.applyEmission(light, 2));
        }
        matrices.pop();
    }

    @Nullable
    protected Text getDisplayName(T entity) {
        return ((Entity)entity).getDisplayName();
    }

    protected float getShadowRadius(S state) {
        return this.shadowRadius;
    }

    protected float getShadowOpacity(S state) {
        return this.shadowOpacity;
    }

    public abstract S createRenderState();

    public final S getAndUpdateRenderState(T entity, float tickProgress) {
        S lv = this.state;
        this.updateRenderState(entity, lv, tickProgress);
        return lv;
    }

    public void updateRenderState(T entity, S state, float tickProgress) {
        Leashable lv3;
        Entity entity2;
        boolean bl;
        ExperimentalMinecartController lv2;
        AbstractMinecartEntity lv;
        Object object;
        ((EntityRenderState)state).entityType = ((Entity)entity).getType();
        ((EntityRenderState)state).x = MathHelper.lerp((double)tickProgress, ((Entity)entity).lastRenderX, ((Entity)entity).getX());
        ((EntityRenderState)state).y = MathHelper.lerp((double)tickProgress, ((Entity)entity).lastRenderY, ((Entity)entity).getY());
        ((EntityRenderState)state).z = MathHelper.lerp((double)tickProgress, ((Entity)entity).lastRenderZ, ((Entity)entity).getZ());
        ((EntityRenderState)state).invisible = ((Entity)entity).isInvisible();
        ((EntityRenderState)state).age = (float)((Entity)entity).age + tickProgress;
        ((EntityRenderState)state).width = ((Entity)entity).getWidth();
        ((EntityRenderState)state).height = ((Entity)entity).getHeight();
        ((EntityRenderState)state).standingEyeHeight = ((Entity)entity).getStandingEyeHeight();
        if (((Entity)entity).hasVehicle() && (object = ((Entity)entity).getVehicle()) instanceof AbstractMinecartEntity && (object = (lv = (AbstractMinecartEntity)object).getController()) instanceof ExperimentalMinecartController && (lv2 = (ExperimentalMinecartController)object).hasCurrentLerpSteps()) {
            double d = MathHelper.lerp((double)tickProgress, lv.lastRenderX, lv.getX());
            double e = MathHelper.lerp((double)tickProgress, lv.lastRenderY, lv.getY());
            double g = MathHelper.lerp((double)tickProgress, lv.lastRenderZ, lv.getZ());
            ((EntityRenderState)state).positionOffset = lv2.getLerpedPosition(tickProgress).subtract(new Vec3d(d, e, g));
        } else {
            ((EntityRenderState)state).positionOffset = null;
        }
        ((EntityRenderState)state).squaredDistanceToCamera = this.dispatcher.getSquaredDistanceToCamera((Entity)entity);
        boolean bl2 = bl = ((EntityRenderState)state).squaredDistanceToCamera < 4096.0 && this.hasLabel(entity, ((EntityRenderState)state).squaredDistanceToCamera);
        if (bl) {
            ((EntityRenderState)state).displayName = this.getDisplayName(entity);
            ((EntityRenderState)state).nameLabelPos = ((Entity)entity).getAttachments().getPointNullable(EntityAttachmentType.NAME_TAG, 0, ((Entity)entity).getLerpedYaw(tickProgress));
        } else {
            ((EntityRenderState)state).displayName = null;
        }
        ((EntityRenderState)state).sneaking = ((Entity)entity).isSneaky();
        if (entity instanceof Leashable && (entity2 = (lv3 = (Leashable)entity).getLeashHolder()) instanceof Entity) {
            int m;
            Entity lv4 = entity2;
            float h = ((Entity)entity).lerpYaw(tickProgress) * ((float)Math.PI / 180);
            Vec3d lv5 = lv3.getLeashOffset(tickProgress);
            BlockPos lv6 = BlockPos.ofFloored(((Entity)entity).getCameraPosVec(tickProgress));
            BlockPos lv7 = BlockPos.ofFloored(lv4.getCameraPosVec(tickProgress));
            int i = this.getBlockLight(entity, lv6);
            int j = this.dispatcher.getRenderer(lv4).getBlockLight(lv4, lv7);
            int k = ((Entity)entity).getWorld().getLightLevel(LightType.SKY, lv6);
            int l = ((Entity)entity).getWorld().getLightLevel(LightType.SKY, lv7);
            boolean bl22 = lv4.hasQuadLeashAttachmentPoints() && lv3.canUseQuadLeashAttachmentPoint();
            int n = m = bl22 ? 4 : 1;
            if (((EntityRenderState)state).leashDatas == null || ((EntityRenderState)state).leashDatas.size() != m) {
                ((EntityRenderState)state).leashDatas = new ArrayList<EntityRenderState.LeashData>(m);
                for (int n2 = 0; n2 < m; ++n2) {
                    ((EntityRenderState)state).leashDatas.add(new EntityRenderState.LeashData());
                }
            }
            if (bl22) {
                float o = lv4.lerpYaw(tickProgress) * ((float)Math.PI / 180);
                Vec3d lv8 = lv4.getLerpedPos(tickProgress);
                Vec3d[] lvs = lv3.getQuadLeashOffsets();
                Vec3d[] lvs2 = lv4.getHeldQuadLeashOffsets();
                for (int p = 0; p < m; ++p) {
                    EntityRenderState.LeashData lv9 = ((EntityRenderState)state).leashDatas.get(p);
                    lv9.offset = lvs[p].rotateY(-h);
                    lv9.startPos = ((Entity)entity).getLerpedPos(tickProgress).add(lv9.offset);
                    lv9.endPos = lv8.add(lvs2[p].rotateY(-o));
                    lv9.leashedEntityBlockLight = i;
                    lv9.leashHolderBlockLight = j;
                    lv9.leashedEntitySkyLight = k;
                    lv9.leashHolderSkyLight = l;
                    lv9.field_60161 = false;
                }
            } else {
                Vec3d lv10 = lv5.rotateY(-h);
                EntityRenderState.LeashData lv11 = ((EntityRenderState)state).leashDatas.getFirst();
                lv11.offset = lv10;
                lv11.startPos = ((Entity)entity).getLerpedPos(tickProgress).add(lv10);
                lv11.endPos = lv4.getLeashPos(tickProgress);
                lv11.leashedEntityBlockLight = i;
                lv11.leashHolderBlockLight = j;
                lv11.leashedEntitySkyLight = k;
                lv11.leashHolderSkyLight = l;
            }
        } else {
            ((EntityRenderState)state).leashDatas = null;
        }
        ((EntityRenderState)state).onFire = ((Entity)entity).doesRenderOnFire();
        MinecraftClient lv12 = MinecraftClient.getInstance();
        if (lv12.getEntityRenderDispatcher().shouldRenderHitboxes() && !((EntityRenderState)state).invisible && !lv12.hasReducedDebugInfo()) {
            this.updateDebugState(entity, state, tickProgress);
        } else {
            ((EntityRenderState)state).hitbox = null;
            ((EntityRenderState)state).debugInfo = null;
        }
    }

    private void updateDebugState(T entity, S state, float tickProgress) {
        ((EntityRenderState)state).hitbox = this.createHitbox(entity, tickProgress, false);
        ((EntityRenderState)state).debugInfo = null;
    }

    private EntityHitboxAndView createHitbox(T entity, float tickProgress, boolean green) {
        ImmutableList.Builder<EntityHitbox> builder = new ImmutableList.Builder<EntityHitbox>();
        Box lv = ((Entity)entity).getBoundingBox();
        EntityHitbox lv2 = green ? new EntityHitbox(lv.minX - ((Entity)entity).getX(), lv.minY - ((Entity)entity).getY(), lv.minZ - ((Entity)entity).getZ(), lv.maxX - ((Entity)entity).getX(), lv.maxY - ((Entity)entity).getY(), lv.maxZ - ((Entity)entity).getZ(), 0.0f, 1.0f, 0.0f) : new EntityHitbox(lv.minX - ((Entity)entity).getX(), lv.minY - ((Entity)entity).getY(), lv.minZ - ((Entity)entity).getZ(), lv.maxX - ((Entity)entity).getX(), lv.maxY - ((Entity)entity).getY(), lv.maxZ - ((Entity)entity).getZ(), 1.0f, 1.0f, 1.0f);
        builder.add((Object)lv2);
        Entity lv3 = ((Entity)entity).getVehicle();
        if (lv3 != null) {
            float g = Math.min(lv3.getWidth(), ((Entity)entity).getWidth()) / 2.0f;
            float h = 0.0625f;
            Vec3d lv4 = lv3.getPassengerRidingPos((Entity)entity).subtract(((Entity)entity).getPos());
            EntityHitbox lv5 = new EntityHitbox(lv4.x - (double)g, lv4.y, lv4.z - (double)g, lv4.x + (double)g, lv4.y + 0.0625, lv4.z + (double)g, 1.0f, 1.0f, 0.0f);
            builder.add((Object)lv5);
        }
        this.appendHitboxes(entity, builder, tickProgress);
        Vec3d lv6 = ((Entity)entity).getRotationVec(tickProgress);
        return new EntityHitboxAndView(lv6.x, lv6.y, lv6.z, (ImmutableList<EntityHitbox>)builder.build());
    }

    protected void appendHitboxes(T entity, ImmutableList.Builder<EntityHitbox> builder, float tickProgress) {
    }

    @Nullable
    private static Entity getServerEntity(Entity clientEntity) {
        ServerWorld lv2;
        IntegratedServer lv = MinecraftClient.getInstance().getServer();
        if (lv != null && (lv2 = lv.getWorld(clientEntity.getWorld().getRegistryKey())) != null) {
            return lv2.getEntityById(clientEntity.getId());
        }
        return null;
    }
}

