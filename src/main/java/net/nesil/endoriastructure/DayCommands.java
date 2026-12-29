
package net.nesil.endoriastructure;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "endoriastructure",
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class DayCommands {

    private DayCommands() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {

        event.getDispatcher().register(
                Commands.literal("endoriastructure")
                        .requires(source -> source.hasPermission(2))
                        .then(
                                Commands.literal("day")
                                        .then(
                                                Commands.literal("add")
                                                        .then(
                                                                Commands.argument(
                                                                        "days",
                                                                        IntegerArgumentType.integer(1, 1000000)
                                                                ).executes(context -> {

                                                                    int days = IntegerArgumentType.getInteger(
                                                                            context,
                                                                            "days"
                                                                    );

                                                                    ServerLevel level =
                                                                            context.getSource().getLevel();

                                                                    WorldAltarData data =
                                                                            WorldAltarData.get(level);

                                                                    data.addProgressDays(days);

                                                                    context.getSource().sendSuccess(
                                                                            () -> Component.literal(
                                                                                    "EndoriaStructure: Added "
                                                                                            + days
                                                                                            + " progression days. Total: "
                                                                                            + data.getProgressDays()
                                                                                            + ". Current mob level range: "
                                                                                            + data.getMinimumMobLevel()
                                                                                            + " - "
                                                                                            + data.getCurrentDailyMaximumMobLevel()
                                                                            ),
                                                                            true
                                                                    );

                                                                    return days;
                                                                })
                                                        )
                                        )
                                        .then(
                                                Commands.literal("info")
                                                        .executes(context -> {

                                                            WorldAltarData data =
                                                                    WorldAltarData.get(
                                                                            context.getSource().getLevel()
                                                                    );

                                                            context.getSource().sendSuccess(
                                                                    () -> Component.literal(
                                                                            "Stage: "
                                                                                    + data.getStage()
                                                                                    + " | Progress days: "
                                                                                    + data.getProgressDays()
                                                                                    + " | Mob levels: "
                                                                                    + data.getMinimumMobLevel()
                                                                                    + " - "
                                                                                    + data.getCurrentDailyMaximumMobLevel()
                                                                    ),
                                                                    false
                                                            );

                                                            return 1;
                                                        })
                                        )
                        )
        );
    }
}
