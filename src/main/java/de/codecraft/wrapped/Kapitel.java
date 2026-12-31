package de.codecraft.wrapped;

import de.codecraft.wrapped.Seite.Zeile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

final class Kapitel {
	static final Verlauf.Farben BLAU = new Verlauf.Farben(0xFF2350E8, 0xFFDE70F0, Verlauf.Form.WELLE);
	static final Verlauf.Farben LILA = new Verlauf.Farben(0xFF5C28BE, 0xFFFF82E1, Verlauf.Form.RINGE);
	static final Verlauf.Farben PETROL = new Verlauf.Farben(0xFF0E5C8C, 0xFF3EF0F0, Verlauf.Form.STREIFEN);
	static final Verlauf.Farben GRUEN = new Verlauf.Farben(0xFF0A6955, 0xFF78EB96, Verlauf.Form.AUFSTEIGEND);
	static final Verlauf.Farben ROT = new Verlauf.Farben(0xFFA52846, 0xFFFFA55A, Verlauf.Form.RINGE);
	static final Verlauf.Farben GOLD = new Verlauf.Farben(0xFF8A4B08, 0xFFFFD24A, Verlauf.Form.WELLE);
	static final Verlauf.Farben NACHT = new Verlauf.Farben(0xFF1B2A6B, 0xFFFFC24A, Verlauf.Form.AUFSTEIGEND);

	private static final Set<Block> LANGWEILIG = Set.of(
			Blocks.DIRT, Blocks.STONE, Blocks.COBBLESTONE,
			Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE, Blocks.NETHERRACK);

	static final String FREIGESCHALTET = "Fact freigeschaltet";
	private static final int ANZAHL_FACTS = 6;
	private static final int MAX_PRO_KAPITEL = 2;
	private static final long EIFFELTURM_CM = 33_000;
	private static final long MARATHON_CM = 4_219_500;

	private final Statistik s;
	private final Function<EntityType<?>, LivingEntity> mobErsteller;
	private final List<Seite> pool = new ArrayList<>();

	private Kapitel(Statistik s, Function<EntityType<?>, LivingEntity> mobErsteller) {
		this.s = s;
		this.mobErsteller = mobErsteller;
	}

	static List<Seite> bauen(Statistik s, Erfolge erfolge, String spieler,
							 Function<EntityType<?>, LivingEntity> mobErsteller,
							 Random zufall, Set<String> zuletzt, List<Geheimfakt> vorherOffen) {
		Kapitel k = new Kapitel(s, mobErsteller);
		k.zeit();
		k.strecke();
		k.bloeckeUndItems();
		k.kampf();
		k.alltag();
		k.erfolge(erfolge);
		k.fazit();

		List<Seite> seiten = new ArrayList<>();
		seiten.add(textSeite(BLAU, "Minecraft Wrapped", "Dein Leben in dieser Welt", "Wrapped", "Klicken zum Starten"));
		for (Geheimfakt fakt : vorherOffen) {
			if (fakt.geschafft(s)) seiten.add(k.freigeschaltet(fakt));
		}
		seiten.addAll(k.zufaelligeFacts(zufall, zuletzt));
		seiten.add(k.karte(spieler));
		seiten.add(k.geheimerFact(zufall));
		return seiten;
	}

	private List<Seite> zufaelligeFacts(Random zufall, Set<String> zuletzt) {
		List<Seite> gemischt = new ArrayList<>(pool);
		Collections.shuffle(gemischt, zufall);
		gemischt.sort(Comparator.comparing(seite -> zuletzt.contains(seite.id())));

		List<Seite> auswahl = new ArrayList<>();
		Map<String, Integer> proKapitel = new HashMap<>();
		for (Seite seite : gemischt) {
			if (auswahl.size() == ANZAHL_FACTS) break;
			if (proKapitel.merge(seite.kapitel(), 1, Integer::sum) <= MAX_PRO_KAPITEL) auswahl.add(seite);
		}
		for (Seite seite : gemischt) {
			if (auswahl.size() == ANZAHL_FACTS) break;
			if (!auswahl.contains(seite)) auswahl.add(seite);
		}

		zuletzt.clear();
		for (Seite seite : auswahl) zuletzt.add(seite.id());
		return auswahl;
	}

