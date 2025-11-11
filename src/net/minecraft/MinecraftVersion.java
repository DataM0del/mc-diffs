/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.UUID;
import net.minecraft.GameVersion;
import net.minecraft.SaveVersion;
import net.minecraft.SharedConstants;
import net.minecraft.util.JsonHelper;
import org.slf4j.Logger;

public class MinecraftVersion {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final GameVersion CURRENT = MinecraftVersion.createCurrent();

    private static GameVersion createCurrent() {
        return new GameVersion.Impl(UUID.randomUUID().toString().replaceAll("-", ""), "1.21.6", new SaveVersion(4435, "main"), SharedConstants.getProtocolVersion(), 63, 80, new Date(), true);
    }

    private static GameVersion fromJson(JsonObject json) {
        JsonObject jsonObject2 = JsonHelper.getObject(json, "pack_version");
        return new GameVersion.Impl(JsonHelper.getString(json, "id"), JsonHelper.getString(json, "name"), new SaveVersion(JsonHelper.getInt(json, "world_version"), JsonHelper.getString(json, "series_id", "main")), JsonHelper.getInt(json, "protocol_version"), JsonHelper.getInt(jsonObject2, "resource"), JsonHelper.getInt(jsonObject2, "data"), Date.from(ZonedDateTime.parse(JsonHelper.getString(json, "build_time")).toInstant()), JsonHelper.getBoolean(json, "stable"));
    }

    /*
     * Enabled aggressive exception aggregation
     */
    public static GameVersion create() {
        try (InputStream inputStream = MinecraftVersion.class.getResourceAsStream("/version.json");){
            GameVersion gameVersion;
            if (inputStream == null) {
                LOGGER.warn("Missing version information!");
                GameVersion gameVersion2 = CURRENT;
                return gameVersion2;
            }
            try (InputStreamReader inputStreamReader = new InputStreamReader(inputStream);){
                gameVersion = MinecraftVersion.fromJson(JsonHelper.deserialize(inputStreamReader));
            }
            return gameVersion;
        } catch (JsonParseException | IOException exception) {
            throw new IllegalStateException("Game version information is corrupt", exception);
        }
    }
}

