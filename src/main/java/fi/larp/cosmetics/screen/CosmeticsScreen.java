package fi.larp.cosmetics.screen;

import fi.larp.cosmetics.CosmeticConfig;
import fi.larp.cosmetics.Variants;
import fi.larp.cosmetics.effects.KillEffects;
import fi.larp.cosmetics.effects.SkyPresets;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Menu opened with K. Left column: show/hide. Right column: pick the style. */
public class CosmeticsScreen extends Screen {
	private final Screen parent;

	public CosmeticsScreen(Screen parent) {
		super(Text.literal("LarpCosmetics"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		CosmeticConfig c = CosmeticConfig.INSTANCE;
		int w = 150;
		int gap = 4;
		int xl = this.width / 2 - w - gap / 2;
		int xr = this.width / 2 + gap / 2;
		int step = 24;
		int y = Math.max(34, this.height / 2 - 110);

		button(xl, y, w, () -> onOff("Cape", c.showCape), () -> c.showCape = !c.showCape);
		button(xr, y, w, () -> style("Cape", c.selfCape), () -> c.selfCape = Variants.cycle(Variants.CAPES, c.selfCape));
		y += step;
		button(xl, y, w, () -> onOff("Hat", c.showHat), () -> c.showHat = !c.showHat);
		button(xr, y, w, () -> style("Hat", c.selfHat), () -> c.selfHat = Variants.cycle(Variants.HATS, c.selfHat));
		y += step;
		button(xl, y, w, () -> onOff("Wings", c.showWings), () -> c.showWings = !c.showWings);
		button(xr, y, w, () -> style("Wings", c.selfWings), () -> c.selfWings = Variants.cycle(Variants.WINGS, c.selfWings));
		y += step;
		button(xl, y, w, () -> onOff("Aura", c.showAura), () -> c.showAura = !c.showAura);
		button(xr, y, w, () -> style("Aura", c.selfAura), () -> c.selfAura = Variants.cycle(Variants.AURAS, c.selfAura));
		y += step;
		button(xl, y, w, () -> onOff("Knife", c.showKnife), () -> c.showKnife = !c.showKnife);
		button(xr, y, w, () -> style("Knife", c.selfKnife), () -> c.selfKnife = Variants.cycle(Variants.KNIVES, c.selfKnife));
		y += step;
		button(xl, y, w, () -> Text.literal("Knife finish: " + c.selfKnifeFinish),
				() -> c.selfKnifeFinish = nextPlain(Variants.FINISHES, c.selfKnifeFinish));
		button(xr, y, w, () -> onOff("Kill effects", c.killEffects), () -> c.killEffects = !c.killEffects);
		y += step;

		List<String> effects = new ArrayList<>(KillEffects.IDS);
		effects.add("none");
		button(xl, y, w, () -> Text.literal("My kill effect: " + c.selfKillEffect),
				() -> c.selfKillEffect = nextPlain(effects, c.selfKillEffect));
		button(xr, y, w, () -> Text.literal("Sky: " + c.sky), () -> c.sky = nextPlain(SkyPresets.IDS, c.sky));
		y += step + 6;

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> this.close())
				.dimensions(this.width / 2 - 75, y, 150, 20).build());
	}

	private void button(int x, int y, int w, Supplier<Text> label, Runnable action) {
		this.addDrawableChild(ButtonWidget.builder(label.get(), b -> {
			action.run();
			b.setMessage(label.get());
			CosmeticConfig.save();
		}).dimensions(x, y, w, 20).build());
	}

	private static Text onOff(String name, boolean on) {
		return Text.literal(name + ": " + (on ? "ON" : "OFF"));
	}

	private static Text style(String name, String value) {
		return Text.literal(name + " style: " + value);
	}

	private static String nextPlain(List<String> options, String current) {
		int i = options.indexOf(current);
		return options.get((i + 1) % options.size());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 12, 0xFFFFFFFF);
		context.drawCenteredTextWithShadow(this.textRenderer,
				Text.literal("Inspect knife: G (rebindable)"), this.width / 2, 24, 0xFFAAAAAA);
	}

	@Override
	public void close() {
		CosmeticConfig.save();
		this.client.setScreen(parent);
	}
}
