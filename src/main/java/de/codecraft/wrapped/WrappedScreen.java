package de.codecraft.wrapped;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class WrappedScreen extends Screen {
	private static final Identifier BILD_ID =
			Identifier.fromNamespaceAndPath(WrappedMod.MOD_ID, "verlauf");

	private static final Logger LOGGER = LoggerFactory.getLogger(WrappedMod.MOD_ID);
	private static final int MOB_ID = -1;
	private static final int PIXEL = 3;
	private static final int WECHSEL_MS = 900;
	private static final int WARTEZEIT_TICKS = 60;

	private static final Random ZUFALL = new Random();
	private static final Set<String> ZULETZT = new HashSet<>();
	private static List<Geheimfakt> vorherOffen = List.of();
	private static Object letzteVerbindung;

	private final List<Seite> seiten = new ArrayList<>();
	private int aktuell = 0;
	private long seiteStart;
	private int gehoert = 0;

	private Verlauf.Farben alteFarben;
	private long wechselStart;

	private boolean geladen = false;
	private int alteSpielzeit;
	private int gewartet = 0;

	private DynamicTexture bild;
	private int spalten;
	private int zeilen;

	public WrappedScreen() {
		super(Component.literal("Minecraft Wrapped"));
	}

	@Override
	public void added() {
		super.added();
		seiten.add(Kapitel.textSeite(Kapitel.BLAU, "Minecraft Wrapped", "Einen Moment", "Wrapped", "Deine Zahlen werden geholt ..."));
		seiteStart = Util.getMillis();
		alteSpielzeit = new Statistik(minecraft.player.getStats()).spielzeit();
		minecraft.getConnection().send(new ServerboundClientCommandPacket(
				ServerboundClientCommandPacket.Action.REQUEST_STATS));
	}

	@Override
	protected void init() {
		spalten = Math.ceilDiv(width, PIXEL);
		zeilen = Math.ceilDiv(height, PIXEL);
		bild = new DynamicTexture("Minecraft Wrapped", spalten, zeilen, false);
		minecraft.getTextureManager().register(BILD_ID, bild);
	}

	@Override
	public void removed() {
		super.removed();
		minecraft.getTextureManager().release(BILD_ID);
		bild = null;
	}

	@Override
	public void tick() {
		if (minecraft.player == null) return;
		if (geladen) {
			plopp();
			return;
		}

		gewartet++;
		Statistik statistik = new Statistik(minecraft.player.getStats());
		boolean antwortDa = statistik.spielzeit() != alteSpielzeit;
		if (!antwortDa && gewartet < WARTEZEIT_TICKS) return;

		geladen = true;
		seiten.clear();
		if (statistik.spielzeit() == 0) {
			seiten.add(Kapitel.textSeite(Kapitel.ROT, "Minecraft Wrapped", "Hm.", "Keine Zahlen", "Der Server schickt keine Statistik."));
		} else {
			if (letzteVerbindung != minecraft.getConnection()) {
				letzteVerbindung = minecraft.getConnection();
				vorherOffen = List.of();
			}
			seiten.addAll(Kapitel.bauen(statistik,
					Erfolge.auswerten(minecraft.getConnection().getAdvancements().progress()),
					minecraft.player.getGameProfile().name(), this::mobErstellen,
					ZUFALL, ZULETZT, vorherOffen));
			vorherOffen = Geheimfakt.offene(statistik);
		}
	}

	private void plopp() {
		int sichtbar = SeitenMaler.sichtbar(seiten.get(aktuell), Util.getMillis() - seiteStart);
		if (sichtbar <= gehoert) return;
		gehoert = sichtbar;
		minecraft.getSoundManager().play(
				SimpleSoundInstance.forUI(SoundEvents.ITEM_PICKUP, 0.7f + sichtbar * 0.12f));
	}

	private LivingEntity mobErstellen(EntityType<?> typ) {
		try {
			if (!(typ.create(minecraft.level, EntitySpawnReason.COMMAND) instanceof LivingEntity mob)) return null;
			mob.setId(MOB_ID);
			minecraft.getEntityRenderDispatcher().getRenderer(mob).createRenderState(mob, 1f);
			return mob;
		} catch (RuntimeException fehler) {
			LOGGER.warn("Erzfeind kann nicht angezeigt werden", fehler);
			return null;
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mausX, int mausY, float delta) {
		Verlauf.Farben alt = seiten.get(aktuell).farben();
		Verlauf.Farben neu = null;
		float fortschritt = 0f;
		if (wechselLaeuft()) {
			neu = alt;
			alt = alteFarben;
			fortschritt = (Util.getMillis() - wechselStart) / (float) WECHSEL_MS;
		}
		float zeit = (Util.getMillis() % 1_000_000L) / 1000f;

		NativeImage pixel = bild.getPixels();
		for (int y = 0; y < zeilen; y++) {
			for (int x = 0; x < spalten; x++) {
				pixel.setPixel(x, y, Verlauf.pixel(x, y, spalten, zeilen, zeit, alt, neu, fortschritt));
			}
		}
		bild.upload();

		g.blit(RenderPipelines.GUI_TEXTURED, BILD_ID, 0, 0, 0f, 0f,
				spalten * PIXEL, zeilen * PIXEL, spalten, zeilen, spalten, zeilen);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mausX, int mausY, float delta) {
		kapitelbalken(g);
		long ms = Util.getMillis() - seiteStart;
		if (ms >= 0) {
			SeitenMaler.malen(g, font, width, height, seiten.get(aktuell), ms, mausX, mausY);
		}
	}

	private void kapitelbalken(GuiGraphicsExtractor g) {
		int anzahl = seiten.size();
		if (anzahl < 2) return;

		int kapitel = 1;
		for (int i = 1; i < anzahl; i++) {
			if (neuesKapitel(i - 1, i)) kapitel++;
		}

		int stueck = (width - 16) / kapitel;
		int start = 0;
		for (int k = 0; k < kapitel; k++) {
			int ende = start + 1;
			while (ende < anzahl && !neuesKapitel(ende - 1, ende)) ende++;

			int x = 8 + k * stueck;
			int breite = stueck - 4;
			int gesehen = Math.clamp(aktuell - start + 1, 0, ende - start);
			g.fill(x, 8, x + breite, 12, 0xFF0B0B2E);
			g.fill(x, 8, x + breite * gesehen / (ende - start), 12, 0xFFFFFFFF);
			start = ende;
		}
	}

	private boolean neuesKapitel(int von, int nach) {
		return !seiten.get(von).kapitel().equals(seiten.get(nach).kapitel());
	}

	private boolean wechselLaeuft() {
		return alteFarben != null && Util.getMillis() - wechselStart < WECHSEL_MS;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doppelklick) {
		weiter();
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isRight() || event.isSelection()) {
			weiter();
			return true;
		}
		if (event.isLeft()) {
			if (geladen && !wechselLaeuft() && aktuell > 0) seiteZeigen(aktuell - 1);
			return true;
		}
		return super.keyPressed(event);
	}

	private void weiter() {
		if (!geladen || wechselLaeuft()) return;

		int dauer = SeitenMaler.dauer(seiten.get(aktuell));
		if (Util.getMillis() - seiteStart < dauer) {
			seiteStart = Util.getMillis() - dauer;
			return;
		}

		if (aktuell + 1 >= seiten.size()) {
			onClose();
			return;
		}
		seiteZeigen(aktuell + 1);
	}

	private void seiteZeigen(int ziel) {
		long jetzt = Util.getMillis();
		seiteStart = jetzt;
		if (neuesKapitel(aktuell, ziel)) {
			alteFarben = seiten.get(aktuell).farben();
			wechselStart = jetzt;
			seiteStart = jetzt + WECHSEL_MS / 2;
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING, 1f));
		}
		if (seiten.get(ziel).kapitel().equals(Kapitel.FREIGESCHALTET)) {
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f));
		}
		aktuell = ziel;
		gehoert = 0;
	}

	@Override
	public boolean isPauseScreen() {
		return geladen;
	}
}