	private Seite freigeschaltet(Geheimfakt fakt) {
		int wert = s.wert(fakt.stat());
		return Seite.gross(NACHT, FREIGESCHALTET,
				Zeile.von(fakt.icon(), fakt.name(), fakt.format().apply(wert), wert),
				"Den hattest du beim letzten Mal noch nicht.", null);
	}

	private Seite geheimerFact(Random zufall) {
		List<Geheimfakt> offen = Geheimfakt.offene(s);
		int alle = Geheimfakt.ALLE.size();
		if (offen.isEmpty()) {
			return Seite.gross(NACHT, "Geheimer Fact",
					Zeile.von(Items.NETHER_STAR, "Du hast alle freigeschaltet", alle + " von " + alle, 1),
					"Mehr geht nicht.", null);
		}
		Geheimfakt fakt = offen.get(zufall.nextInt(offen.size()));
		return Seite.gross(NACHT, "Geheimer Fact",
				Zeile.von(fakt.icon(), "So schaltest du ihn frei", fakt.aufgabe(), 1),
				(alle - offen.size()) + " von " + alle + " Facts freigeschaltet", null);
	}

	static Seite textSeite(Verlauf.Farben farben, String kapitel, String oben, String gross, String unten) {
		return Seite.gross(farben, kapitel, new Zeile(ItemStack.EMPTY, oben, gross, false), unten, null);
	}

	private void zeit() {
		int spielzeit = s.spielzeit();
		int tage = spielzeit / 20 / 60 / 60 / 24;
		dazu(Seite.gross(LILA, "Zeit",
				Zeile.von(Items.CLOCK, "Du hast gespielt", Text.spielzeit(spielzeit), spielzeit),
				tage >= 2 ? "Das sind " + Text.zahl(tage) + " ganze Tage."
						: tage == 1 ? "Das ist ein ganzer Tag."
						: "Da geht noch was.", null));

		int prozent = schleichProzent();
		dazu(Seite.liste(LILA, "Zeit", "Und dabei",
				prozent >= 15 ? "Wovor hast du Angst?"
						: prozent >= 5 ? "Ganz schön vorsichtig."
						: "Du rennst einfach rein.",
				List.of(
						Zeile.von(Items.LEATHER_BOOTS, "Geschlichen", schleichText(), s.wert(Stats.CROUCH_TIME)),
						Zeile.von(Items.TOTEM_OF_UNDYING, "Seit dem letzten Tod",
								Text.dauer(s.wert(Stats.TIME_SINCE_DEATH)), s.wert(Stats.DEATHS)),
						Zeile.von(Items.BED.pick(DyeColor.RED), "Seit dem letzten Schlafen",
								Text.dauer(s.wert(Stats.TIME_SINCE_REST)), geschlafen()),
						anzahl(Items.OAK_DOOR, "Spiel verlassen", Stats.LEAVE_GAME))));
	}

	private void strecke() {
		long zuFuss = (long) s.wert(Stats.WALK_ONE_CM) + s.wert(Stats.SPRINT_ONE_CM) + s.wert(Stats.CROUCH_ONE_CM);
		long marathons = zuFuss / MARATHON_CM;
		dazu(Seite.liste(PETROL, "Strecke", "Aus eigener Kraft",
				marathons >= 2 ? "Zu Fuß sind das " + Text.zahl(marathons) + " Marathons."
						: marathons == 1 ? "Zu Fuß ist das ein ganzer Marathon."
						: "Zu Fuß insgesamt " + Text.strecke(zuFuss) + ".",
				List.of(
						weg(Items.LEATHER_BOOTS, "Gelaufen", Stats.WALK_ONE_CM),
						weg(Items.SUGAR, "Gesprintet", Stats.SPRINT_ONE_CM),
						weg(Items.FEATHER, "Geschlichen", Stats.CROUCH_ONE_CM),
						weg(Items.COD, "Geschwommen", Stats.SWIM_ONE_CM),
						weg(Items.LADDER, "Geklettert", Stats.CLIMB_ONE_CM),
						weg(Items.ANVIL, "Gefallen", Stats.FALL_ONE_CM))));

		dazu(Seite.liste(PETROL, "Strecke", "Mit Fahrzeug und Tier", "Laufen ist ja auch anstrengend.",
				List.of(
						weg(Items.ELYTRA, "Elytra", Stats.AVIATE_ONE_CM),
						weg(Items.OAK_BOAT, "Boot", Stats.BOAT_ONE_CM),
						weg(Items.MINECART, "Lore", Stats.MINECART_ONE_CM),
						weg(Items.SADDLE, "Pferd", Stats.HORSE_ONE_CM),
						weg(Items.CARROT_ON_A_STICK, "Schwein", Stats.PIG_ONE_CM),
						weg(Items.WARPED_FUNGUS_ON_A_STICK, "Schreiter", Stats.STRIDER_ONE_CM))));

		int spruenge = s.wert(Stats.JUMP);
		dazu(Seite.gross(PETROL, "Strecke",
				Zeile.von(Items.RABBIT_FOOT, "Du bist gesprungen", Text.mal(spruenge), spruenge),
				"Beintag? Jeden Tag.", null));
	}

