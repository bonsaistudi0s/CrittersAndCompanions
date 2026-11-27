package io.github.bonsaistudi0s.crittersandcompanions.common.handler;

import io.github.bonsaistudi0s.crittersandcompanions.common.registry.CACTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.bonsaistudi0s.crittersandcompanions.common.mixin.NaturalSpawnerAccessor;

// extra spawning pass for lush caves
// (vanilla basically never spawned anything because of the height and shared ambient mob cap with bats)
public class LushCaveSpawnHandler {

    private static final int SPAWN_INTERVAL = 40;
    private static final int MAX_ENTITIES_PER_PLAYER = 8;
    private static final double MIN_SPAWN_DISTANCE = 16.0;
    private static final double MAX_SPAWN_DISTANCE = 48.0;
    private static final int MAX_VERTICAL_OFFSET = 24;
    private static final int MAX_POSITION_ATTEMPTS = 12;
    private static final int GROUP_MEMBER_RADIUS = 2;

    private static int tickCount = 0;
    private static final List<Weighted<MobSpawnSettings.SpawnerData>> spawnerData = new ArrayList<>();
    private static final Set<EntityType<?>> entityTypeSet = new HashSet<>();
    private static WeightedList<MobSpawnSettings.SpawnerData> spawnList = WeightedList.of();

    @Nullable
    private static WeightedList<MobSpawnSettings.SpawnerData> potentialSpawnsOverride = null;

    public static void addSpawnerData(MobSpawnSettings.SpawnerData data, int weight) {
        spawnerData.add(new Weighted<>(data, weight));
        entityTypeSet.add(data.type());
        spawnList = WeightedList.of(spawnerData);
    }

    // used by NaturalSpawnerMixin
    @Nullable
    public static WeightedList<MobSpawnSettings.SpawnerData> getPotentialSpawnsOverride() {
        return potentialSpawnsOverride;
    }

    public static void tick(MinecraftServer server) {
        if (++tickCount % SPAWN_INTERVAL != 0 || spawnerData.isEmpty()) {
            return;
        }

        for (var level : server.getAllLevels()) {
            if (!level.getGameRules().get(GameRules.SPAWN_MOBS) || !level.tickRateManager().runsNormally()) {
                continue;
            }

            for (var player : level.players()) {
                if (!player.isSpectator()) {
                    trySpawnNearPlayer(level, player);
                }
            }
        }
    }

    private static void trySpawnNearPlayer(ServerLevel level, ServerPlayer player) {
        var searchBox = AABB.ofSize(player.position(), MAX_SPAWN_DISTANCE * 2, MAX_SPAWN_DISTANCE * 2, MAX_SPAWN_DISTANCE * 2);
        var existingCount = level.getEntitiesOfClass(
                Mob.class,
                searchBox,
                entity -> entityTypeSet.contains(entity.getType()) && !entity.isPersistenceRequired() && !entity.requiresCustomPersistence()
        ).size();

        if (existingCount >= MAX_ENTITIES_PER_PLAYER) {
            return;
        }

        var random = level.getRandom();
        var anchorPos = findCandidate(level, player.blockPosition(), random);
        if (anchorPos == null) {
            return;
        }

        // use hooked potential spawns list for compatibility with other mods
        var selected = getPotentialSpawns(level, anchorPos).getRandom(random).orElse(null);
        if (selected == null) {
            return;
        }

        var groupSize = Math.min(
                Mth.randomBetweenInclusive(random, selected.minCount(), selected.maxCount()),
                MAX_ENTITIES_PER_PLAYER - existingCount
        );
        SpawnGroupData groupData = null;
        for (var i = 0; i < groupSize; i++) {
            var spawnPos = (i == 0) ? anchorPos : findGroupMemberPosition(level, anchorPos, random);
            if (spawnPos == null || !isValidSpawnPosition(level, spawnPos, selected)) {
                continue;
            }

            groupData = spawnEntity(level, selected.type(), spawnPos, random, groupData);
        }
    }

    private static WeightedList<MobSpawnSettings.SpawnerData> getPotentialSpawns(ServerLevel level, BlockPos pos) {
        potentialSpawnsOverride = spawnList;
        try {
            return NaturalSpawnerAccessor.invokeMobsAt(level, level.structureManager(), level.getChunkSource().getGenerator(), MobCategory.AMBIENT, pos, null);
        } finally {
            potentialSpawnsOverride = null;
        }
    }

