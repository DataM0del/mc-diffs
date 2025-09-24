/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.util.Identifier;

public record AssetInfo(Identifier id, Identifier texturePath) {
    public static final Codec<AssetInfo> CODEC = Identifier.CODEC.xmap(AssetInfo::new, AssetInfo::id);
    public static final MapCodec<AssetInfo> MAP_CODEC = CODEC.fieldOf("asset_id");
    public static final PacketCodec<ByteBuf, AssetInfo> PACKET_CODEC = PacketCodec.tuple(Identifier.PACKET_CODEC, AssetInfo::id, AssetInfo::new);

    public AssetInfo(Identifier id) {
        this(id, id.withPath(path -> "textures/" + path + ".png"));
    }
}

