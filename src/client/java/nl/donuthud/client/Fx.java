package nl.donuthud.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Particles (coins, sparks, confetti), sword rain and the temporary "sky boost". */
public final class Fx {
	private Fx() {
	}

	private static final Random RNG = new Random();
	private static final int MAX_PARTICLES = 400;

	private static final class P {
		float x;
		float y;
		float vx;
		float vy;
		float g;
		float life;
		long birth;
		int color;
		int size;
		int type; // 0 square, 1 coin, 2 red coin, 3 sword
	}

	private static final List<P> PARTS = new ArrayList<>();
	private static final List<Boolean> PENDING_BURSTS = new ArrayList<>();

	public static long rainUntil = 0;
	public static long skyBoostUntil = 0;
	public static long skyBoostDur = 1;
	public static int skyBoostColor = 0xFFFFC83D;

	private static void add(P p) {
		PARTS.add(p);
		while (PARTS.size() > MAX_PARTICLES) {
			PARTS.remove(0);
		}
	}

	/** Coin/spark burst below the alert banner; positioned when the next frame is drawn. */
	public static void requestBurst(boolean positive) {
		PENDING_BURSTS.add(positive);
	}

	public static void swordRain(long now, long durationMs) {
		rainUntil = Math.max(rainUntil, now + durationMs);
	}

	public static void skyBoost(long now, long durationMs, int color) {
		skyBoostUntil = now + durationMs;
		skyBoostDur = durationMs;
		skyBoostColor = color;
	}

	private static void burst(int cx, int cy, boolean positive, long now) {
		for (int i = 0; i < 28; i++) {
			P p = new P();
			p.x = cx + RNG.nextInt(40) - 20;
			p.y = cy;
			p.vx = RNG.nextFloat() * 240 - 120;
			p.vy = -(60 + RNG.nextFloat() * 180);
			p.g = 520;
			p.life = 1100 + RNG.nextInt(800);
			p.birth = now;
			p.type = positive ? 1 : 2;
			add(p);
		}
	}

	public static void confetti(int cx, int cy, long now) {
		for (int i = 0; i < 70; i++) {
			P p = new P();
			p.x = cx;
			p.y = cy;
			p.vx = RNG.nextFloat() * 400 - 200;
			p.vy = -(80 + RNG.nextFloat() * 260);
			p.g = 420;
			p.life = 1800 + RNG.nextInt(1000);
			p.birth = now;
			p.size = 2 + RNG.nextInt(2);
			p.color = Colors.hsv(RNG.nextFloat(), 0.8f, 1f);
			p.type = 0;
			add(p);
		}
	}

	private static void spawnSword(int w, long now) {
		P p = new P();
		p.x = RNG.nextInt(Math.max(1, w));
		p.y = -18;
		p.vx = RNG.nextFloat() * 60 - 30;
		p.vy = 160 + RNG.nextFloat() * 160;
		p.g = 0;
		p.life = 6000;
		p.birth = now;
		p.type = 3;
		add(p);
	}

	public static void render(GuiGraphicsExtractor g, int w, int h, long now) {
		for (boolean positive : PENDING_BURSTS) {
			burst(w / 2, 28, positive, now);
		}
		PENDING_BURSTS.clear();

		if (now < rainUntil && RNG.nextFloat() < 0.35f) {
			spawnSword(w, now);
		}

		Iterator<P> it = PARTS.iterator();
		while (it.hasNext()) {
			P p = it.next();
			float ms = now - p.birth;
			float t = ms / 1000f;
			if (ms > p.life) {
				it.remove();
				continue;
			}
			float x = p.x + p.vx * t;
			float y = p.y + p.vy * t + 0.5f * p.g * t * t;
			if (y > h + 24 || x < -24 || x > w + 24) {
				it.remove();
				continue;
			}
			float alpha = p.type == 3 ? 1f : 1f - (ms / p.life) * (ms / p.life);
			switch (p.type) {
				case 0:
					g.fill((int) x, (int) y, (int) x + p.size, (int) y + p.size, Colors.fade(p.color, alpha));
					break;
				case 1:
					Sprite.COIN.draw(g, (int) x, (int) y, 1, alpha);
					break;
				case 2:
					Sprite.COIN_RED.draw(g, (int) x, (int) y, 1, alpha);
					break;
				default:
					Sprite.SWORD.draw(g, (int) x, (int) y, 2, alpha);
					break;
			}
		}
	}
}
