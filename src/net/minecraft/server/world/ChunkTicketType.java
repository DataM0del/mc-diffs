/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.server.world;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public record ChunkTicketType(long expiryTicks, boolean persist, Use use) {
    public static final long NO_EXPIRATION = 0L;
    public static final ChunkTicketType START = ChunkTicketType.register("start", 0L, false, Use.LOADING_AND_SIMULATION);
    public static final ChunkTicketType DRAGON = ChunkTicketType.register("dragon", 0L, false, Use.LOADING_AND_SIMULATION);
    public static final ChunkTicketType PLAYER_LOADING = ChunkTicketType.register("player_loading", 0L, false, Use.LOADING);
    public static final ChunkTicketType PLAYER_SIMULATION = ChunkTicketType.register("player_simulation", 0L, false, Use.SIMULATION);
    public static final ChunkTicketType FORCED = ChunkTicketType.register("forced", 0L, true, Use.LOADING_AND_SIMULATION);
    public static final ChunkTicketType PORTAL = ChunkTicketType.register("portal", 300L, true, Use.LOADING_AND_SIMULATION);
    public static final ChunkTicketType ENDER_PEARL = ChunkTicketType.register("ender_pearl", 40L, false, Use.LOADING_AND_SIMULATION);
    public static final ChunkTicketType UNKNOWN = ChunkTicketType.register("unknown", 1L, false, Use.LOADING);

    private static ChunkTicketType register(String id, long expiryTicks, boolean persist, Use use) {
        return Registry.register(Registries.TICKET_TYPE, id, new ChunkTicketType(expiryTicks, persist, use));
    }

    public boolean isForLoading() {
        return this.use == Use.LOADING || this.use == Use.LOADING_AND_SIMULATION;
    }

    public boolean isForSimulation() {
        return this.use == Use.SIMULATION || this.use == Use.LOADING_AND_SIMULATION;
    }

    public boolean canExpire() {
        return this.expiryTicks != 0L;
    }

    public static enum Use {
        LOADING,
        SIMULATION,
        LOADING_AND_SIMULATION;

    }
}

