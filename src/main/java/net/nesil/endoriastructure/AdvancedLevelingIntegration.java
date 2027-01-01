
package net.nesil.endoriastructure;

import com.mojang.logging.LogUtils;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Mod.EventBusSubscriber(
        modid = Endoriastructure.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class AdvancedLevelingIntegration {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String ASSIGNED_KEY =
            "endoriastructure_level_assigned";

    private static final String AML_LEVEL_KEY = "LEVEL";

    private static final String AML_EVENTS_CLASS =
            "daripher.autoleveling.event.MobsLevelingEvents";

    private static final UUID HEALTH_UUID =
            UUID.fromString("c14a1c7e-6f25-4b9e-9e10-000000000001");

    private static final UUID DAMAGE_UUID =
            UUID.fromString("c14a1c7e-6f25-4b9e-9e10-000000000002");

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

        if (!ModList.get().isLoaded("autoleveling")) {
            return;
        }

        WorldAltarData data = WorldAltarData.get(level);

        if (!data.isGenerated()) {
            return;
        }

        // Assign AML level only once.
        if (!mob.getPersistentData().getBoolean(ASSIGNED_KEY)) {
            assignMobLevel(mob, data);
        }

        if (!mob.getPersistentData().getBoolean(ASSIGNED_KEY)) {
            return;
        }

        int mobLevel =
                mob.getPersistentData().getInt(AML_LEVEL_KEY) + 1;

        applyScaling(
                mob,
                mobLevel,
                data.getAltarMode()
        );
    }

    private static void assignMobLevel(
            Mob mob,
            WorldAltarData data
    ) {

        try {

            int minimumLevel = data.getMinimumMobLevel();

            int maximumLevel = Math.max(
                    minimumLevel,
                    data.getCurrentDailyMaximumMobLevel()
            );

            int selectedLevel = ThreadLocalRandom.current().nextInt(
                    minimumLevel,
                    maximumLevel + 1
            );

            // AML uses displayed level - 1 internally.
            mob.getPersistentData().putInt(
                    AML_LEVEL_KEY,
                    selectedLevel - 1
            );

            // Initialize AML level data. Attribute increments in AML JSON
            // should be set to zero.
            Class<?> eventsClass = Class.forName(AML_EVENTS_CLASS);

            Method method = eventsClass.getMethod(
                    "applyAttributeBonuses",
                    LivingEntity.class
            );

            method.invoke(null, mob);

            mob.getPersistentData().putBoolean(
                    ASSIGNED_KEY,
                    true
            );

            LOGGER.info(
                    "[EndoriaStructure] Assigned level {} to {}.",
                    selectedLevel,
                    mob.getType()
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "[EndoriaStructure] Failed to assign AML level to {}.",
                    mob.getType(),
                    exception
            );
        }
    }

    private static void applyScaling(
            Mob mob,
            int mobLevel,
            AltarMode mode
    ) {

        double levelFactor = Math.max(0, mobLevel - 1);

        // Base level scaling.
        double healthLevelMultiplier =
                1.0 + levelFactor * Config.BASE_HEALTH_SCALING.get();

        double damageLevelMultiplier =
                1.0 + levelFactor * Config.BASE_DAMAGE_SCALING.get();

        // Path multipliers.
        double modeHealthMultiplier = 1.0;
        double modeDamageMultiplier = 1.0;

        if (mode == AltarMode.LIGHT) {

            modeHealthMultiplier =
                    Config.LIGHT_HEALTH_MULTIPLIER.get();

            modeDamageMultiplier =
                    Config.LIGHT_ATTACK_DAMAGE_MULTIPLIER.get();

        } else if (mode == AltarMode.DARKNESS) {

            modeHealthMultiplier =
                    Config.DARKNESS_HEALTH_MULTIPLIER.get();

            modeDamageMultiplier =
                    Config.DARKNESS_ATTACK_DAMAGE_MULTIPLIER.get();
        }

        double finalHealthMultiplier =
                healthLevelMultiplier * modeHealthMultiplier;

        double finalDamageMultiplier =
                damageLevelMultiplier * modeDamageMultiplier;

        applyHealthMultiplier(
                mob,
                finalHealthMultiplier
        );

        applyAttributeMultiplier(
                mob.getAttribute(Attributes.ATTACK_DAMAGE),
                DAMAGE_UUID,
                "EndoriaStructure damage scaling",
                finalDamageMultiplier
        );
    }

    private static void applyHealthMultiplier(
            LivingEntity entity,
            double multiplier
    ) {

        AttributeInstance attribute =
                entity.getAttribute(Attributes.MAX_HEALTH);

        if (attribute == null) {
            return;
        }

        double oldMaxHealth = attribute.getValue();
        double oldHealth = entity.getHealth();

        double healthRatio = oldMaxHealth > 0
                ? oldHealth / oldMaxHealth
                : 1.0;

        attribute.removeModifier(HEALTH_UUID);

        if (multiplier != 1.0) {

            attribute.addPermanentModifier(
                    new AttributeModifier(
                            HEALTH_UUID,
                            "EndoriaStructure health scaling",
                            multiplier - 1.0,
                            AttributeModifier.Operation.MULTIPLY_TOTAL
                    )
            );
        }

        double newMaxHealth = attribute.getValue();

        entity.setHealth(
                (float) Math.max(
                        0.0,
                        Math.min(
                                newMaxHealth,
                                newMaxHealth * healthRatio
                        )
                )
        );
    }

    private static void applyAttributeMultiplier(
            AttributeInstance attribute,
            UUID uuid,
            String name,
            double multiplier
    ) {

        if (attribute == null) {
            return;
        }

        attribute.removeModifier(uuid);

        if (multiplier == 1.0) {
            return;
        }

        attribute.addPermanentModifier(
                new AttributeModifier(
                        uuid,
                        name,
                        multiplier - 1.0,
                        AttributeModifier.Operation.MULTIPLY_TOTAL
                )
        );
    }
}
