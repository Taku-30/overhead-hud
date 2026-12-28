package com.overheadhud;

import java.util.HashMap;
import java.util.Map;
import net.runelite.client.game.ItemEquipmentStats;

/** Damage type of the selected combat option. Tables follow the OSRS Wiki's combat styles. */
enum AttackType
{
	STAB("Stab", 6591, 1), // white dagger
	SLASH("Slash", 6611, 1), // white scimitar
	CRUSH("Crush", 6613, 1), // white warhammer
	LIGHT("Light", 808, 1), // steel dart
	STANDARD("Standard", 886, 5), // steel arrows
	HEAVY("Heavy", 9141, 5), // steel bolts
	MAGIC("Magic", -1, 0); // Magic skill icon

	/** The Magic icon of the game's skill tab. */
	static final int MAGIC_SPRITE = 202;

	/** Combat options 5 and 6 are autocasting. */
	private static final int AUTOCAST = 4;
	/** One letter per combat option: sTab, Slash, Crush, Light, staNdard, Heavy, Magic, or - when there is none. */
	private static final Map<Integer, String> BY_CATEGORY = new HashMap<>();

	static
	{
		BY_CATEGORY.put(0, "CC-C"); // unarmed
		BY_CATEGORY.put(1, "SSCS"); // axe
		BY_CATEGORY.put(2, "CC-C"); // blunt
		BY_CATEGORY.put(3, "NN-N"); // bow
		BY_CATEGORY.put(4, "SSTS"); // claw
		BY_CATEGORY.put(5, "HH-H"); // crossbow
		BY_CATEGORY.put(6, "SNM-"); // salamander
		BY_CATEGORY.put(7, "HH-H"); // chinchompas
		BY_CATEGORY.put(8, "-C--"); // gun
		BY_CATEGORY.put(9, "SSTS"); // slash sword
		BY_CATEGORY.put(10, "SSCS"); // 2h sword
		BY_CATEGORY.put(11, "TTCT"); // pickaxe
		BY_CATEGORY.put(12, "TS-T"); // polearm
		BY_CATEGORY.put(13, "CC-C"); // polestaff
		BY_CATEGORY.put(14, "SSCS"); // scythe
		BY_CATEGORY.put(15, "TSCT"); // spear
		BY_CATEGORY.put(16, "CCTC"); // spiked
		BY_CATEGORY.put(17, "TTST"); // stab sword
		BY_CATEGORY.put(18, "CC-C"); // staff
		BY_CATEGORY.put(19, "LL-L"); // thrown
		BY_CATEGORY.put(20, "SS-S"); // whip
		BY_CATEGORY.put(21, "TS-C"); // bladed staff
	}

	final String label;
	/** Item whose picture stands for the type, or -1 for the Magic skill icon. */
	final int iconItem;
	/** Arrows and bolts look like a bundle from five upwards. */
	final int iconQuantity;

	AttackType(String label, int iconItem, int iconQuantity)
	{
		this.label = label;
		this.iconItem = iconItem;
		this.iconQuantity = iconQuantity;
	}

	/** Null when the option does not attack. Categories missing from the table use the weapon's best attack bonus. */
	static AttackType of(int category, int option, ItemEquipmentStats weapon)
	{
		if (option >= AUTOCAST)
		{
			return MAGIC;
		}
		String options = BY_CATEGORY.get(category);
		if (options == null)
		{
			return best(weapon);
		}
		switch (options.charAt(Math.max(0, option)))
		{
			case 'T':
				return STAB;
			case 'S':
				return SLASH;
			case 'C':
				return CRUSH;
			case 'L':
				return LIGHT;
			case 'N':
				return STANDARD;
			case 'H':
				return HEAVY;
			case 'M':
				return MAGIC;
			default:
				return null;
		}
	}

	private static AttackType best(ItemEquipmentStats w)
	{
		if (w == null)
		{
			return CRUSH;
		}
		int[] bonuses = {w.getAstab(), w.getAslash(), w.getAcrush(), w.getArange(), w.getAmagic()};
		int best = 0;
		for (int i = 1; i < bonuses.length; i++)
		{
			if (bonuses[i] > bonuses[best])
			{
				best = i;
			}
		}
		return new AttackType[]{STAB, SLASH, CRUSH, STANDARD, MAGIC}[best];
	}
}
