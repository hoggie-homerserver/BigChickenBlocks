package net.bigchicken.bigchickenblocks.client;

import net.bigchickenlibrary.modules.gui.BigChickenScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** A settings-style screen using BigChickenLibrary and Minecraft widgets. */
public class ExampleGui extends BigChickenScreen {
    private int clicks = 0;

    public ExampleGui() {
        super(Component.literal("BigChickenBlocks Example"));
        // Let Minecraft draw its normal screen background instead of the library overlay.
        setBackgroundColor(0x00000000);
    }

    @Override
    protected void init() {
        super.init();
        int x = (width - 200) / 2;
        int y = height / 2 - 20;

        addRenderableWidget(Button.builder(Component.literal("Clicks: " + clicks), button -> {
            clicks++;
            button.setMessage(Component.literal("Clicks: " + clicks));
        }).bounds(x, y, 200, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
            .bounds(x, y + 24, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 45, 0xFFFFFFFF);
    }
}
