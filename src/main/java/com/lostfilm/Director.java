package com.lostfilm;

import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

/** Server side: builds the temple, spawns actors, runs the timeline (20 ticks = 1 second). */
public class Director {
    public static final int END_TICK = 1100;

    private final TreeMap<Integer, Runnable> steps = new TreeMap<>();
    private int tick;
    private boolean active;
    private ServerLevel level;
    private ServerPlayer player;
    private BlockPos o;
    private ActorEntity ali, mamad;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (FilmState.requestStop) { FilmState.requestStop = false; stop(); }
        if (FilmState.requestStart) { FilmState.requestStart = false; stop(); start(); }
        if (!active) return;
        Runnable r = steps.get(tick);
        if (r != null) r.run();
        if (tick >= END_TICK) { stop(); return; }
        tick++;
    }

    // ---------- helpers ----------
    private Vec3 p(double dx, double dz) { return new Vec3(o.getX() + 0.5 + dx, o.getY(), o.getZ() + 0.5 + dz); }

    private void walk(ActorEntity a, double dx, double dz, double speed) {
        Vec3 t = p(dx, dz);
        a.getNavigation().moveTo(t.x, t.y, t.z, speed);
    }

    private void faceTo(ActorEntity a, Vec3 t) {
        double dx = t.x - a.getX(), dz = t.z - a.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        a.setYRot(yaw); a.yRotO = yaw; a.yHeadRot = yaw; a.yHeadRotO = yaw; a.yBodyRot = yaw; a.yBodyRotO = yaw;
        a.getNavigation().stop();
    }

    private void say(ActorEntity a, String key, String name, String text) {
        SoundEvent s = ModRegistry.VOICE.get(key).get();
        level.playSound(null, a.getX(), a.getY(), a.getZ(), s, SoundSource.VOICE,
                3.0F * FilmState.volume, 1.0F);
        player.displayClientMessage(new TextComponent(name + ": " + text), true);
    }

    private void sfx(SoundEvent s, Vec3 at, float vol) {
        level.playSound(null, at.x, at.y, at.z, s, SoundSource.AMBIENT, vol * FilmState.volume, 1.0F);
    }

    private ActorEntity spawn(int role, String name, Vec3 pos) {
        ActorEntity a = ModRegistry.ACTOR.get().create(level);
        a.setRole(role);
        a.setCustomName(new TextComponent(name));
        a.setCustomNameVisible(true);
        a.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        level.addFreshEntity(a);
        return a;
    }

    private void set(int x, int y, int z, Block b) { level.setBlock(new BlockPos(x, y, z), b.defaultBlockState(), 3); }

    private void buildTemple() {
        int ox = o.getX(), oy = o.getY(), oz = o.getZ();
        for (int x = -5; x <= 5; x++) {
            for (int z = 20; z <= 30; z++) {
                for (int y = -4; y <= 7; y++) {
                    boolean wall = (Math.abs(x) == 5 || z == 20 || z == 30);
                    Block b;
                    if (y <= -1) b = Blocks.STONE_BRICKS;
                    else if (y == 5) b = Blocks.STONE_BRICKS;
                    else if (y >= 6) b = Blocks.AIR;
                    else if (wall && y <= 4) {
                        int r = level.random.nextInt(4);
                        b = r == 0 ? Blocks.MOSSY_STONE_BRICKS : r == 1 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS;
                    } else b = Blocks.AIR;
                    set(ox + x, oy + y, oz + z, b);
                }
            }
        }
        // entrance (3 wide, 3 high) in the front wall
        for (int x = -1; x <= 1; x++) for (int y = 0; y <= 2; y++) set(ox + x, oy + y, oz + 20, Blocks.AIR);
        // torches
        int[][] t = {{-4, 21}, {4, 21}, {-4, 29}, {4, 29}};
        for (int[] q : t) set(ox + q[0], oy, oz + q[1], Blocks.TORCH);
        // chest with gold
        BlockPos cp = new BlockPos(ox, oy, oz + 28);
        level.setBlock(cp, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), 3);
        if (level.getBlockEntity(cp) instanceof ChestBlockEntity c) {
            c.setItem(0, new ItemStack(Items.GOLD_INGOT, 12));
            c.setItem(1, new ItemStack(Items.DIAMOND, 3));
        }
    }

    // ---------- control ----------
    private void start() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getPlayerList().getPlayers().isEmpty()) return;
        player = server.getPlayerList().getPlayers().get(0);
        level = player.getLevel();
        o = player.blockPosition();
        steps.clear();
        tick = 0;

        level.setDayTime(level.getDayTime() / 24000L * 24000L + 1000L);
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 120, 0, false, false));
        buildTemple();

        ali = spawn(0, "Ali", p(-1.2, 0));
        mamad = spawn(1, "Mamad", p(1.2, 0));
        FilmState.origin = new Vec3(o.getX() + 0.5, o.getY(), o.getZ() + 0.5);
        FilmState.aliId = ali.getId();
        FilmState.mamadId = mamad.getId();

        // ----- Scene 1: finding the temple -----
        steps.put(0, () -> {
            var music = ModRegistry.VOICE.get("music_bg").get();
            level.playSound(null, player.getX(), player.getY(), player.getZ(), music, SoundSource.MUSIC,
                    1.0F * FilmState.volume, 1.0F);
        });
        steps.put(10, () -> { walk(ali, -1.2, 17, 1.0); walk(mamad, 1.2, 17, 1.0); });
        steps.put(170, () -> {
            faceTo(ali, mamad.position()); faceTo(mamad, ali.position());
            say(ali, "ali_1", "Ali", "ممد! بالاخره معبد رو پیدا کردیم!");
        });
        steps.put(250, () -> say(mamad, "mamad_1", "Mamad", "آره! فقط امیدوارم توش چیزی برای خوردن پیدا بشه!"));

        // ----- Scene 2: entering the temple -----
        steps.put(380, () -> { walk(ali, -0.8, 24, 0.9); walk(mamad, 0.8, 24.5, 0.8); });
        steps.put(470, () -> sfx(SoundEvents.AMBIENT_CAVE, ali.position(), 4.0F));
        steps.put(500, () -> sfx(SoundEvents.AMBIENT_CAVE, mamad.position(), 4.0F));
        steps.put(520, () -> {
            faceTo(mamad, ali.position());
            say(mamad, "mamad_2", "Mamad", "ع... علی! من یه صدایی شنیدم!");
        });
        steps.put(600, () -> {
            faceTo(ali, mamad.position());
            say(ali, "ali_2", "Ali", "نترس ممد. فقط باد بود. بیا بریم.");
        });

        // ----- Scene 3: the treasure -----
        steps.put(680, () -> { walk(ali, 0, 26.6, 0.9); walk(mamad, 1.7, 26.0, 0.9); });
        steps.put(790, () -> {
            faceTo(ali, p(0, 28));
            faceTo(mamad, p(0, 28));
            level.blockEvent(new BlockPos(o.getX(), o.getY(), o.getZ() + 28), Blocks.CHEST, 1, 1);
            sfx(SoundEvents.CHEST_OPEN, p(0, 28), 2.0F);
        });
        steps.put(820, () -> say(mamad, "mamad_3", "Mamad", "اگه طلا پیدا کردیم، نصفش مال منه!"));
        steps.put(910, () -> say(ali, "ali_3", "Ali", "باشه ممد. نصف طلاها مال تو... به شرطی که نصف خطرها هم مال تو باشه!"));
        steps.put(1000, () -> player.displayClientMessage(
                new TextComponent("-- End of trial version (scenes 1-3). Zombie / chase / ending: next version --"), false));

        FilmState.startNanos = System.nanoTime();
        FilmState.running = true;
        active = true;
    }

    private void stop() {
        if (ali != null) ali.discard();
        if (mamad != null) mamad.discard();
        ali = null; mamad = null;
        if (player != null) player.removeEffect(MobEffects.INVISIBILITY);
        active = false;
        FilmState.running = false;
    }
}
