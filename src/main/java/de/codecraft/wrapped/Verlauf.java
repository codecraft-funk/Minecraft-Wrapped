package de.codecraft.wrapped;

public final class Verlauf {
	enum Form { WELLE, RINGE, STREIFEN, AUFSTEIGEND }

	record Farben(int dunkel, int hell, Form form) {}

	private static final int[][] MUSTER = {
			{ 0,  8,  2, 10},
			{12,  4, 14,  6},
			{ 3, 11,  1,  9},
			{15,  7, 13,  5}
	};

	private Verlauf() {}

	static int pixel(int x, int y, int breite, int hoehe, float zeit,
					 Farben alt, Farben neu, float fortschritt) {
		float u = (float) x / breite;
		float v = (float) y / hoehe;
		float level = (MUSTER[y % 4][x % 4] + 0.5f) / 16f;

		Farben farben = alt;
		if (neu != null) {
			float grenze = (fortschritt * 1.5f - (1f - v)) / 0.5f;
			if (grenze > level) farben = neu;
		}

		float wert = wert(farben.form(), u, v, zeit);
		return wert > level ? farben.hell() : farben.dunkel();
	}

	private static float wert(Form form, float u, float v, float zeit) {
		return switch (form) {
			case WELLE -> 0.5f + 0.5f * sin(u * 6 + sin(v * 4 + zeit) * 1.3f + zeit * 0.6f);
			case RINGE -> {
				float abstand = (float) Math.hypot((u - 0.5f) * 1.6f, v - 0.5f);
				yield 0.5f + 0.5f * sin(abstand * 11 - zeit * 1.4f);
			}
			case STREIFEN -> 0.5f + 0.5f * sin(v * 6 + zeit * 1.2f + sin(u * 4) * 0.5f);
			case AUFSTEIGEND -> v * 1.1f - 0.1f + 0.22f * sin(u * 8 + zeit);
		};
	}

	private static float sin(float wert) {
		return (float) Math.sin(wert);
	}
}
