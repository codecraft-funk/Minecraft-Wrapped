package de.codecraft.wrapped;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

record Erfolge(int geschafft, List<Seite.Zeile> alsNaechstes) {
	private record Offen(DisplayInfo info, AdvancementProgress stand) {}

	static Erfolge auswerten(Map<AdvancementHolder, AdvancementProgress> fortschritte) {
		int geschafft = 0;
		List<Offen> offen = new ArrayList<>();

		for (var eintrag : fortschritte.entrySet()) {
			DisplayInfo info = eintrag.getKey().value().display().orElse(null);
			if (info == null) continue;
			if (eintrag.getValue().isDone()) {
				geschafft++;
			} else if (!info.hidden()) {
				offen.add(new Offen(info, eintrag.getValue()));
			}
		}

		offen.sort(Comparator.comparingDouble((Offen o) -> o.stand().getPercent()).reversed());

		List<Seite.Zeile> zeilen = offen.stream().limit(3).map(o -> {
			var text = o.stand().getProgressText();
			return new Seite.Zeile(o.info().icon().create(), o.info().title().getString(),
					text == null ? "offen" : text.getString(), false);
		}).toList();
		return new Erfolge(geschafft, zeilen);
	}
}
