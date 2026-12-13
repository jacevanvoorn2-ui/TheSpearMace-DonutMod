package nl.donuthud.client;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.network.chat.Component;

import nl.donuthud.DonutHudMod;

/**
 * Reads server (system) messages and turns them into profit events.
 * Only system messages are used, and the patterns are anchored to the start of the line,
 * so other players cannot fake a payment by typing it in public chat.
 */
public final class ChatParser {
	private ChatParser() {
	}

	private static Pattern received;
	private static Pattern sent;
	private static Pattern sold;
	private static Pattern bought;

	public static void compile() {
		Config c = Config.I;
		received = compileOne(c.receivedRegex, new Config().receivedRegex);
		sent = compileOne(c.sentRegex, new Config().sentRegex);
		sold = compileOne(c.soldRegex, new Config().soldRegex);
		bought = compileOne(c.boughtRegex, new Config().boughtRegex);
	}

	private static Pattern compileOne(String regex, String fallback) {
		try {
			return Pattern.compile(regex);
		} catch (Exception e) {
			DonutHudMod.LOGGER.warn("Bad regex in donuthud.json, using default: {}", regex);
			return Pattern.compile(fallback);
		}
	}

	public static void onGameMessage(Component message, boolean overlay) {
		if (overlay || received == null) {
			return;
		}
		handle(message.getString().replaceAll("§.", "").trim());
	}

	static void handle(String text) {
		if (tryMatch(received, Kind.RECEIVED, text)
				|| tryMatch(sent, Kind.SENT, text)
				|| tryMatch(sold, Kind.SOLD, text)
				|| tryMatch(bought, Kind.BOUGHT, text)) {
			return;
		}
	}

	private static boolean tryMatch(Pattern p, Kind kind, String text) {
		Matcher m = p.matcher(text);
		if (!m.find()) {
			return false;
		}
		double amt;
		try {
			amt = Money.parse(m.group("amt"));
		} catch (IllegalArgumentException e) {
			return false;
		}
		if (Double.isNaN(amt) || amt <= 0) {
			return false;
		}
		String who = null;
		try {
			who = m.group("name");
		} catch (IllegalArgumentException ignored) {
			// pattern has no "name" group, that is fine
		}
		ProfitTracker.record(kind, amt, who);
		return true;
	}
}
