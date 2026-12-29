
package net.nesil.endoriastructure.client;

import net.nesil.endoriastructure.AltarScreen;
import net.nesil.endoriastructure.Endoriastructure;
import net.nesil.endoriastructure.ModMenus;

import net.minecraft.client.gui.screens.MenuScreens;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
        modid = Endoriastructure.MODID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ClientModEvents {

    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                MenuScreens.register(
                        ModMenus.ALTAR_MENU.get(),
                        AltarScreen::new
                )
        );
    }
}
