package com.overheadhud;

import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;

/** A five pixel high font drawn dot by dot, because the game has no font this small. Capitals only. */
final class PixelFont
{
	static final int HEIGHT = 5;
	private static final Map<Character, String[]> GLYPHS = new HashMap<>();

	static
	{
		String chars = "0123456789/%:-.'()ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		String[] rows = {
			"### .#. ### ### #.# ### ### ### ### ### ..# #.# . ... . # .# #. .#. ##. ### ##. ### ### ### #.# ### ..# #.# #.. #...# #..# ### ### ### ### ### ### #.# #.# #...# #.# #.# ###",
			"#.# ##. ..# ..# #.# #.. #.. ..# #.# #.# ..# ..# # ... . # #. .# #.# #.# #.. #.# #.. #.. #.. #.# .#. ..# #.# #.. ##.## ##.# #.# #.# #.# #.# #.. .#. #.# #.# #...# #.# #.# ..#",
			"#.# .#. ### ### ### ### ### ..# ### ### .#. .#. . ### . . #. .# ### ##. #.. #.# ##. ##. #.# ### .#. ..# ##. #.. #.#.# #.## #.# ### #.# ##. ### .#. #.# #.# #.#.# .#. .#. .#.",
			"#.# .#. #.. ..# ..# ..# #.# ..# #.# ..# #.. #.. # ... . . #. .# #.# #.# #.. #.# #.. #.. #.# #.# .#. #.# #.# #.. #...# #..# #.# #.. ### #.# ..# .#. #.# #.# ##.## #.# .#. #..",
			"### ### ### ### ..# ### ### ..# ### ### #.. #.# . ... # . .# #. #.# ##. ### ##. ### #.. ### #.# ### ### #.# ### #...# #..# ### #.. ..# #.# ### .#. ### .#. #...# #.# .#. ###"
		};
		for (int y = 0; y < HEIGHT; y++)
		{
			String[] cells = rows[y].split(" ");
			for (int i = 0; i < chars.length(); i++)
			{
				GLYPHS.computeIfAbsent(chars.charAt(i), c -> new String[HEIGHT])[y] = cells[i];
			}
		}
	}

	private PixelFont()
	{
	}

	private static String[] glyph(char c)
	{
		return GLYPHS.get(Character.toUpperCase(c));
	}

	/** Spaces and unknown characters take three pixels. */
	static int width(String text)
	{
		int w = 0;
		for (char c : text.toCharArray())
		{
			String[] glyph = glyph(c);
			w += (glyph == null ? 2 : glyph[0].length()) + 1;
		}
		return Math.max(0, w - 1);
	}

	static void draw(Graphics2D g, String text, int x, int top)
	{
		for (char c : text.toCharArray())
		{
			String[] glyph = glyph(c);
			for (int row = 0; glyph != null && row < HEIGHT; row++)
			{
				for (int col = 0; col < glyph[row].length(); col++)
				{
					if (glyph[row].charAt(col) == '#')
					{
						g.fillRect(x + col, top + row, 1, 1);
					}
				}
			}
			x += (glyph == null ? 2 : glyph[0].length()) + 1;
		}
	}
}
