package com.example.zombieoutbreak.awareness;

import com.example.zombieoutbreak.config.ModConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

public class FlankingHandler {

    public static void tick(ServerLevel level) {
        if (!ModConfig.isCoordinatedFlankingValue()) return;

        int interval = Math.max(1, ModConfig.getFlankingUpdateIntervalValue());
        if (level.getGameTime() % interval != 0) return;

        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) return;

        int range = ModConfig.getFlankingRangeValue();
        int minGroupSize = ModConfig.getFlankingMinGroupSizeValue();

        for (ServerPlayer player : players) {
            if (player.isSpectator() || player.isCreative()) continue;

            AABB box = new AABB(
                    player.getX() - range, player.getY() - 16, player.getZ() - range,
                    player.getX() + range, player.getY() + 32, player.getZ() + range
            );

            List<Zombie> attackers = level.getEntitiesOfClass(Zombie.class, box,
                    e -> e.isAlive() && e.getTarget() == player);

            if (attackers.size() < minGroupSize) continue;

            attackers.sort(Comparator.comparing(z -> z.getUUID().toString()));
            applyFlankAssignments(attackers, player);
        }
    }

    private static void applyFlankAssignments(List<Zombie> attackers, ServerPlayer target) {
        int count = attackers.size();
        double flankRadius = ModConfig.getFlankingRadiusValue();
        double engageDistance = ModConfig.getFlankingEngageDistanceValue();
        double navSpeed = ModConfig.getFlankingNavSpeedValue();

        Vec3 targetPos = target.position();

        for (int i = 0; i < count; i++) {
            Zombie zombie = attackers.get(i);

            if (zombie.isNoGravity()) continue;

            double heightDiff = target.getY() - zombie.getY();
            if (heightDiff > 1.5) continue;

            if (!zombie.hasLineOfSight(target)
                    && (zombie.getNavigation().isDone()
                    || zombie.getNavigation().getPath() == null
                    || !zombie.getNavigation().getPath().canReach())) {
                continue;
            }

            double dx = zombie.getX() - targetPos.x;
            double dz = zombie.getZ() - targetPos.z;
            double distToTarget = Math.sqrt(dx * dx + dz * dz);
            if (distToTarget <= engageDistance) continue;

            double angle = (2 * Math.PI * i) / count;
            double flankX = targetPos.x + Math.cos(angle) * flankRadius;
            double flankZ = targetPos.z + Math.sin(angle) * flankRadius;
            double flankY = zombie.getY();

            zombie.getNavigation().moveTo(flankX, flankY, flankZ, navSpeed);
        }
    }
}
