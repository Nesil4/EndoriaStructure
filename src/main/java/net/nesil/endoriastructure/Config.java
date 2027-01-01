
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
            BUILDER.comment("Additional mob levels available per Minecraft day.")
                    .defineInRange("levelsPerDay", 1.0, 0.0, 1000.0);

    // Base mob scaling

    public static final ForgeConfigSpec.DoubleValue BASE_HEALTH_SCALING =
            BUILDER.comment("Base health scaling per level. 0.01 = +1% per level.")
                    .defineInRange("baseHealthScaling", 0.0202, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue BASE_DAMAGE_SCALING =
            BUILDER.comment("Base attack damage scaling per level. 0.01 = +1% per level.")
                    .defineInRange("baseDamageScaling", 0.01, 0.0, 100.0);

    // Light and Darkness multipliers

    public static final ForgeConfigSpec.DoubleValue LIGHT_HEALTH_MULTIPLIER;

    public static final ForgeConfigSpec.DoubleValue LIGHT_ATTACK_DAMAGE_MULTIPLIER;

    public static final ForgeConfigSpec.DoubleValue DARKNESS_HEALTH_MULTIPLIER;

    public static final ForgeConfigSpec.DoubleValue DARKNESS_ATTACK_DAMAGE_MULTIPLIER;

    static {

        BUILDER.push("Light");

        LIGHT_HEALTH_MULTIPLIER =
                BUILDER.comment("Final health multiplier in Light mode.")
                        .defineInRange(
                                "healthMultiplier",
                                1.0,
                                0.0,
                                100.0
                        );

        LIGHT_ATTACK_DAMAGE_MULTIPLIER =
                BUILDER.comment("Final attack damage multiplier in Light mode.")
                        .defineInRange(
                                "attackDamageMultiplier",
                                1.0,
                                0.0,
                                100.0
                        );

        BUILDER.pop();

        BUILDER.push("Darkness");

        DARKNESS_HEALTH_MULTIPLIER =
                BUILDER.comment("Final health multiplier in Darkness mode.")
                        .defineInRange(
                                "healthMultiplier",
                                1.6667,
                                0.0,
                                100.0
                        );

        DARKNESS_ATTACK_DAMAGE_MULTIPLIER =
                BUILDER.comment("Final attack damage multiplier in Darkness mode.")
                        .defineInRange(
                                "attackDamageMultiplier",
                                1.5,
                                0.0,
                                100.0
                        );

        BUILDER.pop();
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private Config() {
    }
}