    @Nullable
    private static BlockPos findCandidate(ServerLevel level, BlockPos playerPos, RandomSource random) {
        for (var i = 0; i < MAX_POSITION_ATTEMPTS; i++) {
            var angle = random.nextDouble() * Math.PI * 2;
            var distance = Mth.lerp(random.nextDouble(), MIN_SPAWN_DISTANCE, MAX_SPAWN_DISTANCE);
            var dy = random.nextInt(MAX_VERTICAL_OFFSET * 2 + 1) - MAX_VERTICAL_OFFSET;
            var candidate = playerPos.offset(Mth.floor(Math.cos(angle) * distance), dy, Mth.floor(Math.sin(angle) * distance));

            if (!level.isLoaded(candidate)) {
                continue;
            }

            if (!level.getBiome(candidate).is(CACTags.IS_LUSH)) {
                continue;
            }

            candidate = findGround(level, candidate);
            if (isUndergroundLushCave(level, candidate)) {
                return candidate;
            }
        }

        return null;
    }

    @Nullable
    private static BlockPos findGroupMemberPosition(ServerLevel level, BlockPos anchor, RandomSource random) {
        for (var i = 0; i < MAX_POSITION_ATTEMPTS; i++) {
            var dx = random.nextInt(GROUP_MEMBER_RADIUS * 2 + 1) - GROUP_MEMBER_RADIUS;
            var dy = random.nextInt(GROUP_MEMBER_RADIUS * 2 + 1) - GROUP_MEMBER_RADIUS;
            var dz = random.nextInt(GROUP_MEMBER_RADIUS * 2 + 1) - GROUP_MEMBER_RADIUS;
            var offset = anchor.offset(dx, dy, dz);
            if (!level.isLoaded(offset)) {
                continue;
            }

            var candidate = findGround(level, offset);

            if (isUndergroundLushCave(level, candidate)) {
                return candidate;
            }
        }

        return null;
    }

    private static BlockPos findGround(ServerLevel level, BlockPos candidate) {
        while (candidate.getY() > level.getMinY() && level.getBlockState(candidate).getCollisionShape(level, candidate).isEmpty() && level.getFluidState(candidate).isEmpty()) {
            candidate = candidate.below();
        }

        if (level.getFluidState(candidate).isEmpty()) {
            candidate = candidate.above();
        }

        return candidate;
    }

    // mirrors isRightDistanceToPlayerAndSpawnPoint and isValidSpawnPostitionForType from NaturalSpawner
    private static boolean isValidSpawnPosition(ServerLevel level, BlockPos pos, MobSpawnSettings.SpawnerData data) {
        var type = data.type();
        var center = Vec3.atBottomCenterOf(pos);

        var nearestPlayer = level.getNearestPlayer(center.x, center.y, center.z, -1.0, false);
        if (nearestPlayer == null || nearestPlayer.distanceToSqr(center) <= MIN_SPAWN_DISTANCE * MIN_SPAWN_DISTANCE) {
            return false;
        }

        var respawnData = level.getRespawnData();
        if (respawnData.dimension() == level.dimension() && respawnData.pos().closerToCenterThan(center, MIN_SPAWN_DISTANCE)) {
            return false;
        }

        if (!level.getWorldBorder().isWithinBounds(pos) || !level.canSpawnEntitiesInChunk(new ChunkPos(pos)) || !isUndergroundLushCave(level, pos)) {
            return false;
        }

        if (type.getCategory() == MobCategory.MISC
                || !type.canSummon()
                || getPotentialSpawns(level, pos).unwrap().stream().noneMatch(entry -> entry.value().type() == type)) {
            return false;
        }

        return SpawnPlacements.isSpawnPositionOk(type, level, pos)
                && SpawnPlacements.checkSpawnRules(type, level, EntitySpawnReason.NATURAL, pos, level.getRandom())
                && level.noCollision(type.getSpawnAABB(center.x, center.y, center.z));
    }

    private static boolean isUndergroundLushCave(ServerLevel level, BlockPos pos) {
        return level.getBiome(pos).is(CACTags.IS_LUSH) && level.getBrightness(LightLayer.SKY, pos) == 0;
    }

    @Nullable
    private static SpawnGroupData spawnEntity(ServerLevel level, EntityType<?> type, BlockPos pos, RandomSource random, @Nullable SpawnGroupData groupData) {
        if (!(type.create(level, EntitySpawnReason.NATURAL) instanceof Mob mob)) {
            return groupData;
        }

        mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360f, 0f);

        var nearestPlayer = level.getNearestPlayer(mob, -1.0);
        var distanceSqr = nearestPlayer != null ? nearestPlayer.distanceToSqr(mob) : Double.MAX_VALUE;

        if (!NaturalSpawnerAccessor.invokeIsValidPositionForMob(level, mob, distanceSqr)) {
            mob.discard();
            return groupData;
        }

        groupData = mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.NATURAL, groupData);
        level.addFreshEntityWithPassengers(mob);
        return groupData;
    }
}
