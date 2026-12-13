package nl.donuthud.client.game;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shared lobby / running / done logic of the mini games. */
public abstract class AbstractGame {
	public enum State { LOBBY, RUNNING, DONE }

	public State state = State.LOBBY;
	public final List<String> entries = new ArrayList<>();
	public long startMs;
	public long doneMs;
	public String resultText = "";
	boolean justFinished;

	public abstract String title();

	public abstract int maxEntries();

	public abstract String keyword();

	public int minEntries() {
		return 2;
	}

	/** Adds a viewer (case-insensitive unique). Only works in the lobby. */
	public boolean add(String name) {
		if (state != State.LOBBY || name == null || name.isBlank() || entries.size() >= maxEntries()) {
			return false;
		}
		for (String e : entries) {
			if (e.equalsIgnoreCase(name)) {
				return false;
			}
		}
		entries.add(name);
		return true;
	}

	public void start(long now) {
		state = State.RUNNING;
		startMs = now;
		onStart(now);
	}

	protected abstract void onStart(long now);

	public abstract void update(long now);

	/** Draws the body of the game inside the rectangle. */
	public abstract void render(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, long now);

	protected void finish(long now, String result) {
		state = State.DONE;
		doneMs = now;
		resultText = result;
		justFinished = true;
	}

	protected static String clip(Font f, String s, int maxW) {
		String out = s;
		while (f.width(out) > maxW && out.length() > 1) {
			out = out.substring(0, out.length() - 1);
		}
		return out;
	}
}