	private void bloeckeUndItems() {
		topSeite("Am meisten abgebaut", "Insgesamt " + Text.zahl(s.summe(Stats.BLOCK_MINED)) + " Blöcke.",
				Stats.BLOCK_MINED, block -> true);
		topSeite("Am meisten gesetzt", "Platz 1 ist dein Lieblingsblock.", Stats.ITEM_USED, Kapitel::istBaublock);
		topSeite("Am meisten hergestellt", "Die Werkbank glüht.", Stats.ITEM_CRAFTED, item -> true);
		topSeite("Am meisten aufgehoben", "Alles meins.", Stats.ITEM_PICKED_UP, item -> true);
		topSeite("Am meisten weggeworfen", "Kann weg.", Stats.ITEM_DROPPED, item -> true);
		topSeite("Kaputt gemacht", "Reparieren wäre auch gegangen.", Stats.ITEM_BROKEN, item -> true);
		topSeite("Dein Lieblingsessen", "Mahlzeit!", Stats.ITEM_USED, Kapitel::istEssen);
	}

	private void kampf() {
		int tode = s.wert(Stats.DEATHS);
		int kills = s.wert(Stats.MOB_KILLS);
		dazu(Seite.liste(ROT, "Kampf", "Du gegen die Mobs",
				kills >= tode ? "Du liegst vorne." : "Die Mobs liegen vorne.",
				List.of(
						anzahl(Items.IRON_SWORD, "Mobs besiegt", Stats.MOB_KILLS),
						anzahl(Items.SKELETON_SKULL, "Gestorben", Stats.DEATHS))));

		List<Zeile> opfer = new ArrayList<>();
		for (var treffer : s.top3(Stats.ENTITY_KILLED, typ -> true)) {
			opfer.add(Zeile.von(spawnEi(treffer.ding()), treffer.ding().getDescription().getString(),
					Text.mal(treffer.anzahl()), treffer.anzahl()));
		}
		dazu(Seite.liste(ROT, "Kampf", "Am häufigsten besiegt", "Die haben Angst vor dir.", opfer));

		var feind = s.rekord(Stats.ENTITY_KILLED_BY, typ -> true);
		if (feind != null) {
			dazu(Seite.gross(ROT, "Kampf",
					Zeile.von(Items.SKELETON_SKULL, "Dein Erzfeind", feind.ding().getDescription().getString(), 1),
					"Hat dich " + Text.mal(feind.anzahl()) + " erledigt.", mobErsteller.apply(feind.ding())));
		}

		dazu(Seite.liste(ROT, "Kampf", "Schaden", "Aua.",
				List.of(
						schaden(Items.DIAMOND_SWORD, "Ausgeteilt", Stats.DAMAGE_DEALT),
						schaden(Items.REDSTONE, "Eingesteckt", Stats.DAMAGE_TAKEN),
						schaden(Items.SHIELD, "Mit Schild geblockt", Stats.DAMAGE_BLOCKED_BY_SHIELD))));

		dazu(Seite.liste(ROT, "Kampf", "Große Kämpfe", "Respekt.",
				List.of(
						anzahl(Items.PLAYER_HEAD, "Spieler besiegt", Stats.PLAYER_KILLS),
						anzahl(Items.OMINOUS_BOTTLE, "Überfälle gewonnen", Stats.RAID_WIN))));
	}

