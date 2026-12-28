package com.overheadhud;

import net.runelite.api.Prayer;

/** Prayers that can be shown above the player. Sprite ids are the lit prayer book icons in the game cache. */
public enum HudPrayer
{
	PROTECT_FROM_MELEE("Protect from Melee", Prayer.PROTECT_FROM_MELEE, 129),
	PROTECT_FROM_MISSILES("Protect from Missiles", Prayer.PROTECT_FROM_MISSILES, 128),
	PROTECT_FROM_MAGIC("Protect from Magic", Prayer.PROTECT_FROM_MAGIC, 127),
	SMITE("Smite", Prayer.SMITE, 132),
	REDEMPTION("Redemption", Prayer.REDEMPTION, 130),
	RETRIBUTION("Retribution", Prayer.RETRIBUTION, 131),
	// TODO look up the sprite id with the developer tools. The name is drawn until then.
	ZEAL("Zeal", Prayer.ZEAL, -1),
	PIETY("Piety", Prayer.PIETY, 946),
	CHIVALRY("Chivalry", Prayer.CHIVALRY, 945),
	RIGOUR("Rigour", Prayer.RIGOUR, 1420),
	DEADEYE("Deadeye", Prayer.DEADEYE, 1422),
	EAGLE_EYE("Eagle Eye", Prayer.EAGLE_EYE, 504),
	AUGURY("Augury", Prayer.AUGURY, 1421),
	// TODO confirm in game: 1423 is assumed from Deadeye being 1422
	MYSTIC_VIGOUR("Mystic Vigour", Prayer.MYSTIC_VIGOUR, 1423),
	MYSTIC_MIGHT("Mystic Might", Prayer.MYSTIC_MIGHT, 505),
	PRESERVE("Preserve", Prayer.PRESERVE, 947),
	THICK_SKIN("Thick Skin", Prayer.THICK_SKIN, 115),
	BURST_OF_STRENGTH("Burst of Strength", Prayer.BURST_OF_STRENGTH, 116),
	CLARITY_OF_THOUGHT("Clarity of Thought", Prayer.CLARITY_OF_THOUGHT, 117),
	SHARP_EYE("Sharp Eye", Prayer.SHARP_EYE, 133),
	MYSTIC_WILL("Mystic Will", Prayer.MYSTIC_WILL, 134),
	ROCK_SKIN("Rock Skin", Prayer.ROCK_SKIN, 118),
	SUPERHUMAN_STRENGTH("Superhuman Strength", Prayer.SUPERHUMAN_STRENGTH, 119),
	IMPROVED_REFLEXES("Improved Reflexes", Prayer.IMPROVED_REFLEXES, 120),
	HAWK_EYE("Hawk Eye", Prayer.HAWK_EYE, 502),
	MYSTIC_LORE("Mystic Lore", Prayer.MYSTIC_LORE, 503),
	STEEL_SKIN("Steel Skin", Prayer.STEEL_SKIN, 124),
	ULTIMATE_STRENGTH("Ultimate Strength", Prayer.ULTIMATE_STRENGTH, 125),
	INCREDIBLE_REFLEXES("Incredible Reflexes", Prayer.INCREDIBLE_REFLEXES, 126),
	RAPID_RESTORE("Rapid Restore", Prayer.RAPID_RESTORE, 121),
	RAPID_HEAL("Rapid Heal", Prayer.RAPID_HEAL, 122),
	PROTECT_ITEM("Protect Item", Prayer.PROTECT_ITEM, 123);

	final String label;
	final Prayer prayer;
	final int spriteId;

	HudPrayer(String label, Prayer prayer, int spriteId)
	{
		this.label = label;
		this.prayer = prayer;
		this.spriteId = spriteId;
	}

	boolean isProtect()
	{
		return this == PROTECT_FROM_MELEE || this == PROTECT_FROM_MISSILES || this == PROTECT_FROM_MAGIC;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
