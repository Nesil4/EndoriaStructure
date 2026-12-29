
package net.nesil.endoriastructure;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {

    private static final ForgeConfigSpec.Builder BUILDER =
            new ForgeConfigSpec.Builder();

    // Altar generation
    public static final ForgeConfigSpec.IntValue ALTAR_DISTANCE =
            BUILDER.comment("Preferred distance from the original world spawn.")
                    .defineInRange("altarDistance", 30, 10, 100);

    public static final ForgeConfigSpec.IntValue MAX_SEARCH_DISTANCE =
            BUILDER.comment("Maximum search distance around the preferred altar position.")
                    .defineInRange("maxSearchDistance", 20, 0, 100);

    public static final ForgeConfigSpec.BooleanValue GENERATE_ALTAR =
            BUILDER.comment("Whether the altar should generate automatically.")
                    .define("generateAltar", true);

    // Stage progression
    public static final ForgeConfigSpec.IntValue STARTING_LEVEL =
            BUILDER.comment("Starting mob level at Stage 0.")
                    .defineInRange("startingLevel", 1, 1, 1000000);

    public static final ForgeConfigSpec.IntValue LEVELS_PER_STAGE =
            BUILDER.comment("Number of mob levels in each Stage.")
                    .defineInRange("levelsPerStage", 10, 1, 1000000);

    public static final ForgeConfigSpec.IntValue SACRIFICES_PER_STAGE =
            BUILDER.comment("Number of sacrifices required to advance to the next Stage.")
                    .defineInRange("sacrificesPerStage", 1, 1, 1000000);

    // Daily progression
    public static final ForgeConfigSpec.DoubleValue LEVELS_PER_DAY =
            BUILDER.comment(
                    "How many additional mob levels become available per Minecraft day."
            ).defineInRange("levelsPerDay", 1.0, 0.0, 1000.0);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}
