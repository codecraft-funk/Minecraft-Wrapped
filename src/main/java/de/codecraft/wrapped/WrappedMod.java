package de.codecraft.wrapped;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class WrappedMod implements ClientModInitializer {
	static final String MOD_ID = "minecraftwrapped";

	private static final KeyMapping TASTE = new KeyMapping(
			"key.minecraftwrapped.open", InputConstants.KEY_J, KeyMapping.Category.MISC);

	@Override
	public void onInitializeClient() {
		KeyMappingHelper.registerKeyMapping(TASTE);
		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
	}

	private void onTick(Minecraft mc) {
		while (TASTE.consumeClick()) {
			if (mc.player != null && mc.gui.screen() == null) {
				mc.gui.setScreen(new WrappedScreen());
			}
		}
	}
}