	private void alltag() {
		dazu(Seite.liste(GOLD, "Alltag", "Zu Hause", "Zu Hause ist es am schönsten.",
				List.of(
						anzahl(Items.CHEST, "Truhen geöffnet", Stats.OPEN_CHEST),
						Zeile.von(Items.BED.pick(DyeColor.RED), "Im Bett geschlafen", Text.zahl(geschlafen()), geschlafen()),
						anzahl(Items.ENCHANTING_TABLE, "Items verzaubert", Stats.ENCHANT_ITEM))));

		dazu(Seite.liste(GOLD, "Alltag", "Tiere", "Fleißig, fleißig.",
				List.of(
						anzahl(Items.FISHING_ROD, "Fische gefangen", Stats.FISH_CAUGHT),
						anzahl(Items.WHEAT, "Tiere vermehrt", Stats.ANIMALS_BRED))));

		int geredet = s.wert(Stats.TALKED_TO_VILLAGER);
		int gehandelt = s.wert(Stats.TRADED_WITH_VILLAGER);
		dazu(Seite.liste(GOLD, "Alltag", "Dorfbewohner",
				geredet > gehandelt ? "Hrmm. Nur gucken, nicht kaufen?" : "Hrmm. Beste Kundschaft.",
				List.of(
						anzahl(Items.VILLAGER_SPAWN_EGG, "Geredet", Stats.TALKED_TO_VILLAGER),
						anzahl(Items.EMERALD, "Gehandelt", Stats.TRADED_WITH_VILLAGER))));

		dazu(Seite.liste(GOLD, "Alltag", "Party", "Klingt nach einem guten Abend.",
				List.of(
						anzahl(Items.CAKE, "Kuchenstücke gegessen", Stats.EAT_CAKE_SLICE),
						anzahl(Items.JUKEBOX, "Schallplatten abgespielt", Stats.PLAY_RECORD),
						anzahl(Items.BELL, "Glocken geläutet", Stats.BELL_RING))));

		dazu(Seite.liste(GOLD, "Alltag", "Kleinigkeiten", "Auch das zählt Minecraft mit.",
				List.of(
						anzahl(Items.TARGET, "Zielblöcke getroffen", Stats.TARGET_HIT),
						anzahl(Items.NOTE_BLOCK, "Notenblöcke gestimmt", Stats.TUNE_NOTEBLOCK),
						anzahl(Items.FLOWER_POT, "Blumen eingetopft", Stats.POT_FLOWER))));
	}

	private void erfolge(Erfolge e) {
		dazu(Seite.gross(NACHT, "Erfolge",
				Zeile.von(Items.DIAMOND, "Fortschritte geschafft", Text.zahl(e.geschafft()), e.geschafft()),
				"Weiter so.", null));
		dazu(Seite.liste(NACHT, "Erfolge", "Als Nächstes dran", "Da fehlt noch was.", e.alsNaechstes()));
	}

	private void fazit() {
		int spielzeit = s.spielzeit();
		double stunden = spielzeit / 72_000.0;
		int tode = s.wert(Stats.DEATHS);
		long gefallen = s.wert(Stats.FALL_ONE_CM);

		dazu(Seite.liste(BLAU, "Fazit", "Umgerechnet", "Mathe kann auch Spaß machen.",
				List.of(
						Zeile.von(Items.CLOCK, "Spielzeit in Tagen", Text.komma(stunden / 24, 1), spielzeit),
						Zeile.von(Items.SKELETON_SKULL, "Tode pro Stunde",
								Text.komma(stunden == 0 ? 0 : tode / stunden, 2), tode),
						Zeile.von(Items.ANVIL, "Vom Eiffelturm gefallen",
								Text.komma((double) gefallen / EIFFELTURM_CM, 1) + "-mal", gefallen))));

		dazu(spielertyp());
	}

	private Seite karte(String spieler) {
		int tode = s.wert(Stats.DEATHS);
		var block = s.rekord(Stats.ITEM_USED, Kapitel::istBaublock);
		var essen = s.rekord(Stats.ITEM_USED, Kapitel::istEssen);
		var feind = s.rekord(Stats.ENTITY_KILLED_BY, typ -> true);
		List<Zeile> karte = new ArrayList<>();
		karte.add(Zeile.von(Items.CLOCK, "Spielzeit", Text.spielzeit(s.spielzeit()), s.spielzeit()));
		karte.add(Zeile.von(Items.LEATHER_BOOTS, "Geschlichen", schleichProzent() + " %", schleichProzent()));
		if (block != null) karte.add(Zeile.von(block.ding(), "Lieblingsblock", name(block.ding()), 1));
		if (essen != null) karte.add(Zeile.von(essen.ding(), "Lieblingsessen", name(essen.ding()), 1));
		if (feind != null) karte.add(Zeile.von(spawnEi(feind.ding()), "Erzfeind", feind.ding().getDescription().getString(), 1));
		karte.add(Zeile.von(Items.TOTEM_OF_UNDYING, "Tode", Text.zahl(tode), tode));
		return Seite.liste(LILA, "Minecraft Wrapped", spieler, "F2 für den Screenshot", karte);
	}

