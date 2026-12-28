package com.overheadhud;

import net.runelite.api.Prayer;

/** Drain effects and formula from the OSRS Wiki's Prayer page. */
final class PrayerDrain
{
	private PrayerDrain()
	{
	}

	static int effect(Prayer prayer)
	{
		switch (prayer)
		{
			case THICK_SKIN:
			case BURST_OF_STRENGTH:
			case CLARITY_OF_THOUGHT:
			case SHARP_EYE:
			case MYSTIC_WILL:
			case RAPID_RESTORE:
				return 1;
			case RAPID_HEAL:
			case PROTECT_ITEM:
			case PRESERVE:
				return 2;
			case RETRIBUTION:
				return 3;
			case ROCK_SKIN:
			case SUPERHUMAN_STRENGTH:
			case IMPROVED_REFLEXES:
			case HAWK_EYE:
			case MYSTIC_LORE:
			case REDEMPTION:
				return 6;
			case STEEL_SKIN:
			case ULTIMATE_STRENGTH:
			case INCREDIBLE_REFLEXES:
			case PROTECT_FROM_MAGIC:
			case PROTECT_FROM_MISSILES:
			case PROTECT_FROM_MELEE:
			case EAGLE_EYE:
			case MYSTIC_MIGHT:
			case CHIVALRY:
			case DEADEYE:
			case MYSTIC_VIGOUR:
				return 12;
			case SMITE:
				return 18;
			case PIETY:
			case RIGOUR:
			case AUGURY:
			case ZEAL:
				return 24;
			default:
				return 0;
		}
	}

	/** Seconds until prayer runs out, or -1 when nothing drains it. */
	static int secondsLeft(int points, int prayerBonus, int drainEffect)
	{
		if (drainEffect <= 0)
		{
			return -1;
		}
		return (int) (points * 0.6 * (60 + 2 * prayerBonus) / drainEffect);
	}
}
