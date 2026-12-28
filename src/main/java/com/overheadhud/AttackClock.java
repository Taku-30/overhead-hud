package com.overheadhud;

/**
 * Counts one weapon cycle. The attack itself happens on number 1, the next tick starts from the weapon speed:
 * 1 (attack), 4, 3, 2, 1 (attack), 4, 3, 2 ...
 */
final class AttackClock
{
	private int speed = 4;
	/** Ticks from the last attack to the next possible one: weapon speed plus eating. */
	private int length = 4;
	/** Keeps growing past length while the weapon is ready but unused. */
	private int elapsed;
	private boolean running;

	void attack(int weaponSpeed)
	{
		speed = Math.max(1, weaponSpeed);
		length = speed;
		elapsed = 0;
		running = true;
	}

	void tick()
	{
		if (running)
		{
			elapsed++;
		}
	}

	/**
	 * Eating adds to the cooldown. The game's timer runs past zero while the weapon is unused, so food eaten long after
	 * the weapon became ready costs nothing.
	 */
	void delay(int ticks)
	{
		if (running)
		{
			length += ticks;
		}
	}

	void reset()
	{
		running = false;
	}

	/** True when the weapon can attack on this tick. */
	boolean isReady()
	{
		return !running || elapsed >= length;
	}

	/** Number to draw, or 0 when no attack has been seen yet. */
	int number()
	{
		if (!running)
		{
			return 0;
		}
		return elapsed == 0 && length == speed || elapsed >= length ? 1 : length - elapsed + 1;
	}

	int getSpeed()
	{
		return speed;
	}
}
