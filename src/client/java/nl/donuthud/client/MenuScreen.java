package nl.donuthud.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import nl.donuthud.client.game.GameManager;

/** The DonutHUD menu. Buttons are normal vanilla buttons; we paint the theme over them. */
public final class MenuScreen extends Screen {
	private enum Tab {
		PROFIT("Profit"), VISUALS("Visuals"), GAMES("Games"), THEME("Theme"), TIKTOK("TikTok");

		final String label;

		Tab(String label) {
			this.label = label;
		}
	}

	private record Label(int cx, int y, Supplier<String> text) {
	}

	private static final int PW = 300;
	private static final int PH = 196;
	private static final String[] CORNERS = {"Top left", "Top right", "Bottom left", "Bottom right"};
	private static final double[] GOALS = {0, 100_000, 1_000_000, 10_000_000, 100_000_000, 1_000_000_000};
	private static final double[] BIG = {100_000, 1_000_000, 10_000_000, 100_000_000};
	private static final int[] INTENSITY = {25, 50, 75, 100};
	private static final int[] PORTS = {8765, 8766, 9000, 9001};
	private static final int[] LOBBY = {15, 30, 60, 120};
	private static final String[] RACE_KW = {"!race", "!join", "race", "join", "!play"};
	private static final String[] RAFFLE_KW = {"!raffle", "!enter", "enter", "!join"};
	private static final String[] WHEEL_KW = {"!spin", "!wheel", "spin", "!join"};

	private static Tab tab = Tab.PROFIT;

	private final List<Button> buttons = new ArrayList<>();
	private final List<Button> tabButtons = new ArrayList<>();
	private final List<Label> labels = new ArrayList<>();
	private int px;
	private int py;
	private boolean swatch;

	public MenuScreen() {
		super(Component.literal("DonutHUD"));
	}

	// ---------------------------------------------------------------- widgets

	@Override
	protected void init() {
		buttons.clear();
		tabButtons.clear();
		labels.clear();
		swatch = false;
		px = (this.width - PW) / 2;
		py = (this.height - PH) / 2;
		build();
	}

	private Button add(int x, int y, int w, int h, String text, Runnable action) {
		Button b = Button.builder(Component.literal(text), btn -> {
			action.run();
			this.rebuildWidgets();
		}).bounds(x, y, w, h).build();
		buttons.add(b);
		return this.addRenderableWidget(b);
	}

	private int ry(int row) {
		return py + 46 + row * 23;
	}

	private void row(int row, String text, Runnable action) {
		add(px + 8, ry(row), PW - 16, 20, text, action);
	}

	private void two(int row, String a, Runnable ra, String b, Runnable rb) {
		int w = (PW - 16 - 4) / 2;
		add(px + 8, ry(row), w, 20, a, ra);
		add(px + 8 + w + 4, ry(row), w, 20, b, rb);
	}

	private void text(int row, Supplier<String> s) {
		labels.add(new Label(px + PW / 2, ry(row) + 6, s));
	}

	private static String onOff(boolean b) {
		return b ? "ON" : "OFF";
	}

	private static <T> int indexOf(T[] arr, T v) {
		for (int i = 0; i < arr.length; i++) {
			if (arr[i].equals(v)) {
				return i;
			}
		}
		return -1;
	}

	private static String next(String[] arr, String cur) {
		return arr[(indexOf(arr, cur) + 1) % arr.length];
	}

	private static int next(int[] arr, int cur) {
		for (int i = 0; i < arr.length; i++) {
			if (arr[i] == cur) {
				return arr[(i + 1) % arr.length];
			}
		}
		return arr[0];
	}

	private static double next(double[] arr, double cur) {
		for (int i = 0; i < arr.length; i++) {
			if (arr[i] == cur) {
				return arr[(i + 1) % arr.length];
			}
		}
		return arr[0];
	}

