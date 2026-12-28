package com.overheadhud;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Special attack cost by weapon name. This is a hand written first list: check it against the wiki and add
 * what is missing. The longest matching start of the name wins, so "(p++)" and similar endings are covered.
 */
final class SpecCosts
{
	private static final Map<String, Integer> COSTS = new HashMap<>();

	static
	{
		add(10, "rune thrownaxe");
		add(25, "dragon dagger", "dragon longsword", "dragon mace", "dragon spear", "dragon knife",
			"dragon thrownaxe", "abyssal dagger", "osmumten's fang", "vesta's longsword", "rune claws",
			"scorching bow", "purging staff");
		add(30, "dragon halberd", "crystal halberd", "burning claws");
		add(35, "magic longbow", "magic comp bow", "statius's warhammer");
		add(40, "dragon sword");
		add(50, "abyssal whip", "abyssal tentacle", "abyssal bludgeon", "dragon claws", "dragon warhammer",
			"elder maul", "armadyl godsword", "bandos godsword", "saradomin godsword", "zamorak godsword",
			"ancient godsword", "voidwaker", "toxic blowpipe", "blazing blowpipe", "magic shortbow (i)",
			"armadyl crossbow", "accursed sceptre", "webweaver bow", "ursine chainmace", "arclight",
			"emberlight", "darklight", "vesta's spear", "barrelchest anchor", "dinh's bulwark",
			"tonalztics of ralos", "noxious halberd");
		add(55, "dragon scimitar", "magic shortbow", "dark bow", "volatile nightmare staff",
			"eldritch nightmare staff");
		add(60, "granite maul", "granite hammer", "dragon 2h sword", "dragon crossbow");
		add(65, "light ballista", "heavy ballista", "saradomin's blessed sword");
		add(75, "zaryte crossbow", "bone dagger", "dorgeshuun crossbow", "brine sabre");
		add(100, "saradomin sword", "dragon battleaxe", "dragon axe", "dragon pickaxe", "dragon harpoon",
			"infernal axe", "infernal pickaxe", "infernal harpoon", "crystal axe", "crystal pickaxe",
			"crystal harpoon", "staff of the dead", "toxic staff of the dead", "staff of light",
			"staff of balance", "ancient mace", "excalibur", "seercull");
	}

	private SpecCosts()
	{
	}

	private static void add(int cost, String... names)
	{
		for (String name : names)
		{
			COSTS.put(name, cost);
		}
	}

	/** Cost in percent, or 0 when the weapon has no known special attack. */
	static int forWeapon(String name)
	{
		if (name == null)
		{
			return 0;
		}
		String lower = name.toLowerCase(Locale.ENGLISH);
		int best = 0;
		int cost = 0;
		for (Map.Entry<String, Integer> e : COSTS.entrySet())
		{
			if (e.getKey().length() > best && lower.startsWith(e.getKey()))
			{
				best = e.getKey().length();
				cost = e.getValue();
			}
		}
		return cost;
	}
}
