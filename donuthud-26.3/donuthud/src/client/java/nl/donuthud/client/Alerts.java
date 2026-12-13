package nl.donuthud.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The animated banners that slide in when money moves. */
public final class Alerts {
	private Alerts() {
	}

	private record Alert(Kind kind, double amount, String who, long start, boolean big) {
	}

	private static final List<Alert> ACTIVE = new ArrayList<>();
	private static final long DURATION = 4400;
	private static final int W = 196;
	private static final int H = 34;

	public static void push(Kind kind, double amount, String who) {
		if (!Config.I.alertsEnabled) {
			return;
		}
		long now = System.currentTimeMillis();
		boolean big = kind.positive && amount >= Config.I.bigPayment;
		ACTIVE.add(new Alert(kind, amount, who, now, big));
		while (ACTIVE.size() > 6) {
			ACTIVE.remove(0);
		}
		Fx.requestBurst(kind.positive);
		if (big) {
			Fx.swordRain(now, 5000);
			Fx.skyBoost(now, 6000, 0xFFFFC83D);
			Sound.fanfare();
			Sound.boom();
		} else if (kind.positive) {
			Sound.coin();
		} else {
			Sound.loss();
		}
	}

	private static float easeOutBack(float x) {
		float s = 1.70158f;
		float u = x - 1;
		return 1 + (s + 1) * u * u * u + s * u * u;
	}

	public static void render(GuiGraphicsExtractor g, Font f, int sw, long now) {
		ACTIVE.removeIf(a -> now - a.start() > DURATION);
		int idx = 0;
		for (int i = ACTIVE.size() - 1; i >= 0 && idx < 3; i--, idx++) {
			Alert a = ACTIVE.get(i);
			float t = now - a.start();
			float enter = easeOutBack(Math.min(1f, t / 450f));
			float exit = t > DURATION - 350 ? (t - (DURATION - 350)) / 350f : 0f;
			float alpha = 1f - exit;
			int x = (sw - W) / 2;
			int y = 6 + idx * 40 - (int) ((1f - enter) * (H + 14)) - (int) (exit * (H + 12));

			int acc = a.kind().positive ? Theme.GREEN : Theme.RED;
			if (a.big()) {
				acc = Colors.hsv((now % 2000) / 2000f, 0.55f, 1f);
			}
			g.fill(x, y, x + W, y + H, Colors.fade(Theme.bg(), 0.94f * alpha));
			g.outline(x, y, W, H, Colors.fade(acc, 0.8f * alpha));
			g.fill(x, y, x + 3, y + H, Colors.fade(acc, alpha));

			if (a.big()) {
				Sprite.SWORD.draw(g, x + 9, y + 9, 2, alpha);
			} else if (a.kind().positive) {
				Sprite.COIN.draw(g, x + 9, y + 10, 2, alpha);
			} else {
				Sprite.COIN_RED.draw(g, x + 9, y + 10, 2, alpha);
			}

			String title = a.kind().title + (a.who() != null ? "  -  " + a.who() : "");
			g.text(f, title, x + 30, y + 6, Colors.fade(Theme.WHITE, alpha), true);

			float p = Math.min(1f, t / 900f);
			float eased = 1f - (1f - p) * (1f - p) * (1f - p);
			double shown = a.amount() * eased;
			String amt = (a.kind().positive ? "+$" : "-$") + Money.format(shown);
			g.text(f, amt, x + 30, y + 18, Colors.fade(acc, alpha), true);

			float remain = 1f - t / DURATION;
			g.fill(x + 3, y + H - 2, x + 3 + (int) ((W - 3) * Math.max(0f, remain)), y + H, Colors.fade(acc, 0.8f * alpha));
		}
	}
}
