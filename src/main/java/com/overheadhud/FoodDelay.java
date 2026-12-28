package com.overheadhud;

import java.util.Locale;

/** Attack delay from eating, read from the game's own "You eat ..." message. Values from the OSRS Wiki. */
final class FoodDelay
{
	private static final int NORMAL = 3;
	private static final int FAST = 2;
	/** Karambwan, halibut, Gauntlet paddlefish and gnome food. */
	private static final String[] FAST_FOODS = {
		"karambwan", "halibut", "paddlefish", "toad", "crunch", "batta", "worm hole", "veg ball", "chocolate bomb"
	};

	private FoodDelay()
	{
	}

	/** Ticks added to the attack cooldown, or 0 when the message is not about eating. */
	static int fromMessage(String message)
	{
		String text = message == null ? "" : message.toLowerCase(Locale.ENGLISH);
		if (!text.startsWith("you eat "))
		{
			return 0;
		}
		for (String food : FAST_FOODS)
		{
			if (text.contains(food))
			{
				return FAST;
			}
		}
		return NORMAL;
	}
}
