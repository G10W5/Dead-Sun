package com.example.zombieoutbreak.awareness;

import com.example.zombieoutbreak.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.zombie.Zombie;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class SoundTrackingHandler {

    private static final int MAX_MARKERS_PER_LEVEL = 256;
    private static final Map<ServerLevel, List<SoundMarker>> SOUND_MAP = new WeakHashMap<>();

    public static void addSound(ServerLevel level, BlockPos pos, float strength) {
        if (!ModConfig.isSoundTrackingValue()) return;

        List<SoundMarker> markers = SOUND_MAP.computeIfAbsent(level, k -> new ArrayList<>());

        for (SoundMarker m : markers) {
            if (m.pos.distSqr(pos) < 9) {
                m.strength = Math.min(m.strength + strength * 0.5f, 150);
                m.age = 0;
                return;
            }
        }

        if (markers.size() >= MAX_MARKERS_PER_LEVEL) {
            markers.remove(0);
        }
        markers.add(new SoundMarker(pos, strength));
    }

    public static BlockPos findNearestSound(ServerLevel level, BlockPos source, int range) {
        List<SoundMarker> markers = SOUND_MAP.get(level);
        if (markers == null || markers.isEmpty()) return null;

        BlockPos best = null;
        double bestDist = (double) range * range;

        for (SoundMarker m : markers) {
            double dist = m.pos.distSqr(source);
            if (dist < bestDist) {
                bestDist = dist;
                best = m.pos;
            }
        }

        return best;
    }

    public static void tickZombie(ServerLevel level, Zombie zombie) {
        if (!ModConfig.isSoundTrackingValue()) return;
        if (zombie.getTarget() != null) return;
        if (zombie.tickCount % 20 != 0) return;

        List<SoundMarker> markers = SOUND_MAP.get(level);
        if (markers == null || markers.isEmpty()) return;

        int range = ModConfig.getSoundHearRangeValue();
        BlockPos sound = findNearestSound(level, zombie.blockPosition(), range);
        if (sound != null) {
            zombie.getNavigation().moveTo(sound.getX() + 0.5, sound.getY(), sound.getZ() + 0.5, 0.8);
        }
    }

    public static List<SoundMarker> getMarkers(ServerLevel level) {
        return SOUND_MAP.getOrDefault(level, List.of());
    }

    public static void tick(ServerLevel level) {
        List<SoundMarker> markers = SOUND_MAP.get(level);
        if (markers == null || markers.isEmpty()) return;

        int decayTicks = ModConfig.getSoundDecayTimeValue();
        Iterator<SoundMarker> it = markers.iterator();
        while (it.hasNext()) {
            SoundMarker m = it.next();
            m.age++;
            if (m.age > decayTicks) {
                it.remove();
            }
        }
    }

    public static class SoundMarker {
        public final BlockPos pos;
        public float strength;
        public int age;

        public SoundMarker(BlockPos pos, float strength) {
            this.pos = pos;
            this.strength = strength;
            this.age = 0;
        }
    }
}
