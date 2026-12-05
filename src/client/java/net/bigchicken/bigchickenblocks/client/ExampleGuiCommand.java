package net.bigchicken.bigchickenblocks.client;

import net.bigchickenlibrary.modules.gui.BigChickenScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/** Opens the screen after chat has closed, on the next client tick. */
public final class ExampleGuiCommand {
    private static boolean openRequested;

    private ExampleGuiCommand() {}

    public static void initialize() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("bigchickenblocks")
                .then(ClientCommandManager.literal("example")
                    .executes(context -> {
                        openRequested = true;
                        return 1;
                    }))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openRequested) {
                openRequested = false;
                BigChickenScreen.open(new ExampleGui());
            }
        });
    }
}
