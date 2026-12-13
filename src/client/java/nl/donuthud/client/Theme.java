package nl.donuthud.client;

/** Menu / HUD colours. Everything is derived from one accent colour. */
public final class Theme {
	private Theme() {
	}

	public static final String[] NAMES = {"Donut Pink", "Ocean", "Emerald", "Gold", "Violet", "Crimson", "Custom"};
	private static final int[] ACCENTS = {0xFFFF6FB5, 0xFF3EA6FF, 0xFF2ECC71, 0xFFFFC83D, 0xFF9B6BFF, 0xFFFF4D4D};

	public static final int GREEN = 0xFF55FF7A;
	public static final int RED = 0xFFFF5566;
	public static final int WHITE = 0xFFFFFFFF;
	public static final int GRAY = 0xFFB8B8C8;

	public static int accent() {
		int i = Config.I.themeIndex;
		if (i < 0 || i >= ACCENTS.length) {
			return Colors.argb(255, Config.I.customR, Config.I.customG, Config.I.customB);
		}
		return ACCENTS[i];
	}

	public static int bg() {
		return Colors.mix(0xFF0A0A12, accent(), 0.10f);
	}

	public static int panel() {
		return Colors.mix(0xFF0A0A12, accent(), 0.24f);
	}

	public static int accentRaw(int index) {
		return ACCENTS[Math.max(0, Math.min(ACCENTS.length - 1, index))];
	}
}
