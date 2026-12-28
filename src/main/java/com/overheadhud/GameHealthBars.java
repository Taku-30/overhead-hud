package com.overheadhud;

import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.SpritePixels;

/**
 * Hides the game's own green and red health bars by replacing their sprites with transparent ones of the same size.
 * The replacement is global: there is no way to hide the bar of a single player or NPC.
 * All methods must be called on the client thread.
 */
final class GameHealthBars
{
	/** Cache range that holds the overhead bars. The colour check below picks out the normal ones. */
	private static final int FIRST = 2150;
	private static final int LAST = 2450;

	private final Client client;
	/** Our transparent sprites by id. */
	private final Map<Integer, SpritePixels> blanks = new HashMap<>();
	/** Overrides that another plugin, such as Interface Styles, had in place before ours. */
	private final Map<Integer, SpritePixels> previous = new HashMap<>();
	private boolean searched;
	private boolean hidden;

	@Inject
	GameHealthBars(Client client)
	{
		this.client = client;
	}

	void update(boolean hide)
	{
		if (hide)
		{
			hide();
		}
		else if (hidden)
		{
			restore();
		}
	}

	private void hide()
	{
		if (!searched)
		{
			searched = true;
			findBars();
		}
		Map<Integer, SpritePixels> overrides = client.getSpriteOverrides();
		boolean changed = false;
		for (Map.Entry<Integer, SpritePixels> e : blanks.entrySet())
		{
			SpritePixels current = overrides.get(e.getKey());
			if (current != e.getValue())
			{
				if (current == null)
				{
					previous.remove(e.getKey());
				}
				else
				{
					previous.put(e.getKey(), current);
				}
				overrides.put(e.getKey(), e.getValue());
				changed = true;
			}
		}
		hidden = !blanks.isEmpty();
		if (changed)
		{
			client.resetHealthBarCaches();
		}
	}

	private void restore()
	{
		Map<Integer, SpritePixels> overrides = client.getSpriteOverrides();
		for (Map.Entry<Integer, SpritePixels> e : blanks.entrySet())
		{
			// Leave it alone if someone else has replaced ours meanwhile.
			if (overrides.get(e.getKey()) == e.getValue())
			{
				SpritePixels old = previous.get(e.getKey());
				if (old == null)
				{
					overrides.remove(e.getKey());
				}
				else
				{
					overrides.put(e.getKey(), old);
				}
			}
		}
		previous.clear();
		hidden = false;
		client.resetHealthBarCaches();
	}

	private void findBars()
	{
		for (int id = FIRST; id <= LAST; id++)
		{
			SpritePixels[] sprites = client.getSprites(client.getIndexSprites(), id, 0);
			SpritePixels sprite = sprites == null || sprites.length == 0 ? null : sprites[0];
			if (sprite != null && isBar(sprite.getPixels(), sprite.getWidth(), sprite.getHeight()))
			{
				int size = sprite.getWidth() * sprite.getHeight();
				blanks.put(id, client.createSpritePixels(new int[size], sprite.getWidth(), sprite.getHeight()));
			}
		}
	}

	/** A normal bar is long, low and almost entirely pure green or pure red. */
	static boolean isBar(int[] pixels, int width, int height)
	{
		if (width < 25 || height < 3 || height > 14 || width < height * 3 || pixels.length < width * height)
		{
			return false;
		}
		int green = 0;
		int red = 0;
		for (int p : pixels)
		{
			int r = p >> 16 & 0xFF;
			int g = p >> 8 & 0xFF;
			int b = p & 0xFF;
			if (g > 150 && r < 90 && b < 90)
			{
				green++;
			}
			else if (r > 150 && g < 90 && b < 90)
			{
				red++;
			}
		}
		return Math.max(green, red) >= pixels.length * 0.6;
	}
}
