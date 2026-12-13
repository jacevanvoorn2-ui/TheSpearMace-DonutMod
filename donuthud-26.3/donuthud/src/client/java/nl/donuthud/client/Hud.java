package nl.donuthud.client;

import java.util.List;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import nl.donuthud.client.game.GameManager;

/** Draws the profit panel, the TikTok feed, the games, the alerts and the particles. */
public final class Hud {
	private Hud() {
	}

	private static double displayProfit = 0;

	public static void renderSky(GuiGraphicsExtractor g, DeltaTracker dt) {
		SkyFx.render(g, g.guiWidth(), g.guiHeight(), System.currentTimeMillis());
	}

	public static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		Font f = mc.font;
		long now = System.currentTimeMillis();
		int sw = g.guiWidth();
		int sh = g.guiHeight();

		Sound.pump(now);
		if (Config.I.hudEnabled) {
			profit(g, f, sw, sh, now);
		}
		if (Config.I.showFeed) {
			feed(g, f, sw, now);
		}
		GameManager.render(g, f, sw, sh, now);
		Alerts.render(g, f, sw, now);
		Fx.render(g, sw, sh, now);
	}

	private static void line(GuiGraphicsExtractor g, Font f, int x, int y, int w, String label, String value, int color) {
		g.text(f, label, x + 6, y, Theme.GRAY, false);
		g.text(f, value, x + w - 6 - f.width(value), y, color, false);
	}

	private static void profit(GuiGraphicsExtractor g, Font f, int sw, int sh, long now) {
		Config c = Config.I;
		double target = ProfitTracker.profit();
		displayProfit += (target - displayProfit) * 0.12;
		if (Math.abs(target - displayProfit) < 0.5) {
			displayProfit = target;
		}
		int acc = Theme.accent();
		List<ProfitTracker.Entry> recent = ProfitTracker.recent(3);
		boolean goal = c.goal > 0;

		int w = 138;
		int h = 6 + 12 + 14 + 4 * 10 + (goal ? 16 : 0) + (recent.isEmpty() ? 0 : recent.size() * 10 + 4) + 4;
		boolean right = c.hudCorner == 1 || c.hudCorner == 3;
		boolean bottom = c.hudCorner >= 2;
		int x = right ? sw - w - 6 : 6;
		int y = bottom ? sh - h - 6 : 6;

		g.fill(x, y, x + w, y + h, Colors.fade(Theme.bg(), 0.82f));
		g.fill(x, y, x + w, y + 2, acc);
		g.outline(x, y, w, h, Colors.fade(acc, 0.6f));

		int cy = y + 6;
		Sprite.COIN.draw(g, x + 5, cy, 1, 1f);
		g.text(f, "DonutHUD", x + 16, cy, acc, true);
		cy += 12;

		int col = displayProfit >= 0 ? Theme.GREEN : Theme.RED;
		g.text(f, Money.signed(displayProfit), x + 6, cy + 1, col, true);
		g.text(f, "profit", x + w - 6 - f.width("profit"), cy + 1, Theme.GRAY, false);
		cy += 14;

		line(g, f, x, cy, w, "Earned", "+$" + Money.format(ProfitTracker.earned()), Theme.GREEN);
		cy += 10;
		line(g, f, x, cy, w, "Spent", "-$" + Money.format(ProfitTracker.spent()), Theme.RED);
		cy += 10;
		line(g, f, x, cy, w, "Per hour", Money.signed(ProfitTracker.perHour()), Theme.WHITE);
		cy += 10;
		line(g, f, x, cy, w, "Session", Money.duration(now - ProfitTracker.startMs), Theme.WHITE);
		cy += 10;

		if (goal) {
			double frac = Math.max(0, Math.min(1, ProfitTracker.profit() / c.goal));
			g.text(f, "Goal $" + Money.format(c.goal) + "  " + (int) (frac * 100) + "%", x + 6, cy + 1, Theme.GRAY, false);
			g.fill(x + 6, cy + 11, x + w - 6, cy + 14, 0xFF202030);
			g.fill(x + 6, cy + 11, x + 6 + (int) ((w - 12) * frac), cy + 14, frac >= 1 ? Theme.GREEN : acc);
			cy += 16;
		}

		if (!recent.isEmpty()) {
			cy += 4;
			for (ProfitTracker.Entry e : recent) {
				String s = (e.kind().positive ? "+$" : "-$") + Money.format(e.amount()) + (e.who() != null ? " " + e.who() : "");
				g.text(f, clip(f, s, w - 12), x + 6, cy, e.kind().positive ? Theme.GREEN : Theme.RED, false);
				cy += 10;
			}
		}
	}

	private static String clip(Font f, String s, int maxW) {
		String out = s;
		while (f.width(out) > maxW && out.length() > 1) {
			out = out.substring(0, out.length() - 1);
		}
		return out;
	}

	private static void feed(GuiGraphicsExtractor g, Font f, int sw, long now) {
		List<TikTokFeed.Msg> msgs = TikTokFeed.recent(5, now);
		if (msgs.isEmpty()) {
			return;
		}
		int w = 150;
		int h = 12 + msgs.size() * 10 + 4;
		boolean profitRight = Config.I.hudCorner == 1 || Config.I.hudCorner == 3;
		int x = profitRight ? 6 : sw - w - 6;
		int y = 6;
		int acc = Theme.accent();
		g.fill(x, y, x + w, y + h, Colors.fade(Theme.bg(), 0.7f));
		g.fill(x, y, x + w, y + 2, acc);
		g.text(f, "TikTok chat", x + 5, y + 4, acc, true);
		int cy = y + 14;
		for (TikTokFeed.Msg m : msgs) {
			float age = (now - m.time()) / 30000f;
			int ucol = Colors.fade(Colors.hsv((m.user().hashCode() & 0xFFFF) / 65536f, 0.45f, 1f), 1f - age * 0.6f);
			String u = m.user() + ": ";
			g.text(f, u, x + 5, cy, ucol, false);
			g.text(f, clip(f, m.text(), w - 10 - f.width(u)), x + 5 + f.width(u), cy, Colors.fade(Theme.WHITE, 1f - age * 0.6f), false);
			cy += 10;
		}
	}
}
