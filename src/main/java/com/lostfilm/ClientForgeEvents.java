package com.lostfilm;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client side: opens the menu and drives a detached camera entity along the shot list. */
@Mod.EventBusSubscriber(modid = LostFilm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private static boolean wasRunning = false;
    private static ActorEntity camEntity;
    private static CameraType oldType;
    private static boolean oldHideGui;
    private static int lastShot = -1;
    private static Vec3 curPos;
    private static float curYaw, curPitch;
    private static long lastNanos;

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        while (ClientModEvents.MENU_KEY.consumeClick()) {
            if (mc.screen == null && mc.level != null) mc.setScreen(new FilmScreen());
        }
        boolean running = FilmState.running;
        if (running && !wasRunning && mc.level != null) beginFilm(mc);
        if (!running && wasRunning) endFilm(mc);
        wasRunning = running;
    }

    private static void beginFilm(Minecraft mc) {
        camEntity = new ActorEntity(ModRegistry.ACTOR.get(), mc.level);
        oldType = mc.options.getCameraType();
        oldHideGui = mc.options.hideGui;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.options.hideGui = true;
        mc.setCameraEntity(camEntity);
        lastShot = -1;
        lastNanos = System.nanoTime();
    }

    private static void endFilm(Minecraft mc) {
        mc.options.hideGui = oldHideGui;
        if (oldType != null) mc.options.setCameraType(oldType);
        if (mc.player != null) mc.setCameraEntity(mc.player);
        camEntity = null;
    }

    @SubscribeEvent
    public static void renderTick(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START || !FilmState.running || camEntity == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity ali = mc.level.getEntity(FilmState.aliId);
        Entity mamad = mc.level.getEntity(FilmState.mamadId);
        if (ali == null || mamad == null) return;

        double t = (System.nanoTime() - FilmState.startNanos) / 50_000_000.0D;
        int idx = -1;
        for (int i = 0; i < CameraDirector.SHOTS.size(); i++) {
            CameraDirector.Shot s = CameraDirector.SHOTS.get(i);
            if (t >= s.start() && t < s.end()) { idx = i; break; }
        }
        if (idx < 0) return;
        CameraDirector.Shot shot = CameraDirector.SHOTS.get(idx);
        double p = Mth.clamp((t - shot.start()) / (shot.end() - shot.start()), 0.0D, 1.0D);
        CameraDirector.Ctx ctx = new CameraDirector.Ctx(FilmState.origin, ali, mamad, e.renderTickTime);

        Vec3 tp = shot.pos().apply(ctx, p);
        Vec3 look = shot.look().apply(ctx, p);
        double dx = look.x - tp.x, dy = look.y - tp.y, dz = look.z - tp.z;
        float ty = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float tpitch = (float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * (180.0D / Math.PI));

        long now = System.nanoTime();
        double dt = Math.min(0.1D, (now - lastNanos) / 1.0e9D);
        lastNanos = now;
        if (idx != lastShot || curPos == null) {       // hard cut at a new shot
            curPos = tp; curYaw = ty; curPitch = tpitch; lastShot = idx;
        } else {
            double k = 3.0D + 9.0D * FilmState.cameraSmooth;
            double f = 1.0D - Math.exp(-k * dt);
            curPos = curPos.add(tp.subtract(curPos).scale(f));
            curYaw = Mth.rotLerp((float) f, curYaw, ty);
            curPitch = Mth.lerp((float) f, curPitch, tpitch);
        }
        applyCamera(curPos, curYaw, curPitch);
    }

    private static void applyCamera(Vec3 pos, float yaw, float pitch) {
        double y = pos.y - camEntity.getEyeHeight();
        camEntity.setPos(pos.x, y, pos.z);
        camEntity.xo = pos.x; camEntity.yo = y; camEntity.zo = pos.z;
        camEntity.xOld = pos.x; camEntity.yOld = y; camEntity.zOld = pos.z;
        camEntity.setYRot(yaw); camEntity.yRotO = yaw;
        camEntity.setXRot(pitch); camEntity.xRotO = pitch;
        camEntity.yHeadRot = yaw; camEntity.yHeadRotO = yaw;
    }

    private ClientForgeEvents() {}
}
