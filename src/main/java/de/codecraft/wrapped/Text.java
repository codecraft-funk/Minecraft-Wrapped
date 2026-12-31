package de.codecraft.wrapped;

import java.util.Locale;

final class Text {
	private static final int TICKS_PRO_MINUTE = 20 * 60;

	private Text() {}

	static String zahl(long wert) {
		return String.format(Locale.GERMANY, "%,d", wert);
	}

	static String komma(double wert, int stellen) {
		return String.format(Locale.GERMANY, "%,." + stellen + "f", wert);
	}

	static String mal(long wert) {
		return zahl(wert) + "-mal";
	}

	static String strecke(long zentimeter) {
		double meter = zentimeter / 100.0;
		if (zentimeter > 0 && meter < 1) return "unter 1 m";
		return meter >= 1000 ? komma(meter / 1000, 1) + " km" : zahl(Math.round(meter)) + " m";
	}

	static String herzen(long schaden) {
		double herzen = schaden / 20.0;
		return (herzen < 100 ? komma(herzen, 1) : zahl(Math.round(herzen))) + " Herzen";
	}

	static String dauer(int ticks) {
		int minuten = ticks / TICKS_PRO_MINUTE;
		int stunden = minuten / 60;
		if (stunden >= 24) return zahl(stunden / 24) + (stunden < 48 ? " Tag " : " Tage ") + stunden % 24 + " Std.";
		if (stunden >= 1) return stunden + " Std. " + minuten % 60 + " Min.";
		return minuten + " Min.";
	}

	static String spielzeit(int ticks) {
		int minuten = ticks / TICKS_PRO_MINUTE;
		int stunden = minuten / 60;
		if (stunden == 0) return minuten + (minuten == 1 ? " Minute" : " Minuten");
		return zahl(stunden) + (stunden == 1 ? " Stunde" : " Stunden");
	}
}
