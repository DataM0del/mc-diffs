/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package com.mojang.blaze3d.buffers;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.annotation.DeobfuscateClass;

@Environment(value=EnvType.CLIENT)
@DeobfuscateClass
public abstract class GpuBuffer
implements AutoCloseable {
    private final BufferType type;
    private final BufferUsage usage;
    public int size;

    public GpuBuffer(BufferType type, BufferUsage usage, int size) {
        this.type = type;
        this.size = size;
        this.usage = usage;
    }

    public int size() {
        return this.size;
    }

    public BufferType type() {
        return this.type;
    }

    public BufferUsage usage() {
        return this.usage;
    }

    public abstract boolean isClosed();

    @Override
    public abstract void close();

    @Environment(value=EnvType.CLIENT)
    @DeobfuscateClass
    public static interface ReadView
    extends AutoCloseable {
        public ByteBuffer data();

        @Override
        public void close();
    }
}

