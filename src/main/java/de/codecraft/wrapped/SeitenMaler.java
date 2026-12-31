package de.codecraft.wrapped;

import de.codecraft.wrapped.Seite.Zeile;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;

final class SeitenMaler {
	private static final int ABSTAND_MS = 260;
	private static final int POP_MS = 240;
	private static final int WEISS = 0xFFFFFFFF;
	private static final int RAND = 14;

	private SeitenMaler() {}

	static int dauer(Seite seite) {
		return (seite.zeilen().size() - 1) * ABSTAND_MS + POP_MS;
	}

	static int sichtbar(Seite seite, long ms) {
		if (ms < 0) return 0;
		return (int) Math.min(seite.zeilen().size(), ms / ABSTAND_MS + 1);
	}

	static void malen(GuiGraphicsExtractor g, Font font, int breite, int hoehe,
					  Seite seite, long ms, int mausX, int mausY) {
		if (seite.istGross()) {
			gross(g, font, breite, hoehe, seite, ms, mausX, mausY);
		} else {
			liste(g, font, breite, hoehe, seite, ms);
		}
	}

	private static void liste(GuiGraphicsExtractor g, Font font, int breite, int hoehe, Seite seite, long ms) {
		int anzahl = seite.zeilen().size();
		int zeilenHoehe = Math.min(22, (hoehe - 110) / anzahl);
		int inhalt = 9 + 6 + 18 + 10 + anzahl * zeilenHoehe + 6 + 9;

		int innen = Math.max(200, Math.max(font.width(seite.titel()) * 2, font.width(seite.spruch())));
		for (Zeile zeile : seite.zeilen()) {
			innen = Math.max(innen, 22 + font.width(zeile.name()) + 24 + font.width(zeile.wert()));
		}
		innen = Math.min(innen, breite - 2 * RAND - 8);

		int mitte = breite / 2;
		int links = mitte - innen / 2;
		int rechts = links + innen;
		int y = (hoehe - inhalt) / 2 + 4;
		g.fill(links - RAND, y - 10, rechts + RAND, y + inhalt + 10, seite.farben().dunkel());

		g.centeredText(font, seite.kapitel(), mitte, y, WEISS);
		y += 9 + 6;
		skaliert(g, font, seite.titel(), mitte, y, Math.min(2f, (float) innen / Math.max(1, font.width(seite.titel()))));
		y += 18 + 10;

		for (int i = 0; i < anzahl; i++) {
			float pop = pop(ms - (long) i * ABSTAND_MS);
			if (pop > 0f) {
				Zeile zeile = seite.zeilen().get(i);
				int zeilenMitte = y + zeilenHoehe / 2;
				g.pose().pushMatrix();
				g.pose().translate(mitte, zeilenMitte);
				g.pose().scale(pop, pop);
				g.pose().translate(-mitte, -zeilenMitte);
				g.item(zeile.icon(), links, zeilenMitte - 8);
				g.text(font, zeile.name(), links + 22, zeilenMitte - 4, WEISS);
				g.text(font, zeile.wert(), rechts - font.width(zeile.wert()), zeilenMitte - 4, WEISS);
				g.pose().popMatrix();
			}
			y += zeilenHoehe;
		}

		if (ms >= dauer(seite)) {
			g.centeredText(font, seite.spruch(), mitte, y + 6, WEISS);
		}
	}

	private static void gross(GuiGraphicsExtractor g, Font font, int breite, int hoehe,
							  Seite seite, long ms, int mausX, int mausY) {
		Zeile zeile = seite.zeilen().getFirst();
		float skala = Math.min(4f, breite * 0.8f / Math.max(1, font.width(zeile.wert())));
		int wertHoehe = Math.round(9 * skala);
		int figur = seite.mob() != null ? hoehe / 3 : zeile.icon().isEmpty() ? 0 : 48;
		int inhalt = 9 + 8 + figur + 8 + 9 + 8 + wertHoehe + 8 + 9;
		int innen = Math.max(Math.round(font.width(zeile.wert()) * skala),
				Math.max(font.width(seite.kapitel()), Math.max(font.width(zeile.name()), font.width(seite.spruch()))));

		int mitte = breite / 2;
		int y = (hoehe - inhalt) / 2 + 4;
		g.fill(mitte - innen / 2 - RAND, y - 10, mitte + innen / 2 + RAND, y + inhalt + 10, seite.farben().dunkel());

		g.centeredText(font, seite.kapitel(), mitte, y, WEISS);
		y += 9 + 8;

		float pop = pop(ms);
		if (pop <= 0f) return;

		if (seite.mob() != null) {
			LivingEntity mob = seite.mob();
			float groesse = Math.max(mob.getBbHeight(), mob.getBbWidth());
			InventoryScreen.extractEntityInInventoryFollowsMouse(g,
					mitte - figur, y, mitte + figur, y + figur,
					Math.max(1, Math.round(figur * 0.8f * pop / groesse)), 0.0625f, mausX, mausY, mob);
		} else if (!zeile.icon().isEmpty()) {
			g.pose().pushMatrix();
			g.pose().translate(mitte, y + 24);
			g.pose().scale(3f * pop, 3f * pop);
			g.item(zeile.icon(), -8, -8);
			g.pose().popMatrix();
		}
		y += figur + 8;

		g.centeredText(font, zeile.name(), mitte, y, WEISS);
		y += 9 + 8;

		g.pose().pushMatrix();
		g.pose().translate(mitte, y + wertHoehe / 2f);
		g.pose().scale(skala * pop, skala * pop);
		g.pose().translate(0f, -4.5f);
		g.centeredText(font, zeile.wert(), 0, 0, WEISS);
		g.pose().popMatrix();
		y += wertHoehe + 8;

		g.centeredText(font, seite.spruch(), mitte, y, WEISS);
	}

	private static void skaliert(GuiGraphicsExtractor g, Font font, String text, int x, int y, float skala) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(skala, skala);
		g.centeredText(font, text, 0, 0, WEISS);
		g.pose().popMatrix();
	}

	private static float pop(long ms) {
		if (ms <= 0) return 0f;
		if (ms >= POP_MS) return 1f;
		float t = (float) ms / POP_MS - 1f;
		return 1f + 2.7f * t * t * t + 1.7f * t * t;
	}
}
