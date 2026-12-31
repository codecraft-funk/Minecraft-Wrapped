package de.codecraft.wrapped;

import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.LongFunction;

record Geheimfakt(Item icon, Identifier stat, String aufgabe, String name, LongFunction<String> format) {
	static final List<Geheimfakt> ALLE = List.of(
			strecke(Items.ELYTRA, Stats.AVIATE_ONE_CM, "Flieg mit einer Elytra", "Mit Elytra geflogen"),
			strecke(Items.OAK_BOAT, Stats.BOAT_ONE_CM, "Fahr mit einem Boot", "Boot gefahren"),
			strecke(Items.MINECART, Stats.MINECART_ONE_CM, "Fahr mit einer Lore", "Lore gefahren"),
			strecke(Items.SADDLE, Stats.HORSE_ONE_CM, "Reite auf einem Pferd", "Auf Pferden geritten"),
			strecke(Items.CARROT_ON_A_STICK, Stats.PIG_ONE_CM, "Reite auf einem Schwein", "Auf Schweinen geritten"),
			strecke(Items.WARPED_FUNGUS_ON_A_STICK, Stats.STRIDER_ONE_CM, "Reite auf einem Schreiter", "Auf Schreitern geritten"),
			anzahl(Items.FISHING_ROD, Stats.FISH_CAUGHT, "Fang einen Fisch", "Fische gefangen"),
			anzahl(Items.WHEAT, Stats.ANIMALS_BRED, "Vermehre zwei Tiere", "Tiere vermehrt"),
			anzahl(Items.EMERALD, Stats.TRADED_WITH_VILLAGER, "Handel mit einem Dorfbewohner", "Mit Dorfbewohnern gehandelt"),
			anzahl(Items.ENCHANTING_TABLE, Stats.ENCHANT_ITEM, "Verzaubere ein Item", "Items verzaubert"),
			anzahl(Items.BED.pick(DyeColor.RED), Stats.SLEEP_IN_BED, "Schlaf in einem Bett", "Im Bett geschlafen"),
			anzahl(Items.CAKE, Stats.EAT_CAKE_SLICE, "Iss ein Stück Kuchen", "Kuchenstücke gegessen"),
			anzahl(Items.JUKEBOX, Stats.PLAY_RECORD, "Spiel eine Schallplatte ab", "Schallplatten abgespielt"),
			anzahl(Items.BELL, Stats.BELL_RING, "Läute eine Glocke", "Glocken geläutet"),
			anzahl(Items.TARGET, Stats.TARGET_HIT, "Triff einen Zielblock", "Zielblöcke getroffen"),
			anzahl(Items.NOTE_BLOCK, Stats.TUNE_NOTEBLOCK, "Stimm einen Notenblock", "Notenblöcke gestimmt"),
			anzahl(Items.FLOWER_POT, Stats.POT_FLOWER, "Topf eine Blume ein", "Blumen eingetopft"),
			anzahl(Items.OMINOUS_BOTTLE, Stats.RAID_WIN, "Gewinn einen Überfall", "Überfälle gewonnen"),
			new Geheimfakt(Items.SHIELD, Stats.DAMAGE_BLOCKED_BY_SHIELD,
					"Block einen Angriff mit dem Schild", "Mit Schild geblockt", Text::herzen));

	private static Geheimfakt strecke(Item icon, Identifier stat, String aufgabe, String name) {
		return new Geheimfakt(icon, stat, aufgabe, name, Text::strecke);
	}

	private static Geheimfakt anzahl(Item icon, Identifier stat, String aufgabe, String name) {
		return new Geheimfakt(icon, stat, aufgabe, name, Text::zahl);
	}

	boolean geschafft(Statistik s) {
		return s.wert(stat) > 0;
	}

	static List<Geheimfakt> offene(Statistik s) {
		return ALLE.stream().filter(fakt -> !fakt.geschafft(s)).toList();
	}
}
