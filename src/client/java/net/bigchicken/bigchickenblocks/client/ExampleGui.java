package net.bigchicken.bigchickenblocks.client;

import net.bigchickenlibrary.modules.gui.BigChickenScreen;
import net.bigchickenlibrary.modules.gui.components.Button;
import net.bigchickenlibrary.modules.gui.components.Label;
import net.minecraft.network.chat.Component;

/** A small example of a screen built with BigChickenLibrary. */
public class ExampleGui extends BigChickenScreen {
    private int clicks = 0;

    public ExampleGui() {
        super(Component.literal("BigChickenBlocks Example"));
    }

    @Override
    protected void init() {
        super.init();
        // init() is also called on resize, so avoid duplicate widgets.
        clear();
        int x = (width - 160) / 2;
        int y = (height - 70) / 2;
        add(new Label(x, y, "BigChickenBlocks Example GUI"));
        add(new Button(x, y + 18, 160, 20, "Clicks: " + clicks, button -> {
            clicks++;
            button.setText("Clicks: " + clicks);
        }));
        add(new Button(x, y + 43, 160, 20, "Close", button -> onClose()));
    }
}
