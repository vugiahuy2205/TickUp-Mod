package ts;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

public class TickMod implements ClientModInitializer {
	/** Day/night speed: 3x means vanilla's 1 tick plus 2 extra each tick */
	private static final int EXTRA = 2;
	private volatile boolean fast = false;

	@Override
	public void onInitializeClient() {
		KeyMapping up = KeyMappingHelper.registerKeyMapping(new KeyMapping("Day/night 3x speed",
				InputConstants.Type.KEYBOARD, InputConstants.KEY_UP, KeyMapping.Category.MISC));
		KeyMapping down = KeyMappingHelper.registerKeyMapping(new KeyMapping("Day/night normal speed",
				InputConstants.Type.KEYBOARD, InputConstants.KEY_DOWN, KeyMapping.Category.MISC));

		// runs on the singleplayer world; the server's own command permissions mean no cheats needed
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (fast) server.getCommands().performPrefixedCommand(
					server.createCommandSourceStack().withSuppressedOutput(), "time add " + EXTRA);
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (up.consumeClick()) set(client, true);
			while (down.consumeClick()) set(client, false);
		});
	}

	private void set(net.minecraft.client.Minecraft client, boolean on) {
		if (client.player == null) return;
		if (client.getSingleplayerServer() == null) {
			client.player.displayClientMessage(Component.literal("Day/night speed only works in singleplayer"), true);
			return;
		}
		fast = on;
		client.player.displayClientMessage(Component.literal("Day/night cycle: " + (on ? "3x" : "normal")), true);
	}
}
