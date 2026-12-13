package nl.donuthud.client;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

import nl.donuthud.DonutHudMod;

/** All settings. Saved as config/donuthud.json - you can edit the regexes and the wheel prizes there. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	public static Config I = new Config();

	// ---- profit HUD
	public boolean hudEnabled = true;
	public int hudCorner = 0; // 0 TL, 1 TR, 2 BL, 3 BR
	public boolean showFeed = true;
	public double goal = 0;
	public double lifetimeProfit = 0;

	// ---- alerts and sky
	public boolean alertsEnabled = true;
	public boolean soundOn = true;
	public double bigPayment = 1_000_000;
	public int skyPreset = 0;
	public int skyIntensity = 50;

	// ---- theme
	public int themeIndex = 0; // 6 = custom
	public int customR = 255;
	public int customG = 111;
	public int customB = 181;
	public boolean tintMenus = true;

	// ---- TikTok bridge and games
	public boolean bridgeEnabled = true;
	public int bridgePort = 8765;
	public String raceKeyword = "!race";
	public String raffleKeyword = "!raffle";
	public String wheelKeyword = "!spin";
	public boolean autoOpenLobby = true;
	public boolean autoStart = true;
	public int lobbySeconds = 30;
	public boolean wheelUsesViewers = false;
	public List<String> wheelPrizes = new ArrayList<>(Arrays.asList(
			"$1K", "$10K", "$100K", "JACKPOT", "Try again", "x2", "Nothing", "$50K"));

	// ---- chat patterns (Java regex, matched against the plain chat text, must contain group "amt";
	// group "name" is optional). These are best guesses for DonutSMP - edit them in the json if needed.
	public String receivedRegex = "(?i)^(?:\\[[^\\]]*\\]\\s*)?(?<name>\\w{3,16}) paid you \\$?(?<amt>[\\d.,]+\\s?[kmbt]?)";
	public String sentRegex = "(?i)^you paid (?<name>\\w{3,16}) \\$?(?<amt>[\\d.,]+\\s?[kmbt]?)";
	public String soldRegex = "(?i)^you sold .*? for \\$?(?<amt>[\\d.,]+\\s?[kmbt]?)";
	public String boughtRegex = "(?i)^you (?:bought|purchased) .*? for \\$?(?<amt>[\\d.,]+\\s?[kmbt]?)";

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("donuthud.json");
	}

	public static void load() {
		Path p = path();
		if (Files.exists(p)) {
			try (Reader r = Files.newBufferedReader(p)) {
				Config c = GSON.fromJson(r, Config.class);
				if (c != null) {
					I = c;
				}
			} catch (Exception e) {
				DonutHudMod.LOGGER.warn("Could not read donuthud.json, using defaults", e);
			}
		}
		I.sanitize();
		save();
	}

	public static void save() {
		try (Writer w = Files.newBufferedWriter(path())) {
			GSON.toJson(I, w);
		} catch (Exception e) {
			DonutHudMod.LOGGER.warn("Could not save donuthud.json", e);
		}
	}

	private void sanitize() {
		hudCorner = Math.floorMod(hudCorner, 4);
		skyPreset = Math.max(0, Math.min(SkyFx.NAMES.length - 1, skyPreset));
		skyIntensity = Math.max(0, Math.min(100, skyIntensity));
		themeIndex = Math.max(0, Math.min(Theme.NAMES.length - 1, themeIndex));
		bridgePort = Math.max(1024, Math.min(65535, bridgePort));
		lobbySeconds = Math.max(5, Math.min(600, lobbySeconds));
		if (wheelPrizes == null || wheelPrizes.size() < 2) {
			wheelPrizes = new ArrayList<>(Arrays.asList("$1K", "$10K", "$100K", "JACKPOT", "Try again", "x2"));
		}
		if (raceKeyword == null || raceKeyword.isBlank()) {
			raceKeyword = "!race";
		}
		if (raffleKeyword == null || raffleKeyword.isBlank()) {
			raffleKeyword = "!raffle";
		}
		if (wheelKeyword == null || wheelKeyword.isBlank()) {
			wheelKeyword = "!spin";
		}
	}
}