	private void build() {
		Config c = Config.I;
		Tab[] tabs = Tab.values();
		int tw = (PW - 16 - 4 * 3) / tabs.length;
		for (int i = 0; i < tabs.length; i++) {
			final Tab t = tabs[i];
			tabButtons.add(add(px + 8 + i * (tw + 3), py + 22, tw, 18, t.label, () -> tab = t));
		}
		Button close = Button.builder(Component.literal("x"), b -> this.onClose()).bounds(px + PW - 20, py + 4, 14, 14).build();
		buttons.add(close);
		this.addRenderableWidget(close);

		switch (tab) {
			case PROFIT:
				row(0, "Profit HUD: " + onOff(c.hudEnabled), () -> c.hudEnabled = !c.hudEnabled);
				row(1, "HUD corner: " + CORNERS[c.hudCorner], () -> c.hudCorner = (c.hudCorner + 1) % 4);
				row(2, "TikTok chat feed: " + onOff(c.showFeed), () -> c.showFeed = !c.showFeed);
				row(3, "Profit goal: " + (c.goal <= 0 ? "off" : "$" + Money.format(c.goal)), () -> c.goal = next(GOALS, c.goal));
				two(4, "Reset session", ProfitTracker::reset, "Simulate payment",
						() -> ProfitTracker.record(Kind.RECEIVED, 12_500 + Math.round(Math.random() * 90_000), "TestUser"));
				text(5, () -> "Chat patterns: config/donuthud.json");
				break;
			case VISUALS:
				row(0, "Payment alerts: " + onOff(c.alertsEnabled), () -> c.alertsEnabled = !c.alertsEnabled);
				row(1, "Sounds: " + onOff(c.soundOn), () -> c.soundOn = !c.soundOn);
				row(2, "Sky overlay: " + SkyFx.NAMES[c.skyPreset], () -> c.skyPreset = (c.skyPreset + 1) % SkyFx.NAMES.length);
				row(3, "Sky intensity: " + c.skyIntensity + "%", () -> c.skyIntensity = next(INTENSITY, c.skyIntensity));
				row(4, "Sword rain from: $" + Money.format(c.bigPayment), () -> c.bigPayment = next(BIG, c.bigPayment));
				row(5, "Test sword rain + sky boost", () -> {
					long now = System.currentTimeMillis();
					Fx.swordRain(now, 5000);
					Fx.skyBoost(now, 6000, 0xFFFFC83D);
					Sound.fanfare();
				});
				break;
			case GAMES:
				two(0, "Wheel lobby", () -> GameManager.openLobby(GameManager.Type.WHEEL),
						"Horse race lobby", () -> GameManager.openLobby(GameManager.Type.RACE));
				two(1, "Raffle lobby", () -> GameManager.openLobby(GameManager.Type.RAFFLE),
						"Start / draw now", GameManager::start);
				two(2, "Add 5 test viewers", GameManager::fillTest, "Stop game", GameManager::stop);
				row(3, "Wheel slices: " + (c.wheelUsesViewers ? "viewers" : "prizes (config)"), () -> c.wheelUsesViewers = !c.wheelUsesViewers);
				row(4, "Open lobby on keyword: " + onOff(c.autoOpenLobby), () -> c.autoOpenLobby = !c.autoOpenLobby);
				row(5, "Auto start after lobby time: " + onOff(c.autoStart), () -> c.autoStart = !c.autoStart);
				text(6, GameManager::status);
				break;
			case THEME:
				row(0, "Theme: " + Theme.NAMES[c.themeIndex], () -> c.themeIndex = (c.themeIndex + 1) % Theme.NAMES.length);
				row(1, "Tint all vanilla menus: " + onOff(c.tintMenus), () -> c.tintMenus = !c.tintMenus);
				stepper(2, "Red", () -> Config.I.customR, v -> Config.I.customR = v);
				stepper(3, "Green", () -> Config.I.customG, v -> Config.I.customG = v);
				stepper(4, "Blue", () -> Config.I.customB, v -> Config.I.customB = v);
				swatch = true;
				break;
			default:
				row(0, "TikTok bridge: " + onOff(c.bridgeEnabled), () -> {
					c.bridgeEnabled = !c.bridgeEnabled;
					TikTokBridge.restart();
				});
				row(1, "Bridge port: " + c.bridgePort, () -> {
					c.bridgePort = next(PORTS, c.bridgePort);
					TikTokBridge.restart();
				});
				row(2, "Wheel keyword: " + c.wheelKeyword, () -> c.wheelKeyword = next(WHEEL_KW, c.wheelKeyword));
				row(3, "Horse race keyword: " + c.raceKeyword, () -> c.raceKeyword = next(RACE_KW, c.raceKeyword));
				row(4, "Raffle keyword: " + c.raffleKeyword, () -> c.raffleKeyword = next(RAFFLE_KW, c.raffleKeyword));
				row(5, "Lobby time: " + c.lobbySeconds + "s", () -> c.lobbySeconds = next(LOBBY, c.lobbySeconds));
				text(6, () -> "Bridge: " + TikTokBridge.status());
				break;
		}
	}

