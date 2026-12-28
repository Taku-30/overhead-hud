package com.overheadhud;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Special attack cost by weapon name, from the OSRS Wiki's Special attacks page (December 2026). The longest matching start of the name wins, so "(p++)" and similar endings are covered.
 */
final class SpecCosts
{
	private static final Map<String, Integer> COSTS = new HashMap<>();
	/** Granite maul with the ornate handle. It is cheaper than the normal one but may have the same name. */
	private static final Set<Integer> ORNATE_MAULS = Set.of(24225, 24227);
	private static final int ORNATE_MAUL_COST = 50;

	static
	{
		add(10, "rune thrownaxe", "rod of ivandis", "ivandis flail", "blisterwood flail", "hallowed flail");
		add(25, "dragon dagger", "dragon longsword", "dragon mace", "dragon spear", "dragon knife",
			"dragon thrownaxe", "abyssal dagger", "osmumten's fang", "vesta's longsword", "rune claws",
			"scorching bow", "purging staff", "zamorakian spear", "zamorakian hasta", "dual macuahuitl", "soulflame horn",
			"rosewood blowpipe", "crystal dagger");
		add(30, "dragon halberd", "crystal halberd", "arkan blade");
		add(35, "magic longbow", "magic comp bow", "statius's warhammer", "burning claws", "dawnbringer");
		add(40, "dragon sword");
		add(50, "abyssal whip", "abyssal tentacle", "abyssal bludgeon", "dragon claws", "dragon warhammer",
			"elder maul", "armadyl godsword", "bandos godsword", "saradomin godsword", "zamorak godsword",
			"ancient godsword", "voidwaker", "toxic blowpipe", "blazing blowpipe", "magic shortbow (i)",
			"armadyl crossbow", "accursed sceptre", "webweaver bow", "ursine chainmace", "arclight",
			"emberlight", "darklight", "vesta's spear", "barrelchest anchor", "dinh's bulwark",
			"tonalztics of ralos", "noxious halberd", "eye of ayak", "blue moon spear", "eclipse atlatl", "crimson kisten", "sunspear",
			"morrigan's throwing axe", "morrigan's javelin", "infernal tecpatl", "thunder khopesh", "the dogsword",
			"fang of the hound");
		add(55, "dragon scimitar", "magic shortbow", "dark bow", "volatile nightmare staff",
			"eldritch nightmare staff");
		add(60, "granite maul", "granite hammer", "dragon 2h sword", "dragon crossbow");
		add(65, "light ballista", "heavy ballista", "saradomin's blessed sword");
		add(75, "zaryte crossbow", "bone dagger", "dorgeshuun crossbow", "brine sabre", "keris partisan of corruption",
			"keris partisan of the sun");
		add(100, "saradomin sword", "dragon battleaxe", "dragon axe", "dragon pickaxe", "dragon harpoon",
			"infernal axe", "infernal pickaxe", "infernal harpoon", "crystal axe", "crystal pickaxe",
			"crystal harpoon", "staff of the dead", "toxic staff of the dead", "staff of light",
			"staff of balance", "ancient mace", "excalibur", "seercull", "dragon felling axe", "crystal felling axe",
			"3rd age axe", "3rd age felling axe", "3rd age pickaxe");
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

	static int forWeapon(int itemId, String name)
	{
		return ORNATE_MAULS.contains(itemId) ? ORNATE_MAUL_COST : forWeapon(name);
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
