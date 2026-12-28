package com.overheadhud;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/** Small drawing helpers shared by both overlays. */
final class Draw
{
	static final Color BORDER = new Color(0x0B0A09);
	static final Color STAMINA_BACK = new Color(0x2E2218);
	static final Color HP_BACK = new Color(0x2B1F1D);
	static final Color PRAYER_BACK = new Color(0x123A3C);
	static final Color SPEC_BACK = new Color(0x33302B);
	/** Space between the bar's edge and its text. */
	private static final int PAD = 3;

	private Draw()
	{
	}

	/** A bar without a border. */
	static void bar(Graphics2D g, int x, int y, int w, int h, double fraction, Color fill, Color back)
	{
		g.setColor(back);
		g.fillRect(x, y, w, h);
		g.setColor(fill);
		g.fillRect(x, y, (int) Math.round(w * Math.max(0, Math.min(1, fraction))), h);
	}

	/**
	 * Marks the part of a bar that food or a potion would fill. When some of it would be wasted the mark is at least three
	 * pixels wide, so it can be seen on an almost full bar too.
	 */
	static void restore(Graphics2D g, int x, int y, int w, int h, int now, int amount, int max, Color fits, Color over)
	{
		boolean wasted = now + amount > max;
		int from = (int) Math.round(w * Math.min(1, (double) now / max));
		int to = (int) Math.round(w * Math.min(1, (double) (now + amount) / max));
		if (wasted)
		{
			from = Math.min(from, to - 3);
		}
		g.setColor(wasted ? over : fits);
		g.fillRect(x + from, y, to - from, h);
	}

	/** Outlined text. align: -1 = x is the left edge, 0 = centre, 1 = right edge. Centred vertically in y..y+h. */
	static void text(Graphics2D g, String text, TextSize size, Color color, int x, int y, int h, int align)
	{
		if (text.isEmpty())
		{
			return;
		}
		int w = size.width(g, text);
		int left = align < 0 ? x : align == 0 ? x - w / 2 : x - w;
		int top = y + (h - size.height()) / 2;
		g.setColor(BORDER);
		for (int dx = -1; dx <= 1; dx++)
		{
			for (int dy = -1; dy <= 1; dy++)
			{
				if (dx != 0 || dy != 0)
				{
					size.draw(g, text, left + dx, top + dy);
				}
			}
		}
		g.setColor(color);
		size.draw(g, text, left, top);
	}

	/** One text at each end of a bar, in the largest size that is at most the wanted one and fits. */
	static void ends(Graphics2D g, String left, String right, TextSize wanted, Color color, int x, int y, int w, int h)
	{
		String all = left.isEmpty() || right.isEmpty() ? left + right : left + "  " + right;
		TextSize size = wanted.fit(g, w - 2 * PAD, h, all);
		text(g, left, size, color, x + PAD, y, h, -1);
		text(g, right, size, color, x + w - PAD, y, h, 1);
	}

	static void hpText(Graphics2D g, HpText mode, int hp, int max, double fraction, TextSize wanted, Color color,
		int x, int y, int w, int h)
	{
		String percent = Math.round(fraction * 100) + "%";
		// max is 0 when the target's hitpoints are not known
		if (max <= 0 && mode != HpText.NONE)
		{
			mode = HpText.PERCENT;
		}
		if (mode == HpText.BOTH)
		{
			ends(g, hp + "/" + max, percent, wanted, color, x, y, w, h);
		}
		else if (mode != HpText.NONE)
		{
			String text = mode == HpText.VALUE ? hp + "/" + max : percent;
			text(g, text, wanted.fit(g, w - 2 * PAD, h, text), color, x + w / 2, y, h, 0);
		}
	}

	/** The part of the picture that is not fully transparent, or null when all of it is. */
	static Rectangle visible(BufferedImage img)
	{
		Rectangle found = null;
		for (int y = 0; y < img.getHeight(); y++)
		{
			for (int x = 0; x < img.getWidth(); x++)
			{
				if (img.getRGB(x, y) >>> 24 != 0)
				{
					Rectangle pixel = new Rectangle(x, y, 1, 1);
					found = found == null ? pixel : found.union(pixel);
				}
			}
		}
		return found;
	}
}
