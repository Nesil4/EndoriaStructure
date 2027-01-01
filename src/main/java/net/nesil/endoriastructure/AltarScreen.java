
package net.nesil.endoriastructure;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public class AltarScreen extends AbstractContainerScreen<AltarMenu> {

    private boolean confirmationOpen = false;

    private Button sacrificeButton;
    private Button confirmButton;
    private Button cancelButton;

    public AltarScreen(
            AltarMenu menu,
            Inventory inventory,
            Component title
    ) {
        super(menu, inventory, title);

        this.imageWidth = 256;
        this.imageHeight = 190;
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.leftPos + this.imageWidth / 2;

        if (menu.getInitialMode() == AltarMode.NONE) {

            Button lightButton = Button.builder(
                            Component.literal("LIGHT"),
                            button -> choosePath(0)
                    )
                    .bounds(
                            centerX - 105,
                            this.topPos + 115,
                            100,
                            24
                    )
                    .tooltip(Tooltip.create(createLightTooltip()))
                    .build();

            Button darknessButton = Button.builder(
                            Component.literal("DARKNESS"),
                            button -> choosePath(1)
                    )
                    .bounds(
                            centerX + 5,
                            this.topPos + 115,
                            100,
                            24
                    )
                    .tooltip(Tooltip.create(createDarknessTooltip()))
                    .build();

            addRenderableWidget(lightButton);
            addRenderableWidget(darknessButton);

        } else {

            sacrificeButton = Button.builder(
                            Component.literal("SACRIFICE"),
                            button -> openConfirmation()
                    )
                    .bounds(
                            centerX - 60,
                            this.topPos + 145,
                            120,
                            22
                    )
                    .tooltip(Tooltip.create(
                            Component.literal(
                                    "Offer an item accepted by the current Stage."
                            )
                    ))
                    .build();

            confirmButton = Button.builder(
                            Component.literal("CONFIRM"),
                            button -> confirmSacrifice()
                    )
                    .bounds(
                            centerX - 105,
                            this.topPos + 145,
                            100,
                            22
                    )
                    .build();

            cancelButton = Button.builder(
                            Component.literal("CANCEL"),
                            button -> closeConfirmation()
                    )
                    .bounds(
                            centerX + 5,
                            this.topPos + 145,
                            100,
                            22
                    )
                    .build();

            confirmButton.visible = false;
            cancelButton.visible = false;

            addRenderableWidget(sacrificeButton);
            addRenderableWidget(confirmButton);
            addRenderableWidget(cancelButton);
        }
    }

    private Component createLightTooltip() {

        return Component.literal("LIGHT - Path of Light\n")
                .withStyle(ChatFormatting.GOLD)

                .append(Component.literal(
                        "\nA world shaped by light.\n"
                ).withStyle(ChatFormatting.YELLOW))

                .append(Component.literal(
                        "Classic gameplay experience.\n\n"
                ).withStyle(ChatFormatting.WHITE))

                .append(Component.literal(
                        "Health multiplier: "
                ).withStyle(ChatFormatting.GRAY))

                .append(Component.literal(
                        "x" + formatMultiplier(
                                Config.LIGHT_HEALTH_MULTIPLIER.get()
                        ) + "\n"
                ).withStyle(ChatFormatting.GREEN))

                .append(Component.literal(
                        "Attack damage multiplier: "
                ).withStyle(ChatFormatting.GRAY))

                .append(Component.literal(
                        "x" + formatMultiplier(
                                Config.LIGHT_ATTACK_DAMAGE_MULTIPLIER.get()
                        ) + "\n\n"
                ).withStyle(ChatFormatting.GREEN))

                .append(Component.literal(
                        "Your choice applies to the whole world."
                ).withStyle(ChatFormatting.GRAY));
    }

    private Component createDarknessTooltip() {

        return Component.literal("DARKNESS - Path of Darkness\n")
                .withStyle(ChatFormatting.DARK_PURPLE)

                .append(Component.literal(
                        "\nA world without mercy.\n"
                ).withStyle(ChatFormatting.RED))

                .append(Component.literal(
                        "Stronger and deadlier creatures.\n\n"
                ).withStyle(ChatFormatting.LIGHT_PURPLE))

                .append(Component.literal(
                        "Health multiplier: "
                ).withStyle(ChatFormatting.GRAY))

                .append(Component.literal(
                        "x" + formatMultiplier(
                                Config.DARKNESS_HEALTH_MULTIPLIER.get()
                        ) + "\n"
                ).withStyle(ChatFormatting.RED))

                .append(Component.literal(
                        "Attack damage multiplier: "
                ).withStyle(ChatFormatting.GRAY))

                .append(Component.literal(
                        "x" + formatMultiplier(
                                Config.DARKNESS_ATTACK_DAMAGE_MULTIPLIER.get()
                        ) + "\n\n"
                ).withStyle(ChatFormatting.RED))

                .append(Component.literal(
                        "Your choice applies to the whole world."
                ).withStyle(ChatFormatting.GRAY));
    }

    private String formatMultiplier(double value) {

        double truncated = Math.floor(value * 10.0) / 10.0;

        return String.format(
                Locale.ROOT,
                "%.1f",
                truncated
        );
    }

    private void choosePath(int buttonId) {

        if (minecraft == null || minecraft.gameMode == null) {
            return;
        }

        minecraft.gameMode.handleInventoryButtonClick(
                menu.containerId,
                buttonId
        );

        minecraft.player.closeContainer();
    }

    private void openConfirmation() {

        confirmationOpen = true;

        sacrificeButton.visible = false;
        confirmButton.visible = true;
        cancelButton.visible = true;
    }

    private void closeConfirmation() {

        confirmationOpen = false;

        sacrificeButton.visible = true;
        confirmButton.visible = false;
        cancelButton.visible = false;
    }

    private void confirmSacrifice() {

        if (minecraft == null || minecraft.gameMode == null) {
            return;
        }

        minecraft.gameMode.handleInventoryButtonClick(
                menu.containerId,
                3
        );

        closeConfirmation();
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        // Custom background is drawn in render().
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        // All labels are drawn in render().
    }

    @Override
    public void render(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {

        renderBackground(graphics);

        int centerX = this.leftPos + this.imageWidth / 2;
        int top = this.topPos;

        graphics.fill(
                this.leftPos,
                top,
                this.leftPos + this.imageWidth,
                top + this.imageHeight,
                0xEE17131F
        );

        graphics.renderOutline(
                this.leftPos,
                top,
                this.imageWidth,
                this.imageHeight,
                0xFFB49A65
        );

        graphics.drawCenteredString(
                font,
                "ENDORIA ALTAR",
                centerX,
                top + 12,
                0xFFE6D5A8
        );

        if (menu.getInitialMode() == AltarMode.NONE) {

            graphics.drawCenteredString(
                    font,
                    "Choose your path",
                    centerX,
                    top + 65,
                    0xFFFFFFFF
            );

            graphics.drawCenteredString(
                    font,
                    "Your choice affects the entire world",
                    centerX,
                    top + 85,
                    0xFFAAAAAA
            );

        } else {

            int modeColor =
                    menu.getInitialMode() == AltarMode.LIGHT
                            ? 0xFFFFD76A
                            : 0xFFB58BFF;

            graphics.drawString(
                    font,
                    "Path: " + menu.getInitialMode().getDisplayName(),
                    this.leftPos + 12,
                    top + 38,
                    modeColor,
                    false
            );

            graphics.drawString(
                    font,
                    "Stage: " + menu.getStage(),
                    this.leftPos + 12,
                    top + 55,
                    0xFFFFFFFF,
                    false
            );

            graphics.drawString(
                    font,
                    "Mob levels: "
                            + menu.getMinimumMobLevel()
                            + " - "
                            + menu.getMaximumMobLevel(),
                    this.leftPos + 12,
                    top + 71,
                    0xFFAAAAAA,
                    false
            );

            graphics.drawString(
                    font,
                    "Offerings: "
                            + menu.getSacrificesInCurrentStage()
                            + " / "
                            + menu.getRequiredSacrifices(),
                    this.leftPos + 12,
                    top + 87,
                    0xFFE6D5A8,
                    false
            );

            if (confirmationOpen) {

                graphics.fill(
                        this.leftPos + 12,
                        top + 105,
                        this.leftPos + this.imageWidth - 12,
                        top + 137,
                        0xFF302638
                );

                graphics.drawCenteredString(
                        font,
                        "Are you sure you want to sacrifice?",
                        centerX,
                        top + 108,
                        0xFFFFFFFF
                );

                ItemStack offering = menu.findAvailableOffering();

                String itemText = offering.isEmpty()
                        ? "No valid offering found!"
                        : "Item: " + offering.getHoverName().getString();

                graphics.drawCenteredString(
                        font,
                        itemText,
                        centerX,
                        top + 123,
                        offering.isEmpty()
                                ? 0xFFFF5555
                                : 0xFFFFD76A
                );

            } else {

                graphics.drawCenteredString(
                        font,
                        "The altar demands this offering:",
                        centerX,
                        top + 101,
                        0xFFAAAAAA
                );

                ItemStack preview = menu.getOfferingPreview();

                if (!preview.isEmpty()) {

                    int itemX = centerX - 8;
                    int itemY = top + 116;

                    graphics.renderItem(
                            preview,
                            itemX,
                            itemY
                    );

                    if (mouseX >= itemX
                            && mouseX < itemX + 16
                            && mouseY >= itemY
                            && mouseY < itemY + 16) {

                        graphics.renderTooltip(
                                font,
                                preview,
                                mouseX,
                                mouseY
                        );
                    }

                } else {

                    graphics.drawCenteredString(
                            font,
                            "No offering configured for this Stage.",
                            centerX,
                            top + 120,
                            0xFFFF5555
                    );
                }
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);

        renderTooltip(graphics, mouseX, mouseY);
    }
}
