
package net.nesil.endoriastructure;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(
                    ForgeRegistries.MENU_TYPES,
                    Endoriastructure.MODID
            );

    public static final RegistryObject<MenuType<AltarMenu>> ALTAR_MENU =
            MENUS.register(
                    "altar_menu",
                    () -> IForgeMenuType.create(
                            (id, inventory, data) ->
                                    new AltarMenu(id, inventory, data)
                    )
            );

    private ModMenus() {
    }
}
