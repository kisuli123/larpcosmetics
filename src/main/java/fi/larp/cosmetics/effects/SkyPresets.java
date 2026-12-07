package fi.larp.cosmetics.effects;

import fi.larp.cosmetics.CosmeticConfig;
import net.minecraft.client.render.state.SkyRenderState;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Personal sky presets (only you see your own sky). Colors keep vanilla day/night brightness. */
public final class SkyPresets {
	private record Preset(int sky, int sunrise, float stars) {
	}

	private static final Map<String, Preset> PRESETS = new LinkedHashMap<>();

	static {
		PRESETS.put("sunset", new Preset(0xF08A5D, 0xFF5E78, -1f));
		PRESETS.put("neon", new Preset(0xB400FF, 0x00FFD5, 0.8f));
		PRESETS.put("ice", new Preset(0x7FE7FF, 0xFFFFFF, -1f));
		PRESETS.put("blood", new Preset(0xB01020, 0xFF2030, -1f));
		PRESETS.put("galaxy", new Preset(0x2A0F5C, 0xC070FF, 1.0f));
	}

	/** "off" first, then every preset. Used by the menu button. */
	public static final List<String> IDS;

	static {
		java.util.ArrayList<String> ids = new java.util.ArrayList<>();
		ids.add("off");
		ids.addAll(PRESETS.keySet());
		IDS = List.copyOf(ids);
	}

	private SkyPresets() {
	}

	/** Called at the end of SkyRendering.updateRenderState. */
	public static void apply(SkyRenderState state) {
		Preset p = PRESETS.get(CosmeticConfig.INSTANCE.sky);
		if (p == null || state.skybox == null) {
			return;
		}
		String skybox = state.skybox.name();
		if (skybox.equals("END") || skybox.equals("NONE")) {
			return; // overworld-style skies only
		}
		int orig = state.skyColor;
		int max = Math.max((orig >> 16) & 255, Math.max((orig >> 8) & 255, orig & 255));
		float scale = Math.min(1.0F, max / 255.0F); // follows the vanilla day/night brightness
		int r = (int) (((p.sky >> 16) & 255) * scale);
		int g = (int) (((p.sky >> 8) & 255) * scale);
		int b = (int) ((p.sky & 255) * scale);
		state.skyColor = 0xFF000000 | (r << 16) | (g << 8) | b;

		if ((state.sunriseAndSunsetColor >>> 24) != 0) { // keep its alpha (glow strength)
			state.sunriseAndSunsetColor = (state.sunriseAndSunsetColor & 0xFF000000) | (p.sunrise & 0xFFFFFF);
		}
		if (p.stars >= 0) {
			state.starBrightness = Math.max(state.starBrightness, p.stars);
		}
	}
}
