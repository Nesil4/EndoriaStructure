
package net.nesil.endoriastructure;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(
        modid = Endoriastructure.MODID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class AltarBlockInteraction {

    private static final ResourceLocation SACRIFICIAL_TABLE =
            new ResourceLocation(
                    "dungeons_and_combat",
                    "sacrificial_table"
            );

    private AltarBlockInteraction() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(
            PlayerInteractEvent.RightClickBlock event
    ) {
        if (event.getLevel().isClientSide()) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        WorldAltarData data = WorldAltarData.get(level);

        if (!data.isGenerated()) {
            return;
        }

        if (!data.getAltarPosition().equals(event.getPos())) {
            return;
        }

        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(
                level.getBlockState(event.getPos()).getBlock()
        );

        // GUI is currently available only for the Sacrificial Table.
        if (!SACRIFICIAL_TABLE.equals(blockId)) {
            return;
        }

        NetworkHooks.openScreen(
                player,
                new SimpleMenuProvider(
                        (id, inventory, menuPlayer) ->
                                new AltarMenu(
                                        id,
                                        inventory,
                                        event.getPos(),
                                        data.getAltarMode()
                                ),
                        Component.literal("Endoria Altar")
                ),
                buffer -> {
                    buffer.writeBlockPos(event.getPos());
                    buffer.writeEnum(data.getAltarMode());
                }
        );

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}
