package fi.larp.cosmetics;

import java.util.ArrayList;
import java.util.List;

/** All selectable styles. First entry of each list is the default. */
public final class Variants {
	public static final List<String> CAPES = List.of("galaxy", "flame", "ocean", "mono");
	public static final List<String> HATS = List.of("crown", "tophat", "wizard", "halo", "horns");
	public static final List<String> WINGS = List.of("angel", "demon");
	public static final List<String> AURAS = List.of("flame", "soul", "stars", "ender", "enchant");
	public static final List<String> KNIVES = List.of("karambit", "butterfly", "bayonet");
	public static final List<String> FINISHES = List.of("steel", "fade", "crimson", "gold");

	private Variants() {
	}

	/** Next value in the list; "none" is part of the cycle. */
	public static String cycle(List<String> options, String current) {
		List<String> all = new ArrayList<>();
		all.add("none");
		all.addAll(options);
		int i = all.indexOf(current);
		return all.get((i + 1) % all.size());
	}

	/** Valid id or null ("none"/unknown -> null). */
	public static String valid(List<String> options, String id) {
		return id != null && options.contains(id) ? id : null;
	}
}
