
package net.nesil.endoriastructure;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class WorldAltarData extends SavedData {

    private static final String DATA_NAME = "endoriastructure_altar";

    private boolean generated = false;
    private BlockPos altarPosition = BlockPos.ZERO;

    private AltarMode altarMode = AltarMode.NONE;

    private int stage = 0;
    private int sacrificesInCurrentStage = 0;

    private int progressDays = 0;

    private long lastObservedWorldDay = Long.MIN_VALUE;

    private boolean initialTeleportDone = false;

    public WorldAltarData() {
    }

    public static WorldAltarData load(CompoundTag tag) {
        WorldAltarData data = new WorldAltarData();

        data.generated = tag.getBoolean("Generated");

        if (tag.contains("AltarX")) {
            data.altarPosition = new BlockPos(
                    tag.getInt("AltarX"),
                    tag.getInt("AltarY"),
                    tag.getInt("AltarZ")
            );
        }

        if (tag.contains("AltarMode")) {
            try {
                data.altarMode = AltarMode.valueOf(
                        tag.getString("AltarMode")
                );
            } catch (IllegalArgumentException ignored) {
                data.altarMode = AltarMode.NONE;
            }
        }

        data.stage = Math.max(0, tag.getInt("Stage"));

        data.sacrificesInCurrentStage = Math.max(
                0,
                tag.getInt("SacrificesInCurrentStage")
        );

        data.progressDays = Math.max(
                0,
                tag.getInt("ProgressDays")
        );

        if (tag.contains("LastObservedWorldDay")) {
            data.lastObservedWorldDay =
                    tag.getLong("LastObservedWorldDay");
        }

        data.initialTeleportDone = tag.getBoolean("InitialTeleportDone");

        return data;
    }

    public static WorldAltarData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();

        return overworld.getDataStorage().computeIfAbsent(
                WorldAltarData::load,
                WorldAltarData::new,
                DATA_NAME
        );
    }

    public boolean isGenerated() {
        return generated;
    }

    public BlockPos getAltarPosition() {
        return altarPosition;
    }

    public void setGenerated(BlockPos position) {
        this.generated = true;
        this.altarPosition = position.immutable();
        setDirty();
    }

    public AltarMode getAltarMode() {
        return altarMode;
    }

    public void setAltarMode(AltarMode mode) {
        if (mode == null || mode == AltarMode.NONE) {
            return;
        }

        this.altarMode = mode;
        setDirty();
    }

    public int getStage() {
        return stage;
    }

    public int getSacrificesInCurrentStage() {
        return sacrificesInCurrentStage;
    }

    public int getProgressDays() {
        return progressDays;
    }

    public long getLastObservedWorldDay() {
        return lastObservedWorldDay;
    }

    /**
     * Synchronizes progression with the Overworld day counter.
     * Only forward movement of the world day is counted.
     */
    public void observeWorldDay(long currentWorldDay) {

        if (lastObservedWorldDay == Long.MIN_VALUE) {
            lastObservedWorldDay = currentWorldDay;
            setDirty();
            return;
        }

        if (currentWorldDay <= lastObservedWorldDay) {
            return;
        }

        long elapsedDays = currentWorldDay - lastObservedWorldDay;

        long updated = (long) progressDays + elapsedDays;

        progressDays = (int) Math.min(
                updated,
                Integer.MAX_VALUE
        );

        lastObservedWorldDay = currentWorldDay;

        setDirty();
    }

    /**
     * Manually adds progression days through the command.
     */
    public void addProgressDays(int days) {
        if (days <= 0) {
            return;
        }

        long updated = (long) progressDays + days;

        progressDays = (int) Math.min(
                updated,
                Integer.MAX_VALUE
        );

        setDirty();
    }

    public boolean isInitialTeleportDone() {
        return initialTeleportDone;
    }

    public void setInitialTeleportDone() {
        this.initialTeleportDone = true;
        setDirty();
    }

    /**
     * Records one accepted sacrifice.
     *
     * @return true if the sacrifice advanced the world to a new Stage.
     */
    public boolean recordSacrifice() {
        sacrificesInCurrentStage++;

        int requiredSacrifices = Config.SACRIFICES_PER_STAGE.get();

        if (sacrificesInCurrentStage >= requiredSacrifices) {
            stage++;
            sacrificesInCurrentStage = 0;

            // Every new Stage starts its own daily progression.
            progressDays = 0;

            setDirty();
            return true;
        }

        setDirty();
        return false;
    }

    public int getMinimumMobLevel() {
        long level = (long) Config.STARTING_LEVEL.get()
                + (long) stage * Config.LEVELS_PER_STAGE.get();

        return (int) Math.min(level, Integer.MAX_VALUE);
    }

    public int getMaximumMobLevel() {
        long level = (long) getMinimumMobLevel()
                + Config.LEVELS_PER_STAGE.get() - 1L;

        return (int) Math.min(level, Integer.MAX_VALUE);
    }

    /**
     * Calculates the current maximum level available to new mobs.
     * Fractional daily progression is accumulated and rounded down.
     */
    public int getCurrentDailyMaximumMobLevel() {

        double dailyProgress =
                progressDays * Config.LEVELS_PER_DAY.get();

        long additionalLevels = (long) Math.floor(dailyProgress);

        long level = (long) getMinimumMobLevel()
                + additionalLevels;

        return (int) Math.min(
                Math.min(level, getMaximumMobLevel()),
                Integer.MAX_VALUE
        );
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("Generated", generated);

        tag.putInt("AltarX", altarPosition.getX());
        tag.putInt("AltarY", altarPosition.getY());
        tag.putInt("AltarZ", altarPosition.getZ());

        tag.putString("AltarMode", altarMode.name());

        tag.putInt("Stage", stage);

        tag.putInt(
                "SacrificesInCurrentStage",
                sacrificesInCurrentStage
        );

        tag.putInt("ProgressDays", progressDays);

        if (lastObservedWorldDay != Long.MIN_VALUE) {
            tag.putLong(
                    "LastObservedWorldDay",
                    lastObservedWorldDay
            );
        }

        tag.putBoolean("InitialTeleportDone", initialTeleportDone);

        return tag;
    }
}