	private Seite spielertyp() {
		long graben = s.summe(Stats.BLOCK_MINED);
		long bauen = 0;
		for (Item item : Stats.ITEM_USED.getRegistry()) {
			if (item instanceof BlockItem) bauen += s.anzahl(Stats.ITEM_USED, item);
		}
		long kaempfen = 15L * s.wert(Stats.MOB_KILLS);
		long reisen = ((long) s.wert(Stats.WALK_ONE_CM) + s.wert(Stats.SPRINT_ONE_CM)
				+ s.wert(Stats.AVIATE_ONE_CM) + s.wert(Stats.BOAT_ONE_CM) + s.wert(Stats.HORSE_ONE_CM)) / 1000;
		long meiste = Math.max(Math.max(graben, bauen), Math.max(kaempfen, reisen));

		if (meiste == graben) return typ(Items.DIAMOND_PICKAXE, "Maulwurf", "Du gräbst lieber, als die Sonne zu sehen.", meiste);
		if (meiste == bauen) return typ(Items.BRICKS, "Biber", "Du baust. Immer.", meiste);
		if (meiste == kaempfen) return typ(Items.DIAMOND_SWORD, "Mob-Schreck", "Creeper wechseln die Straßenseite.", meiste);
		return typ(Items.COMPASS, "Weltenbummler", "Zu Hause ist, wo der Kompass hinzeigt.", meiste);
	}

	private static Seite typ(ItemLike icon, String name, String spruch, long wert) {
		return Seite.gross(BLAU, "Fazit", Zeile.von(icon, "Dein Spielertyp", name, wert), spruch, null);
	}

	private void dazu(Seite seite) {
		if (!seite.istLeer()) pool.add(seite);
	}

	private <T extends ItemLike> void topSeite(String titel, String spruch, StatType<T> art, Predicate<T> erlaubt) {
		List<Zeile> zeilen = new ArrayList<>();
		for (var treffer : s.top3(art, erlaubt)) {
			zeilen.add(Zeile.von(treffer.ding(), name(treffer.ding()), Text.mal(treffer.anzahl()), treffer.anzahl()));
		}
		dazu(Seite.liste(GRUEN, "Blöcke und Items", titel, spruch, zeilen));
	}

	private Zeile anzahl(ItemLike icon, String name, Identifier stat) {
		return Zeile.von(icon, name, Text.zahl(s.wert(stat)), s.wert(stat));
	}

	private Zeile weg(ItemLike icon, String name, Identifier stat) {
		return Zeile.von(icon, name, Text.strecke(s.wert(stat)), s.wert(stat));
	}

	private Zeile schaden(ItemLike icon, String name, Identifier stat) {
		return Zeile.von(icon, name, Text.herzen(s.wert(stat)), s.wert(stat));
	}

	private int geschlafen() {
		return s.wert(Stats.SLEEP_IN_BED) + s.wert(Stats.SLEEP_IN_STRAW_BED);
	}

	private int schleichProzent() {
		return s.spielzeit() == 0 ? 0 : (int) (100L * s.wert(Stats.CROUCH_TIME) / s.spielzeit());
	}

	private String schleichText() {
		return Text.dauer(s.wert(Stats.CROUCH_TIME)) + " (" + schleichProzent() + " %)";
	}

	private static String name(ItemLike ding) {
		if (ding instanceof Block block) return block.getName().getString();
		return new ItemStack(ding).getItemName().getString();
	}

	private static ItemLike spawnEi(EntityType<?> typ) {
		var ei = SpawnEggItem.byId(typ);
		return ei.isPresent() ? ei.get().value() : Items.SKELETON_SKULL;
	}

	private static boolean istEssen(Item item) {
		return new ItemStack(item).has(DataComponents.FOOD);
	}

	private static boolean istBaublock(Item item) {
		return item instanceof BlockItem blockItem
				&& !LANGWEILIG.contains(blockItem.getBlock())
				&& blockItem.getBlock().defaultBlockState()
				.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
	}
}
