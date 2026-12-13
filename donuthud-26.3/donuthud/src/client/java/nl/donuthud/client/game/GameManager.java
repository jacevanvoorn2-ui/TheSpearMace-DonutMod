package nl.donuthud.client.game;

import java.util.Locale;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import nl.donuthud.client.Colors;
import nl.donuthud.client.Config;
import nl.donuthud.client.Fx;
import nl.donuthud.client.Sound;
import nl.donuthud.client.Theme;
import nl.donuthud.client.TikTokFeed;

/** Owns the one active mini game, feeds it TikTok chat, and draws its panel. */
public final class GameManager {
	private GameManager() {
	}

	public enum Type { WHEEL, RACE, RAFFLE }

	private static AbstractGame current;
	private static Type currentType;
	private static long lobbyOpened;

	public static AbstractGame current() {
		return current;
	}

	public static void openLobby(Type type) {
		switch (type) {
			case WHEEL:
				current = new WheelGame();
				break;
			case RACE:
				current = new HorseRaceGame();
				break;
			default:
				current = new RaffleGame();
				break;
		}
		currentType = type;
		lobbyOpened = System.currentTimeMillis();
	}

	public static boolean start() {
		AbstractGame g = current;
		if (g == null || g.state != AbstractGame.State.LOBBY || g.entries.size() < g.minEntries()) {
			return false;
		}
		g.start(System.currentTimeMillis());
		return true;
	}

	public static void stop() {
		current = null;
	}

	public static boolean addEntry(String name) {
		return current != null && current.add(name);
	}

	/** Adds a few fake viewers so you can try a game without TikTok. */
	public static void fillTest() {
		if (current == null) {
			return;
		}
		String[] names = {"Alex", "Bram", "Cleo", "Dion", "Eva", "Finn", "Gigi", "Hugo"};
		int added = 0;
		for (String s : names) {
			if (added < 5 && current.add(s)) {
				added++;
			}
		}
	}

	private static boolean is(String msg, String keyword) {
		return keyword != null && !keyword.isBlank() && msg.equalsIgnoreCase(keyword.trim());
	}

	/** Called on the client thread for every TikTok live chat message. */
	public static void onViewerChat(String user, String message) {
		TikTokFeed.add(user, message);
		String m = message.trim().toLowerCase(Locale.ROOT);
		Type matched = null;
		if (is(m, Config.I.wheelKeyword)) {
			matched = Type.WHEEL;
		} else if (is(m, Config.I.raceKeyword)) {
			matched = Type.RACE;
		} else if (is(m, Config.I.raffleKeyword)) {
			matched = Type.RAFFLE;
		}
		if (matched == null) {
			return;
		}
		if (current == null || current.state == AbstractGame.State.DONE) {
			if (!Config.I.autoOpenLobby) {
				return;
			}
			openLobby(matched);
		}
		if (current.state == AbstractGame.State.LOBBY && currentType == matched) {
			if (current.add(user)) {
				Sound.click(1.5f);
			}
		}
	}

	public static String status() {
		if (current == null) {
			return "No game running";
		}
		return current.title() + " - " + current.state + " - " + current.entries.size() + " entries";
	}

	public static void render(GuiGraphicsExtractor g, Font f, int sw, int sh, long now) {
		AbstractGame gm = current;
		if (gm == null) {
			return;
		}
		if (gm.state == AbstractGame.State.LOBBY && Config.I.autoStart
				&& now - lobbyOpened >= Config.I.lobbySeconds * 1000L && gm.entries.size() >= gm.minEntries()) {
			gm.start(now);
		}
		gm.update(now);

		int w = 250;
		int h = 150;
		boolean profitRight = Config.I.hudCorner == 1 || Config.I.hudCorner == 3;
		int x = profitRight ? 6 : sw - w - 6;
		int y = Math.max(70, Math.min((sh - h) / 2, sh - h - 30));

		if (gm.justFinished) {
			gm.justFinished = false;
			Fx.confetti(x + w / 2, y + h / 2, now);
			Fx.skyBoost(now, 5000, Theme.accent());
			Sound.fanfare();
		}
		if (gm.state == AbstractGame.State.DONE && now - gm.doneMs > 15000) {
			current = null;
			return;
		}

		int acc = Theme.accent();
		g.fill(x, y, x + w, y + h, Colors.fade(Theme.bg(), 0.88f));
		g.fill(x, y, x + w, y + 2, acc);
		g.outline(x, y, w, h, Colors.fade(acc, 0.7f));

		g.text(f, gm.title(), x + 6, y + 5, acc, true);
		String tag = gm.state == AbstractGame.State.LOBBY ? "LOBBY" : gm.state == AbstractGame.State.RUNNING ? "LIVE" : "DONE";
		g.text(f, tag, x + w - 6 - f.width(tag), y + 5, gm.state == AbstractGame.State.RUNNING ? Theme.RED : Theme.GREEN, true);

		String sub;
		int subColor = Theme.GRAY;
		if (gm.state == AbstractGame.State.LOBBY) {
			long left = Math.max(0, Config.I.lobbySeconds - (now - lobbyOpened) / 1000);
			String timer = !Config.I.autoStart ? "" : gm.entries.size() < gm.minEntries() ? "  |  waiting for players" : "  |  starts in " + left + "s";
			sub = "type " + gm.keyword() + " to join  |  " + gm.entries.size() + " joined" + timer;
		} else if (gm.state == AbstractGame.State.RUNNING) {
			sub = "Good luck!";
		} else {
			sub = gm.resultText;
			subColor = Colors.hsv((now % 1500) / 1500f, 0.5f, 1f);
		}
		g.text(f, clip(f, sub, w - 12), x + 6, y + 17, subColor, gm.state == AbstractGame.State.DONE);

		gm.render(g, f, x + 4, y + 30, w - 8, h - 34, now);
	}

	private static String clip(Font f, String s, int maxW) {
		String out = s;
		while (f.width(out) > maxW && out.length() > 1) {
			out = out.substring(0, out.length() - 1);
		}
		return out;
	}
}
