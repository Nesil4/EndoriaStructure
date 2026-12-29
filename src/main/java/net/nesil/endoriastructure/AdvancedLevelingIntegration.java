
package net.nesil.endoriastructure;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.concurrent.ThreadLocalRandom;

@Mod.EventBusSubscriber(
        modid = "endoriastructure",
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class AdvancedLevelingIntegration {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String ASSIGNED_KEY =
            "endoriastructure_level_assigned";

    private static final String AML_LEVEL_KEY = "LEVEL";

    private static final String AML_EVENTS_CLASS =
            "daripher.autoleveling.event.MobsLevelingEvents";

    private AdvancedLevelingIntegration() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityJoin(EntityJoinLevelEvent event) {

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }

        // Advanced Mob Leveling is optional.
        if (!ModList.get().isLoaded("autoleveling")) {
            return;
        }

        // Do not assign a level more than once.
        if (mob.getPersistentData().getBoolean(ASSIGNED_KEY)) {
            return;
        }

        assignMobLevel(mob, level);
    }

    private static void assignMobLevel(
            Mob mob,
            ServerLevel level
    ) {
        try {
            WorldAltarData data = WorldAltarData.get(level);

            if (!data.isGenerated()) {
                return;
            }

            int minimumLevel = data.getMinimumMobLevel();

            int maximumLevel = data.getCurrentDailyMaximumMobLevel();

            maximumLevel = Math.max(minimumLevel, maximumLevel);

            int selectedLevel = ThreadLocalRandom.current().nextInt(
                    minimumLevel,
                    maximumLevel + 1
            );

            /*
             * AML stores the internal level as displayed level - 1.
             * Level 1 = internal value 0.
             * Level 11 = internal value 10.
             */
            mob.getPersistentData().putInt(
                    AML_LEVEL_KEY,
                    selectedLevel - 1
            );

            /*
             * Apply AML attribute bonuses after assigning the level.
             */
            Class<?> eventsClass = Class.forName(AML_EVENTS_CLASS);

            Method applyAttributeBonuses = eventsClass.getMethod(
                    "applyAttributeBonuses",
                    LivingEntity.class
            );

            applyAttributeBonuses.invoke(null, mob);

            mob.getPersistentData().putBoolean(
                    ASSIGNED_KEY,
                    true
            );

            LOGGER.info(
                    "[EndoriaStructure] Assigned AML level {} to {}. Stage: {}, allowed range: {}-{}.",
                    selectedLevel,
                    mob.getType(),
                    data.getStage(),
                    minimumLevel,
                    maximumLevel
            );

        } catch (Exception exception) {
            LOGGER.error(
                    "[EndoriaStructure] Failed to assign AML level to mob {}.",
                    mob.getType(),
                    exception
            );
        }
    }
}
