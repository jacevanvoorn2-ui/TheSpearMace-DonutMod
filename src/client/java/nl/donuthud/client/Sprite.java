package nl.donuthud.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Tiny pixel-art sprites drawn with rectangles (no textures needed). */
public final class Sprite {
	private final int w;
	private final int h;
	private final int[][] runs; // x, y, length, colour

	public Sprite(String[] rows, Map<Character, Integer> palette) {
		this.h = rows.length;
		int maxW = 0;
		List<int[]> list = new ArrayList<>();
		for (int y = 0; y < rows.length; y++) {
			String row = rows[y];
			maxW = Math.max(maxW, row.length());
			int x = 0;
			while (x < row.length()) {
				char c = row.charAt(x);
				Integer col = palette.get(c);
				if (col == null) {
					x++;
					continue;
				}
				int start = x;
				while (x < row.length() && row.charAt(x) == c) {
					x++;
				}
				list.add(new int[] {start, y, x - start, col});
			}
		}
		this.w = maxW;
		this.runs = list.toArray(new int[0][]);
	}

	public int width() {
		return w;
	}

	public int height() {
		return h;
	}

	public void draw(GuiGraphicsExtractor g, int x, int y, int px, float alpha) {
		for (int[] r : runs) {
			g.fill(x + r[0] * px, y + r[1] * px, x + (r[0] + r[2]) * px, y + (r[1] + 1) * px, Colors.fade(r[3], alpha));
		}
	}

	private static Sprite coin(int dark, int mid, int light) {
		return new Sprite(new String[] {
				"..ddd..",
				".dmmmd.",
				"dmmlmmd",
				"dmlllmd",
				"dmmlmmd",
				".dmmmd.",
				"..ddd.."
		}, Map.of('d', dark, 'm', mid, 'l', light));
	}

	public static final Sprite COIN = coin(0xFFC98A00, 0xFFFFC83D, 0xFFFFE680);
	public static final Sprite COIN_RED = coin(0xFF8E1B2A, 0xFFFF5566, 0xFFFFA0A8);

	public static final Sprite SWORD = new Sprite(new String[] {
			"......ww",
			".....wbb",
			"....wbb.",
			"...wbb..",
			"g.wbb...",
			".ggb....",
			".hgg....",
			"h......."
	}, Map.of('w', 0xFFFFFFFF, 'b', 0xFFB8C4D8, 'g', 0xFFFFC83D, 'h', 0xFF8B5A2B));
}