	private interface IntSetter {
		void set(int v);
	}

	private void stepper(int row, String name, Supplier<Integer> get, IntSetter set) {
		int y = ry(row);
		add(px + 8, y, 30, 20, "-", () -> {
			toCustom();
			set.set(Math.max(0, get.get() - 15));
		});
		add(px + PW - 8 - 30, y, 30, 20, "+", () -> {
			toCustom();
			set.set(Math.min(255, get.get() + 15));
		});
		labels.add(new Label(px + PW / 2, y + 6, () -> name + ": " + get.get()));
	}

	private void toCustom() {
		Config c = Config.I;
		if (c.themeIndex != Theme.NAMES.length - 1) {
			int a = Theme.accent();
			c.customR = (a >> 16) & 255;
			c.customG = (a >> 8) & 255;
			c.customB = a & 255;
			c.themeIndex = Theme.NAMES.length - 1;
		}
	}

	@Override
	public void onClose() {
		Config.save();
		super.onClose();
	}

	// ---------------------------------------------------------------- drawing

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.fillGradient(0, 0, this.width, this.height, Colors.alpha(Theme.bg(), 0xE8), Colors.alpha(Theme.panel(), 0xE8));
		long now = System.currentTimeMillis();
		for (int i = 0; i < 40; i++) {
			int x = (int) ((i * 7919L + now / 40) % Math.max(1, this.width));
			int y = (int) ((i * 104729L + now / 90) % Math.max(1, this.height));
			g.fill(x, y, x + 1, y + 1, Colors.alpha(Theme.accent(), 60));
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		int acc = Theme.accent();
		g.fill(px, py, px + PW, py + PH, Colors.fade(Theme.bg(), 0.96f));
		g.fill(px, py, px + PW, py + 3, acc);
		g.outline(px, py, PW, PH, Colors.fade(acc, 0.8f));
		g.text(this.font, "DonutHUD", px + 8, py + 8, acc, true);
		String life = "lifetime " + Money.signed(Config.I.lifetimeProfit);
		g.text(this.font, life, px + PW - 26 - this.font.width(life), py + 8, Theme.GRAY, false);

		super.extractRenderState(g, mouseX, mouseY, delta);

		for (Button b : buttons) {
			int bx = b.getX();
			int by = b.getY();
			int bw = b.getWidth();
			int bh = b.getHeight();
			boolean hover = mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh;
			boolean active = tabButtons.indexOf(b) == tab.ordinal();
			int fill = Colors.mix(Theme.panel(), acc, active ? 0.65f : hover ? 0.45f : 0.12f);
			g.fill(bx, by, bx + bw, by + bh, Colors.alpha(fill, 255));
			g.outline(bx, by, bw, bh, hover || active ? Theme.WHITE : Colors.fade(acc, 0.7f));
			String t = b.getMessage().getString();
			g.text(this.font, t, bx + (bw - this.font.width(t)) / 2, by + (bh - 8) / 2, Theme.WHITE, true);
		}
		for (Label l : labels) {
			String t = l.text().get();
			g.text(this.font, t, l.cx() - this.font.width(t) / 2, l.y(), Theme.WHITE, true);
		}
		if (swatch) {
			int y = ry(5);
			g.fill(px + 8, y, px + PW - 8, y + 20, Colors.alpha(acc, 255));
			g.outline(px + 8, y, PW - 16, 20, Theme.WHITE);
			String t = "Preview: " + Theme.NAMES[Config.I.themeIndex];
			g.text(this.font, t, px + PW / 2 - this.font.width(t) / 2, y + 6, 0xFF101018, false);
		}
	}
}
