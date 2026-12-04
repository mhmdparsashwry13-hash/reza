package com.lostfilm;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Client side: the automatic cinematic shot list. Times are in ticks (20 = 1 second). */
public final class CameraDirector {

    public record Ctx(Vec3 origin, Entity ali, Entity mamad, float pt) {
        Vec3 mid() { return ali.getPosition(pt).add(mamad.getPosition(pt)).scale(0.5D); }
    }

    public record Shot(int start, int end, BiFunction<Ctx, Double, Vec3> pos, BiFunction<Ctx, Double, Vec3> look) {}

    private static double lerp(double p, double a, double b) { return a + (b - a) * p; }

    private static Shot close(int s, int e, boolean isAli, double d0, double d1) {
        return new Shot(s, e,
                (c, p) -> {
                    Entity t = isAli ? c.ali : c.mamad;
                    Vec3 eye = t.getEyePosition(c.pt);
                    return eye.add(t.getViewVector(c.pt).yRot(0.75F).scale(lerp(p, d0, d1))).add(0, 0.1, 0);
                },
                (c, p) -> (isAli ? c.ali : c.mamad).getEyePosition(c.pt));
    }

    private static Shot follow(int s, int e, double dist, double h) {
        return new Shot(s, e,
                (c, p) -> {
                    Vec3 v = c.ali.getViewVector(c.pt);
                    Vec3 head = new Vec3(v.x, 0, v.z).normalize();
                    return c.mid().subtract(head.scale(dist)).add(0, h, 0);
                },
                (c, p) -> c.mid().add(0, 1.2, 0));
    }

    private static Shot wide(int s, int e, Vec3 a, Vec3 b) {
        return new Shot(s, e,
                (c, p) -> c.origin.add(lerp(p, a.x, b.x), lerp(p, a.y, b.y), lerp(p, a.z, b.z)),
                (c, p) -> c.mid().add(0, 1.0, 0));
    }

    public static final List<Shot> SHOTS = List.of(
            follow(0, 170, 6.0, 2.2),                                        // scene 1: walking through forest
            close(170, 250, true, 2.0, 1.5),                                 // Ali line
            close(250, 340, false, 2.0, 1.5),                                // Mamad line
            wide(340, 520, new Vec3(9, 3.5, 10), new Vec3(9, 3.2, 16)),      // temple from outside, they go in
            close(520, 600, false, 1.8, 1.3),                                // Mamad scared
            close(600, 680, true, 1.8, 1.3),                                 // Ali reassures
            follow(680, 820, 3.2, 1.9),                                      // walking to the chest
            close(820, 910, false, 1.8, 1.3),                                // Mamad: half is mine
            close(910, 1000, true, 1.8, 1.3),                                // Ali joke
            wide(1000, 1100, new Vec3(-4.3, 3.8, 21.8), new Vec3(-3.5, 3.5, 22.5)) // final wide shot inside
    );

    private CameraDirector() {}
}
