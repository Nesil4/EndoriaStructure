package net.nesil.endoriastructure;

import com.mojang.logging.LogUtils;
import com.mojang.brigadier.Command;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;

import org.slf4j.Logger;

@Mod(Endoriastructure.MODID)
public class Endoriastructure {

    public static final String MODID = "endoriastructure";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation SACRIFICIAL_TABLE =
            new ResourceLocation(
                    "dungeons_and_combat",
                    "sacrificial_table"
            );

    public Endoriastructure() {

        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                Config.SPEC
        );

        ModMenus.MENUS.register(
                FMLJavaModLoadingContext.get().getModEventBus()
        );

        MinecraftForge.EVENT_BUS.register(this);

        LOGGER.info("EndoriaStructure initialized!");
    }

    // Generate the altar near the first player entering the Overworld.
    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (player.level().dimension() != Level.OVERWORLD) {
            return;
        }

        if (!Config.GENERATE_ALTAR.get()) {
            return;
        }

        ServerLevel overworld = player.server.overworld();
        WorldAltarData data = WorldAltarData.get(overworld);

        if (data.isGenerated()) {
            return;
        }

        LOGGER.info(
                "Searching for an altar location near player {}...",
                player.getGameProfile().getName()
        );

        if (AltarStructureGenerator.generate(
                overworld,
                player.blockPosition()
        )) {

            LOGGER.info(
                    "Endoria altar generated near player {}.",
                    player.getGameProfile().getName()
            );

            player.sendSystemMessage(
                    Component.literal(
                            "An Endoria Altar has appeared nearby."
                    )
            );
        }
    }

    /*
     * Sacrificial Tables can be mined normally.
     * Their position is no longer protected or tied to world progression.
     */

    // Protect every Sacrificial Table from explosions.
    @SubscribeEvent
    public void onExplosionDetonate(ExplosionEvent.Detonate event) {

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        event.getAffectedBlocks().removeIf(position -> {

            ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(
                    level.getBlockState(position).getBlock()
            );

            return SACRIFICIAL_TABLE.equals(blockId);
        });
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {

        event.getDispatcher().register(
                Commands.literal("endoriastructure")
                        .requires(source -> source.hasPermission(2))
                        .then(
                                Commands.literal("mode")
                                        .executes(context -> {

                                            ServerLevel overworld =
                                                    context.getSource()
                                                            .getServer()
                                                            .overworld();

                                            AltarMode mode =
                                                    WorldAltarData.get(overworld)
                                                            .getAltarMode();

                                            context.getSource().sendSuccess(
                                                    () -> Component.literal(
                                                            "Current altar mode: "
                                                                    + mode.getDisplayName()
                                                    ),
                                                    false
                                            );

                                            return Command.SINGLE_SUCCESS;
                                        })
                                        .then(
                                                Commands.literal("light")
                                                        .executes(context ->
                                                                setAltarMode(
                                                                        context.getSource()
                                                                                .getServer()
                                                                                .overworld(),
                                                                        AltarMode.LIGHT,
                                                                        context.getSource()
                                                                )
                                                        )
                                        )
                                        .then(
                                                Commands.literal("darkness")
                                                        .executes(context ->
                                                                setAltarMode(
                                                                        context.getSource()
                                                                                .getServer()
                                                                                .overworld(),
                                                                        AltarMode.DARKNESS,
                                                                        context.getSource()
                                                                )
                                                        )
                                        )
                        )
        );
    }

    private int setAltarMode(
            ServerLevel overworld,
            AltarMode mode,
            net.minecraft.commands.CommandSourceStack source
    ) {

        WorldAltarData data = WorldAltarData.get(overworld);
        data.setAltarMode(mode);

        source.sendSuccess(
                () -> Component.literal(
                        "Altar mode has been changed to: "
                                + mode.getDisplayName()
                ),
                true
        );

        LOGGER.info(
                "Altar mode changed to {} by {}",
                mode,
                source.getTextName()
        );

        return Command.SINGLE_SUCCESS;
    }
}