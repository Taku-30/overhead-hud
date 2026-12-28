package com.overheadhud;

import net.runelite.api.coords.LocalPoint;

/** Turns the once per tick jumps of the true tile into an even movement that arrives as the next tick begins. */
final class TileGlide
{
	/** Running moves two tiles in a tick. Anything clearly longer is a teleport or a new map area. */
	private static final int MAX_STEP = 3 * 128;

	private LocalPoint from;
	private LocalPoint to;

	void tick(LocalPoint trueTile)
	{
		boolean jump = to == null || trueTile == null || to.getWorldView() != trueTile.getWorldView()
			|| Math.abs(to.getX() - trueTile.getX()) > MAX_STEP || Math.abs(to.getY() - trueTile.getY()) > MAX_STEP;
		from = jump ? trueTile : to;
		to = trueTile;
	}

	void reset()
	{
		from = null;
		to = null;
	}

	/** progress is 0..1 within the current tick. Null when the position is not known. */
	LocalPoint at(double progress)
	{
		if (to == null)
		{
			return null;
		}
		return new LocalPoint(
			(int) Math.round(from.getX() + (to.getX() - from.getX()) * progress),
			(int) Math.round(from.getY() + (to.getY() - from.getY()) * progress),
			to.getWorldView());
	}
}
