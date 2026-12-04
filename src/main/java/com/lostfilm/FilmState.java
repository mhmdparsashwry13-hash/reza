package com.lostfilm;

import net.minecraft.world.phys.Vec3;

/** Shared state between the server-side Director and the client-side camera (single-player only). */
public final class FilmState {
    public static volatile boolean running = false;
    public static volatile long startNanos = 0L;
    public static volatile Vec3 origin = Vec3.ZERO;
    public static volatile int aliId = -1;
    public static volatile int mamadId = -1;
    public static volatile boolean requestStart = false;
    public static volatile boolean requestStop = false;
    public static volatile float volume = 1.0F;      // 0..1 (up to 1.5 effective)
    public static volatile float cameraSmooth = 0.5F; // 0..1

    private FilmState() {}
}
