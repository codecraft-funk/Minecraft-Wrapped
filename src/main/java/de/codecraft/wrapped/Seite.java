package de.codecraft.wrapped;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;

record Seite(Verlauf.Farben farben, String kapitel, String titel,
			 List<Zeile> zeilen, String spruch, LivingEntity mob) {

	record Zeile(ItemStack icon, String name, String wert, boolean leer) {
		static Zeile von(ItemLike icon, String name, String wert, long anzahl) {
			return new Zeile(new ItemStack(icon), name, wert, anzahl == 0);
		}
	}

	static Seite liste(Verlauf.Farben farben, String kapitel, String titel, String spruch, List<Zeile> zeilen) {
		List<Zeile> mitDaten = zeilen.stream().filter(zeile -> !zeile.leer()).toList();
		return new Seite(farben, kapitel, titel, mitDaten, spruch, null);
	}

	static Seite gross(Verlauf.Farben farben, String kapitel, Zeile zeile, String spruch, LivingEntity mob) {
		return new Seite(farben, kapitel, null, List.of(zeile), spruch, mob);
	}

	boolean istGross() {
		return titel == null;
	}

	String id() {
		return kapitel + "/" + (istGross() ? zeilen.getFirst().name() : titel);
	}

	boolean istLeer() {
		return zeilen.stream().allMatch(Zeile::leer);
	}
}
