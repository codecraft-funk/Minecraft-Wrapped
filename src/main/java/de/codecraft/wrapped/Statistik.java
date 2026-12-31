package de.codecraft.wrapped;

import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.stats.StatsCounter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class Statistik {
	record Treffer<T>(T ding, int anzahl) {}

	private final StatsCounter stats;

	Statistik(StatsCounter stats) {
		this.stats = stats;
	}

	int wert(Identifier name) {
		return stats.getValue(Stats.CUSTOM.get(name));
	}

	int spielzeit() {
		return wert(Stats.PLAY_TIME);
	}

	<T> int anzahl(StatType<T> art, T ding) {
		return stats.getValue(art.get(ding));
	}

	<T> Treffer<T> rekord(StatType<T> art, Predicate<T> erlaubt) {
		T sieger = null;
		int rekord = 0;
		for (T ding : art.getRegistry()) {
			int anzahl = anzahl(art, ding);
			if (anzahl > rekord && erlaubt.test(ding)) {
				rekord = anzahl;
				sieger = ding;
			}
		}
		return sieger == null ? null : new Treffer<>(sieger, rekord);
	}

	<T> List<Treffer<T>> top3(StatType<T> art, Predicate<T> erlaubt) {
		List<Treffer<T>> liste = new ArrayList<>();
		Set<T> schonDrin = new HashSet<>();
		for (int platz = 1; platz <= 3; platz++) {
			Treffer<T> treffer = rekord(art, ding -> erlaubt.test(ding) && !schonDrin.contains(ding));
			if (treffer == null) break;
			liste.add(treffer);
			schonDrin.add(treffer.ding());
		}
		return liste;
	}

	<T> long summe(StatType<T> art) {
		long summe = 0;
		for (T ding : art.getRegistry()) {
			summe += anzahl(art, ding);
		}
		return summe;
	}
}
