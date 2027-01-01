package net.nesil.endoriastructure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public class AltarMenu extends AbstractContainerMenu {

    private static final ResourceLocation SACRIFICIAL_TABLE =
            new ResourceLocation(
                    "dungeons_and_combat",
                    "sacrificial_table"
            );

    private final BlockPos altarPosition;
    private final AltarMode initialMode;
    private final Inventory playerInventory;
    private final SimpleContainerData altarData;

    private static final int DATA_STAGE = 0;
    private static final int DATA_MIN_LEVEL = 1;
    private static final int DATA_MAX_LEVEL = 2;
    private static final int DATA_SACRIFICES = 3;
    private static final int DATA_REQUIRED = 4;

    public AltarMenu(
            int id,
            Inventory inventory,
            FriendlyByteBuf data
    ) {
        this(
                id,
                inventory,
                data.readBlockPos(),
                data.readEnum(AltarMode.class)
        );
    }

    public AltarMenu(
            int id,
            Inventory inventory,
            BlockPos altarPosition,
            AltarMode mode
    ) {
        super(ModMenus.ALTAR_MENU.get(), id);

        this.altarPosition = altarPosition.immutable();
        this.initialMode = mode;
        this.playerInventory = inventory;
        this.altarData = new SimpleContainerData(5);

        if (!inventory.player.level().isClientSide
                && inventory.player.level() instanceof ServerLevel level) {
            updateAltarData(WorldAltarData.get(level));
        }

        addDataSlots(altarData);
    }

    private boolean isSacrificialTable(ServerLevel level) {

        ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(
                level.getBlockState(altarPosition).getBlock()
        );

        return SACRIFICIAL_TABLE.equals(blockId);
    }

    private void updateAltarData(WorldAltarData data) {

        altarData.set(DATA_STAGE, data.getStage());
        altarData.set(DATA_MIN_LEVEL, data.getMinimumMobLevel());
        altarData.set(DATA_MAX_LEVEL, data.getMaximumMobLevel());

        altarData.set(
                DATA_SACRIFICES,
                data.getSacrificesInCurrentStage()
        );

        altarData.set(
                DATA_REQUIRED,
                Config.SACRIFICES_PER_STAGE.get()
        );
    }

    public AltarMode getInitialMode() {
        return initialMode;
    }

    public BlockPos getAltarPosition() {
        return altarPosition;
    }

    public int getStage() {
        return altarData.get(DATA_STAGE);
    }

    public int getMinimumMobLevel() {
        return altarData.get(DATA_MIN_LEVEL);
    }

    public int getMaximumMobLevel() {
        return altarData.get(DATA_MAX_LEVEL);
    }

    public int getSacrificesInCurrentStage() {
        return altarData.get(DATA_SACRIFICES);
    }

    public int getRequiredSacrifices() {
        return altarData.get(DATA_REQUIRED);
    }

    private TagKey<Item> getOfferingTag(int stage) {

        String tagName;

        if (stage <= 10) {
            int tagStage = Math.max(1, stage);
            tagName = "stage_" + tagStage + "_offerings";
        } else {
            tagName = "endgame_offerings";
        }

        return TagKey.create(
                Registries.ITEM,
                new ResourceLocation(
                        Endoriastructure.MODID,
                        tagName
                )
        );
    }

    public String getOfferingTagName() {
        return getOfferingTag(getStage()).location().toString();
    }

    /**
     * Finds the first item belonging to the current Stage tag.
     * Used only as a visual example in the GUI.
     */
    public ItemStack getOfferingPreview() {

        TagKey<Item> requiredTag = getOfferingTag(getStage());

        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (item.builtInRegistryHolder().is(requiredTag)) {
                return new ItemStack(item);
            }
        }

        return ItemStack.EMPTY;
    }

    /**
     * Finds an actual offering in the player's inventory.
     */
    public ItemStack findAvailableOffering() {

        TagKey<Item> requiredTag = getOfferingTag(getStage());

        for (ItemStack stack : playerInventory.items) {
            if (!stack.isEmpty() && stack.is(requiredTag)) {
                return stack;
            }
        }

        for (ItemStack stack : playerInventory.offhand) {
            if (!stack.isEmpty() && stack.is(requiredTag)) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {

        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }

        // The player must still be interacting with a Sacrificial Table.
        if (!isSacrificialTable(level)) {
            return false;
        }

        WorldAltarData data = WorldAltarData.get(level);

        // Choose Light or Darkness.
        if (buttonId == 0 || buttonId == 1) {

            if (data.getAltarMode() != AltarMode.NONE) {
                player.sendSystemMessage(
                        Component.literal(
                                "The altar path has already been chosen: "
                                        + data.getAltarMode().getDisplayName()
                        )
                );

                return false;
            }

            AltarMode selectedMode = buttonId == 0
                    ? AltarMode.LIGHT
                    : AltarMode.DARKNESS;

            data.setAltarMode(selectedMode);

            player.sendSystemMessage(
                    Component.literal(
                            "You have chosen the path of "
                                    + selectedMode.getDisplayName() + "!"
                    )
            );

            Endoriastructure.LOGGER.info(
                    "Altar path selected: {} by {}",
                    selectedMode,
                    player.getName().getString()
            );

            return true;
        }

        // Confirm sacrifice.
        if (buttonId == 3) {

            if (data.getAltarMode() == AltarMode.NONE) {
                player.sendSystemMessage(
                        Component.literal(
                                "Choose Light or Darkness first!"
                        )
                );

                return false;
            }

            TagKey<Item> requiredTag = getOfferingTag(data.getStage());
            ItemStack offering = findAvailableOffering();

            if (offering.isEmpty() || !offering.is(requiredTag)) {
                player.sendSystemMessage(
                        Component.literal(
                                "You do not have the required offering."
                        )
                );

                return false;
            }

            Component itemName = offering.getHoverName();

            // Consume exactly one item.
            offering.shrink(1);
            player.getInventory().setChanged();

            boolean stageAdvanced = data.recordSacrifice();

            updateAltarData(data);

            player.sendSystemMessage(
                    Component.literal(
                            "Sacrificed: " + itemName.getString()
                    )
            );

            if (stageAdvanced) {
                player.sendSystemMessage(
                        Component.literal(
                                "The altar has advanced to Stage "
                                        + data.getStage() + "!"
                        )
                );
            } else {
                player.sendSystemMessage(
                        Component.literal(
                                "Sacrifice accepted! Progress: "
                                        + data.getSacrificesInCurrentStage()
                                        + "/"
                                        + Config.SACRIFICES_PER_STAGE.get()
                        )
                );
            }

            Endoriastructure.LOGGER.info(
                    "Player {} sacrificed {}. Current Stage: {}",
                    player.getName().getString(),
                    itemName.getString(),
                    data.getStage()
            );

            return true;
        }

        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {

        if (!player.isAlive()) {
            return false;
        }

        if (player.distanceToSqr(
                altarPosition.getX() + 0.5D,
                altarPosition.getY() + 0.5D,
                altarPosition.getZ() + 0.5D
        ) > 64.0D) {
            return false;
        }

        if (player.level() instanceof ServerLevel level) {
            return isSacrificialTable(level);
        }

        return true;
    }
}