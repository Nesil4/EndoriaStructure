
package net.nesil.endoriastructure;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import net.minecraftforge.registries.ForgeRegistries;

public final class AltarStructureGenerator {

    private static final int SIZE = 9;
    private static final int RADIUS = SIZE / 2;

    private AltarStructureGenerator() {
    }

    public static boolean generate(
            ServerLevel level,
            BlockPos playerPosition
    ) {
        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }

        WorldAltarData data = WorldAltarData.get(level);

        if (data.isGenerated()) {
            return true;
        }

        BlockPos altarPosition = findSuitablePosition(
                level,
                playerPosition
        );

        if (altarPosition == null) {
            Endoriastructure.LOGGER.warn(
                    "Could not find a suitable location for the Endoria altar near {}.",
                    playerPosition
            );
            return false;
        }

        buildAltar(level, altarPosition);

        // Do not change the world spawn and do not teleport the player.
        data.setGenerated(altarPosition);

        Endoriastructure.LOGGER.info(
                "Endoria altar generated at {} near player {}.",
                altarPosition,
                playerPosition
        );

        return true;
    }

    private static BlockPos findSuitablePosition(
            ServerLevel level,
            BlockPos playerPosition
    ) {
        // Keep the altar close to the player.
        int preferredDistance = 8;
        int maxSearch = 12;

        for (int distanceOffset = 0;
             distanceOffset <= maxSearch;
             distanceOffset++) {

            int[] distances = distanceOffset == 0
                    ? new int[]{preferredDistance}
                    : new int[]{
                    preferredDistance + distanceOffset,
                    preferredDistance - distanceOffset
            };

            for (int distance : distances) {
                if (distance < 6) {
                    continue;
                }

                for (int angle = 0; angle < 360; angle += 15) {
                    double radians = Math.toRadians(angle);

                    int x = playerPosition.getX()
                            + (int) Math.round(Math.cos(radians) * distance);

                    int z = playerPosition.getZ()
                            + (int) Math.round(Math.sin(radians) * distance);

                    int surfaceY = level.getHeight(
                            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            x,
                            z
                    );

                    BlockPos candidate = new BlockPos(x, surfaceY, z);

                    if (isSuitable(level, candidate)) {
                        return candidate;
                    }
                }
            }
        }

        return null;
    }

    private static boolean isSuitable(
            ServerLevel level,
            BlockPos center
    ) {
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {

                int worldX = center.getX() + x;
                int worldZ = center.getZ() + z;

                int y = level.getHeight(
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        worldX,
                        worldZ
                );

                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);

                BlockState ground = level.getBlockState(
                        new BlockPos(worldX, y - 1, worldZ)
                );

                if (!ground.blocksMotion()
                        || ground.is(Blocks.WATER)
                        || ground.is(Blocks.LAVA)) {
                    return false;
                }

                if (y < level.getMinBuildHeight() + 5
                        || y + 8 >= level.getMaxBuildHeight()) {
                    return false;
                }
            }
        }

        return maxY - minY <= 8;
    }

    private static void buildAltar(
            ServerLevel level,
            BlockPos center
    ) {
        int baseY = center.getY() - 1;

        Block sacrificialTable = ForgeRegistries.BLOCKS.getValue(
                new ResourceLocation(
                        "dungeons_and_combat",
                        "sacrificial_table"
                )
        );

        if (sacrificialTable == null || sacrificialTable == Blocks.AIR) {
            sacrificialTable = Blocks.END_PORTAL_FRAME;

            Endoriastructure.LOGGER.warn(
                    "Sacrificial Table not found. Using End Portal Frame as fallback."
            );
        }

        // Clear and level the 9x9 area.
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {

                int worldX = center.getX() + x;
                int worldZ = center.getZ() + z;

                int surfaceY = level.getHeight(
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        worldX,
                        worldZ
                );

                BlockPos floorPos = new BlockPos(worldX, baseY, worldZ);

                // Fill gaps below the platform.
                for (int y = surfaceY - 1; y < baseY; y++) {
                    level.setBlock(
                            new BlockPos(worldX, y, worldZ),
                            Blocks.DIRT.defaultBlockState(),
                            Block.UPDATE_ALL
                    );
                }

                // Clear terrain above the platform.
                for (int y = baseY + 1; y <= surfaceY + 6; y++) {
                    level.setBlock(
                            new BlockPos(worldX, y, worldZ),
                            Blocks.AIR.defaultBlockState(),
                            Block.UPDATE_ALL
                    );
                }

                boolean darkSide = x < 0;

                BlockState floor;

                if (Math.abs(x) == RADIUS || Math.abs(z) == RADIUS) {
                    floor = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
                } else if (darkSide) {
                    floor = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
                } else {
                    floor = Blocks.QUARTZ_BRICKS.defaultBlockState();
                }

                if (x == 0 || z == 0) {
                    floor = Blocks.POLISHED_ANDESITE.defaultBlockState();
                }

                level.setBlock(
                        floorPos,
                        floor,
                        Block.UPDATE_ALL
                );
            }
        }

        // Central sacrificial table.
        level.setBlock(
                center,
                sacrificialTable.defaultBlockState(),
                Block.UPDATE_ALL
        );

        // Decorative corner pillars.
        for (int x : new int[]{-4, 4}) {
            for (int z : new int[]{-4, 4}) {

                BlockPos pillar = new BlockPos(
                        center.getX() + x,
                        center.getY(),
                        center.getZ() + z
                );

                BlockState pillarBlock = x < 0
                        ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
                        : Blocks.QUARTZ_PILLAR.defaultBlockState();

                for (int y = 0; y < 3; y++) {
                    level.setBlock(
                            pillar.above(y),
                            pillarBlock,
                            Block.UPDATE_ALL
                    );
                }

                level.setBlock(
                        pillar.above(3),
                        x < 0
                                ? Blocks.SOUL_LANTERN.defaultBlockState()
                                : Blocks.LANTERN.defaultBlockState(),
                        Block.UPDATE_ALL
                );
            }
        }

        // Light and dark decorative accents.
        level.setBlock(
                center.offset(-2, 0, 0),
                Blocks.SOUL_CAMPFIRE.defaultBlockState(),
                Block.UPDATE_ALL
        );

        level.setBlock(
                center.offset(2, 0, 0),
                Blocks.CAMPFIRE.defaultBlockState(),
                Block.UPDATE_ALL
        );
    }
}
