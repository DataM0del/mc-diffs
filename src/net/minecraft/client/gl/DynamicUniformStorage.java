/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.gl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.MappableRingBuffer;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

@Environment(value=EnvType.CLIENT)
public class DynamicUniformStorage<T extends Uploadable>
implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final List<MappableRingBuffer> oldBuffers = new ArrayList<MappableRingBuffer>();
    private final int blockSize;
    private MappableRingBuffer buffer;
    private int size;
    private int capacity;
    @Nullable
    private T lastWrittenValue;
    private final String name;

    public DynamicUniformStorage(String name, int blockSize, int capacity) {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.blockSize = MathHelper.roundUpToMultiple(blockSize, gpuDevice.getUniformOffsetAlignment());
        this.capacity = MathHelper.smallestEncompassingPowerOfTwo(capacity);
        this.size = 0;
        this.buffer = new MappableRingBuffer(() -> name + " x" + this.blockSize, 130, this.blockSize * this.capacity);
        this.name = name;
    }

    public void clear() {
        this.size = 0;
        this.lastWrittenValue = null;
        this.buffer.rotate();
        if (!this.oldBuffers.isEmpty()) {
            for (MappableRingBuffer lv : this.oldBuffers) {
                lv.close();
            }
            this.oldBuffers.clear();
        }
    }

    private void growBuffer(int capacity) {
        this.capacity = capacity;
        this.size = 0;
        this.lastWrittenValue = null;
        this.oldBuffers.add(this.buffer);
        this.buffer = new MappableRingBuffer(() -> this.name + " x" + this.blockSize, 130, this.blockSize * this.capacity);
    }

    public GpuBufferSlice write(T value) {
        int i;
        if (this.lastWrittenValue != null && this.lastWrittenValue.equals(value)) {
            return this.buffer.getBlocking().slice((this.size - 1) * this.blockSize, this.blockSize);
        }
        if (this.size >= this.capacity) {
            i = this.capacity * 2;
            LOGGER.info("Resizing " + this.name + ", capacity limit of {} reached during a single frame. New capacity will be {}.", (Object)this.capacity, (Object)i);
            this.growBuffer(i);
        }
        i = this.size * this.blockSize;
        try (GpuBuffer.MappedView mappedView = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.buffer.getBlocking().slice(i, this.blockSize), false, true);){
            value.write(mappedView.data());
        }
        ++this.size;
        this.lastWrittenValue = value;
        return this.buffer.getBlocking().slice(i, this.blockSize);
    }

    public GpuBufferSlice[] writeAll(T[] values) {
        int i;
        if (values.length == 0) {
            return new GpuBufferSlice[0];
        }
        if (this.size + values.length > this.capacity) {
            i = MathHelper.smallestEncompassingPowerOfTwo(Math.max(this.capacity + 1, values.length));
            LOGGER.info("Resizing " + this.name + ", capacity limit of {} reached during a single frame. New capacity will be {}.", (Object)this.capacity, (Object)i);
            this.growBuffer(i);
        }
        i = this.size * this.blockSize;
        GpuBufferSlice[] gpuBufferSlices = new GpuBufferSlice[values.length];
        try (GpuBuffer.MappedView mappedView = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.buffer.getBlocking().slice(i, values.length * this.blockSize), false, true);){
            ByteBuffer byteBuffer = mappedView.data();
            for (int j = 0; j < values.length; ++j) {
                T lv = values[j];
                gpuBufferSlices[j] = this.buffer.getBlocking().slice(i + j * this.blockSize, this.blockSize);
                byteBuffer.position(j * this.blockSize);
                lv.write(byteBuffer);
            }
        }
        this.size += values.length;
        this.lastWrittenValue = values[values.length - 1];
        return gpuBufferSlices;
    }

    @Override
    public void close() {
        for (MappableRingBuffer lv : this.oldBuffers) {
            lv.close();
        }
        this.buffer.close();
    }

    @Environment(value=EnvType.CLIENT)
    public static interface Uploadable {
        public void write(ByteBuffer var1);
    }
}

