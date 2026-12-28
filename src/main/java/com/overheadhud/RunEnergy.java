package com.overheadhud;

/** Run energy formula from the OSRS Wiki's Agility and Energy pages. */
final class RunEnergy
{
	/** Energy units in a full bar. */
	static final int FULL = 10_000;
	private static final int MAX_WEIGHT = 64;
	private static final double SECONDS_PER_TICK = 0.6;

	private RunEnergy()
	{
	}

	/** Units lost on every tick of running. */
	static int drain(int weight, int agility, boolean staminaPotion)
	{
		int kg = Math.max(0, Math.min(MAX_WEIGHT, weight));
		int units = (int) ((60 + 67.0 * kg / MAX_WEIGHT) * (1 - agility / 300.0));
		return Math.max(1, staminaPotion ? units * 3 / 10 : units);
	}

	static int secondsLeft(int energy, int drain)
	{
		return (int) (energy / drain * SECONDS_PER_TICK);
	}
}
