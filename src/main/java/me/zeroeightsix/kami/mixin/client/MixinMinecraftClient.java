package me.zeroeightsix.kami.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import me.zeroeightsix.kami.KamiMod;
import me.zeroeightsix.kami.event.RenderEvent;
import me.zeroeightsix.kami.event.TickEvent;
import me.zeroeightsix.kami.gui.KamiImgui;
import me.zeroeightsix.kami.setting.KamiConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraftClient {

    @Shadow
    public ClientLevel level;

    @Shadow
    public LocalPlayer player;

    @Shadow @Final private DeltaTracker.Timer deltaTracker;

    @Inject(method = "<init>", at = @At(value = "RETURN"))
    public void init(CallbackInfo info) {
        KamiImgui.INSTANCE.init();
        LogManager.getLogger("KAMI").info("ImGui initialised.");
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V", ordinal = 0, shift = At.Shift.AFTER), cancellable = true)
    public void tick(CallbackInfo info) {
        TickEvent event;
        if (player != null && level != null) {
            event = new TickEvent.InGame(player, level);
        } else {
            event = new TickEvent.OutOfGame();
        }
        ProfilerFiller profiler = Profiler.get();
        profiler.push("kamiTick");
        KamiMod.EVENT_BUS.post(event);
        profiler.pop();
        if (event.isCancelled()) info.cancel();
    }

    /**
     * Fired while the per-frame main-thread gizmo collector is active, so world renderers can emit gizmos.
     */
    @Inject(method = "renderFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;extract(Lnet/minecraft/client/DeltaTracker;Z)V"))
    public void onExtract(boolean advanceGameTime, CallbackInfo ci) {
        if (player == null || level == null) return;
        ProfilerFiller profiler = Profiler.get();
        profiler.push("kamiWorldRender");
        KamiMod.EVENT_BUS.post(new RenderEvent.World(deltaTracker.getGameTimeDeltaPartialTick(false)));
        profiler.pop();
    }

    @Inject(method = "stop", at = @At("HEAD"))
    public void shutdown(CallbackInfo info) {
        save();
    }

    private void save() {
        System.out.println("Shutting down: saving KAMI configuration");
        try {
            KamiConfig.INSTANCE.saveAll();
            System.out.println("Configuration saved.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
