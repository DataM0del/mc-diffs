/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(value=EnvType.CLIENT)
public abstract class BillboardParticle
extends Particle {
    protected float scale;

    protected BillboardParticle(ClientWorld arg, double d, double e, double f) {
        super(arg, d, e, f);
        this.scale = 0.1f * (this.random.nextFloat() * 0.5f + 0.5f) * 2.0f;
    }

    protected BillboardParticle(ClientWorld arg, double d, double e, double f, double g, double h, double i) {
        super(arg, d, e, f, g, h, i);
        this.scale = 0.1f * (this.random.nextFloat() * 0.5f + 0.5f) * 2.0f;
    }

    public Rotator getRotator() {
        return Rotator.ALL_AXIS;
    }

    @Override
    public void render(VertexConsumer vertexConsumer, Camera camera, float tickProgress) {
        Quaternionf quaternionf = new Quaternionf();
        this.getRotator().setRotation(quaternionf, camera, tickProgress);
        if (this.angle != 0.0f) {
            quaternionf.rotateZ(MathHelper.lerp(tickProgress, this.lastAngle, this.angle));
        }
        this.render(vertexConsumer, camera, quaternionf, tickProgress);
    }

    protected void render(VertexConsumer vertexConsumer, Camera camera, Quaternionf quaternionf, float tickProgress) {
        Vec3d lv = camera.getPos();
        float g = (float)(MathHelper.lerp((double)tickProgress, this.lastX, this.x) - lv.getX());
        float h = (float)(MathHelper.lerp((double)tickProgress, this.lastY, this.y) - lv.getY());
        float i = (float)(MathHelper.lerp((double)tickProgress, this.lastZ, this.z) - lv.getZ());
        this.render(vertexConsumer, quaternionf, g, h, i, tickProgress);
    }

    protected void render(VertexConsumer vertexConsumer, Quaternionf quaternionf, float x, float y, float z, float tickProgress) {
        float j = this.getSize(tickProgress);
        float k = this.getMinU();
        float l = this.getMaxU();
        float m = this.getMinV();
        float n = this.getMaxV();
        int o = this.getBrightness(tickProgress);
        this.renderVertex(vertexConsumer, quaternionf, x, y, z, 1.0f, -1.0f, j, l, n, o);
        this.renderVertex(vertexConsumer, quaternionf, x, y, z, 1.0f, 1.0f, j, l, m, o);
        this.renderVertex(vertexConsumer, quaternionf, x, y, z, -1.0f, 1.0f, j, k, m, o);
        this.renderVertex(vertexConsumer, quaternionf, x, y, z, -1.0f, -1.0f, j, k, n, o);
    }

    private void renderVertex(VertexConsumer vertexConsumer, Quaternionf quaternionf, float x, float y, float z, float i, float j, float size, float u, float v, int light) {
        Vector3f vector3f = new Vector3f(i, j, 0.0f).rotate(quaternionf).mul(size).add(x, y, z);
        vertexConsumer.vertex(vector3f.x(), vector3f.y(), vector3f.z()).texture(u, v).color(this.red, this.green, this.blue, this.alpha).light(light);
    }

    public float getSize(float tickProgress) {
        return this.scale;
    }

    @Override
    public Particle scale(float scale) {
        this.scale *= scale;
        return super.scale(scale);
    }

    protected abstract float getMinU();

    protected abstract float getMaxU();

    protected abstract float getMinV();

    protected abstract float getMaxV();

    @Environment(value=EnvType.CLIENT)
    public static interface Rotator {
        public static final Rotator ALL_AXIS = (quaternion, camera, tickProgress) -> quaternion.set(camera.getRotation());
        public static final Rotator Y_AND_W_ONLY = (quaternion, camera, tickProgress) -> quaternion.set(0.0f, camera.getRotation().y, 0.0f, camera.getRotation().w);

        public void setRotation(Quaternionf var1, Camera var2, float var3);
    }
}

