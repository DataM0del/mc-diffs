/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.gl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.StringIdentifiable;

@Environment(value=EnvType.CLIENT)
public enum UniformType implements StringIdentifiable
{
    INT(1, "int"),
    IVEC3(3, "ivec3"),
    FLOAT(1, "float"),
    VEC2(2, "vec2"),
    VEC3(3, "vec3"),
    VEC4(4, "vec4"),
    MATRIX4X4(16, "matrix4x4");

    public static final StringIdentifiable.EnumCodec<UniformType> CODEC;
    final int size;
    final String name;

    private UniformType(int size, String name) {
        this.size = size;
        this.name = name;
    }

    public int size() {
        return this.size;
    }

    public boolean isIntegerData() {
        return this == INT || this == IVEC3;
    }

    @Override
    public String asString() {
        return this.name;
    }

    public int count() {
        return this.size;
    }

    static {
        CODEC = StringIdentifiable.createCodec(UniformType::values);
    }
}

