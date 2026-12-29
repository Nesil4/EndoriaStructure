
package net.nesil.endoriastructure;

import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "endoriastructure",
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class WorldDayProgression {

    private WorldDayProgression() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {

        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        ServerLevel overworld = event.getServer().overworld();

        if (overworld == null) {
            return;
        }

        WorldAltarData data = WorldAltarData.get(overworld);

        if (!data.isGenerated()) {
            return;
        }

        long currentWorldDay = Math.floorDiv(
                overworld.getDayTime(),
                24000L
        );

        data.observeWorldDay(currentWorldDay);
    }
}
