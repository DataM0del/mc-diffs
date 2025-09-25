/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.realms.util;

import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.logging.LogUtils;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.exception.RealmsServiceException;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

@Environment(value=EnvType.CLIENT)
public class RealmsUtil {
    private static final Logger field_61054 = LogUtils.getLogger();
    private static final Text NOW_TEXT = Text.translatable("mco.util.time.now");
    private static final int SECONDS_PER_MINUTE = 60;
    private static final int SECONDS_PER_HOUR = 3600;
    private static final int SECONDS_PER_DAY = 86400;

    public static Text convertToAgePresentation(long milliseconds) {
        if (milliseconds < 0L) {
            return NOW_TEXT;
        }
        long m = milliseconds / 1000L;
        if (m < 60L) {
            return Text.translatable("mco.time.secondsAgo", m);
        }
        if (m < 3600L) {
            long n = m / 60L;
            return Text.translatable("mco.time.minutesAgo", n);
        }
        if (m < 86400L) {
            long n = m / 3600L;
            return Text.translatable("mco.time.hoursAgo", n);
        }
        long n = m / 86400L;
        return Text.translatable("mco.time.daysAgo", n);
    }

    public static Text convertToAgePresentation(Date date) {
        return RealmsUtil.convertToAgePresentation(System.currentTimeMillis() - date.getTime());
    }

    public static void drawPlayerHead(DrawContext context, int x, int y, int size, UUID playerUuid) {
        MinecraftClient lv = MinecraftClient.getInstance();
        ProfileResult profileResult = lv.getSessionService().fetchProfile(playerUuid, false);
        SkinTextures lv2 = profileResult != null ? lv.getSkinProvider().getSkinTextures(profileResult.profile()) : DefaultSkinHelper.getSkinTextures(playerUuid);
        PlayerSkinDrawer.draw(context, lv2, x, y, size);
    }

    public static <T> CompletableFuture<T> method_72217(class_11539<T> arg, @Nullable Consumer<RealmsServiceException> consumer) {
        return CompletableFuture.supplyAsync(() -> {
            RealmsClient lv = RealmsClient.create();
            try {
                return arg.apply(lv);
            } catch (Throwable throwable) {
                if (throwable instanceof RealmsServiceException) {
                    RealmsServiceException lv2 = (RealmsServiceException)throwable;
                    if (consumer != null) {
                        consumer.accept(lv2);
                    }
                } else {
                    field_61054.error("Unhandled exception", throwable);
                }
                throw new RuntimeException(throwable);
            }
        }, Util.getDownloadWorkerExecutor());
    }

    public static CompletableFuture<Void> method_72216(class_11538 arg, @Nullable Consumer<RealmsServiceException> consumer) {
        return RealmsUtil.method_72217(arg, consumer);
    }

    public static Consumer<RealmsServiceException> method_72220(Function<RealmsServiceException, Screen> function) {
        MinecraftClient lv = MinecraftClient.getInstance();
        return arg2 -> lv.execute(() -> lv.setScreen((Screen)function.apply((RealmsServiceException)arg2)));
    }

    public static Consumer<RealmsServiceException> method_72221(Function<RealmsServiceException, Screen> function, String string) {
        return RealmsUtil.method_72220(function).andThen(arg -> field_61054.error(string, (Throwable)arg));
    }

    @FunctionalInterface
    @Environment(value=EnvType.CLIENT)
    public static interface class_11539<T> {
        public T apply(RealmsClient var1) throws RealmsServiceException;
    }

    @FunctionalInterface
    @Environment(value=EnvType.CLIENT)
    public static interface class_11538
    extends class_11539<Void> {
        public void accept(RealmsClient var1) throws RealmsServiceException;

        @Override
        default public Void apply(RealmsClient arg) throws RealmsServiceException {
            this.accept(arg);
            return null;
        }
    }
}

