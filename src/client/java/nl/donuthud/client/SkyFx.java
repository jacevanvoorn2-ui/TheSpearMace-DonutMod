package nl.donuthud.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * "Custom sky": an animated gradient / stars / aurora layer drawn on the top of the screen,
 * behind the HUD. It is a screen overlay (not a replacement of the world's sky).
 */
public final class SkyFx {
	private SkyFx() {
	}

	public static final String[] NAMES = {"Off", "Sunset", "Nebula", "Toxic", "Ice", "Blood Moon", "Aurora", "Starfield"};

	public static void render(GuiGraphicsExtractor g, int w, int h, long now) {
		int preset = Config.I.skyPreset;
		boolean boost = now < Fx.skyBoostUntil;
		if (preset == 0 && !boost) {
			return;
		}
		float k = Config.I.skyIntensity / 100f;

		if (boost) {
			float t = (Fx.skyBoostUntil - now) / (float) Fx.skyBoostDur;
			gradient(g, w, h, Fx.skyBoostColor, 0xFFFF4DDB, Math.max(0.35f, t) * 1.2f, 0.7f);
			aurora(g, w, h, now, 1f);
			stars(g, w, h, now, 1f);
			return;
		}

		switch (preset) {
			case 1:
				gradient(g, w, h, 0xFFFF7A3D, 0xFF8E2DE2, k, 0.62f);
				break;
			case 2:
				gradient(g, w, h, 0xFF7B2FF7, 0xFF2B59FF, k, 0.6f);
				stars(g, w, h, now, k);
				break;
			case 3:
				gradient(g, w, h, 0xFF6BFF3D, 0xFF00A86B, k * (0.85f + 0.15f * (float) Math.sin(now / 700.0)), 0.55f);
				break;
			case 4:
				gradient(g, w, h, 0xFF7FE3FF, 0xFF3E6BFF, k, 0.58f);
				stars(g, w, h, now, k);
				break;
			case 5:
				gradient(g, w, h, 0xFFB00020, 0xFF2A0008, k, 0.6f);
				moon(g, w, h, now, k);
				break;
			case 6:
				gradient(g, w, h, 0xFF050A2A, 0xFF050A2A, k * 0.8f, 0.5f);
				aurora(g, w, h, now, k);
				stars(g, w, h, now, k * 0.7f);
				break;
			case 7:
				gradient(g, w, h, 0xFF05051A, 0xFF05051A, k, 0.55f);
				stars(g, w, h, now, k);
				shootingStar(g, w, h, now, k);
				break;
			default:
				break;
		}
	}

	private static void gradient(GuiGraphicsExtractor g, int w, int h, int top, int bottom, float k, float frac) {
		int a = (int) (150 * Math.max(0f, Math.min(1.5f, k)));
		g.fillGradient(0, 0, w, (int) (h * frac), Colors.alpha(top, a), Colors.alpha(bottom, 0));
	}

	private static void stars(GuiGraphicsExtractor g, int w, int h, long now, float k) {
		int maxY = Math.max(1, (int) (h * 0.45f));
		for (int i = 0; i < 70; i++) {
			int x = (int) ((i * 7919L) % Math.max(1, w));
			int y = (int) ((i * 104729L) % maxY);
			float tw = 0.4f + 0.6f * (float) Math.abs(Math.sin(now / 450.0 + i * 1.7));
			int c = Colors.argb((int) (255 * tw * Math.min(1f, k + 0.3f)), 255, 255, 255);
			int s = (i % 7 == 0) ? 2 : 1;
			g.fill(x, y, x + s, y + s, c);
		}
	}

	private static void aurora(GuiGraphicsExtractor g, int w, int h, long now, float k) {
		for (int x = 0; x < w; x += 5) {
			float wave = (float) (Math.sin(x * 0.02 + now * 0.0006) + Math.sin(x * 0.013 - now * 0.0009));
			int y0 = (int) (h * 0.07f + wave * h * 0.03f);
			int hh = (int) (h * 0.22f + Math.sin(x * 0.03 + now * 0.001) * h * 0.05f);
			float hue = 0.35f + 0.25f * (0.5f + 0.5f * (float) Math.sin(x * 0.01 + now * 0.0004));
			int c = Colors.hsv(hue, 0.7f, 1f);
			int a = (int) (110 * k);
			g.fillGradient(x, y0, x + 5, y0 + hh / 2, Colors.alpha(c, 0), Colors.alpha(c, a));
			g.fillGradient(x, y0 + hh / 2, x + 5, y0 + hh, Colors.alpha(c, a), Colors.alpha(c, 0));
		}
	}

	private static void moon(GuiGraphicsExtractor g, int w, int h, long now, float k) {
		int cx = (int) (w * 0.8f);
		int cy = (int) (h * 0.13f);
		int r = 15;
		g.fillGradient(cx - 40, cy - 40, cx + 40, cy + 40, Colors.alpha(0xFFFF2030, (int) (40 * k)), Colors.alpha(0xFFFF2030, 0));
		float pulse = 0.85f + 0.15f * (float) Math.sin(now / 900.0);
		for (int dy = -r; dy <= r; dy++) {
			int half = (int) Math.sqrt(r * r - dy * dy);
			g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, Colors.argb((int) (230 * pulse), 255, 60, 70));
		}
	}

	private static void shootingStar(GuiGraphicsExtractor g, int w, int h, long now, float k) {
		long cycle = now % 7000;
		if (cycle > 900) {
			return;
		}
		float t = cycle / 900f;
		int x = (int) (w * 0.9f - t * w * 0.5f);
		int y = (int) (h * 0.05f + t * h * 0.25f);
		for (int i = 0; i < 12; i++) {
			g.fill(x + i * 2, y - i, x + i * 2 + 2, y - i + 1, Colors.argb((int) (255 * (1 - i / 12f) * (1 - t) * k), 255, 255, 255));
		}
	}
}
