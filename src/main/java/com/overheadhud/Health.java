package com.overheadhud;

import java.awt.Color;

final class Health
{
	private Health()
	{
	}

	/**
	 * The server only sends ratio/scale, not real hitpoints. For living targets
	 * ratio = 1 + (scale - 1) * hp / max (rounded down), so take the middle of the possible range.
	 */
	static int estimate(int ratio, int scale, int max)
	{
		if (ratio <= 0 || scale <= 0)
		{
			return 0;
		}
		if (scale == 1)
		{
			return max;
		}
		int low = ratio == 1 ? 1 : (max * (ratio - 1) + scale - 2) / (scale - 1);
		int high = Math.min(max, (max * ratio - 1) / (scale - 1));
		return Math.max(1, (low + high + 1) / 2);
	}

	/** Fades full -> half -> empty. */
	static Color color(double fraction, Color full, Color half, Color empty)
	{
		double f = Math.max(0, Math.min(1, fraction));
		return f >= 0.5 ? mix(half, full, (f - 0.5) * 2) : mix(empty, half, f * 2);
	}

	private static Color mix(Color a, Color b, double t)
	{
		return new Color(
			(int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
			(int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
			(int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
			(int) Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
	}
}
