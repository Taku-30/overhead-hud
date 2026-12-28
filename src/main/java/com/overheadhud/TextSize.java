package com.overheadhud;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.font.FontRenderContext;
import java.awt.geom.Rectangle2D;
import net.runelite.client.ui.FontManager;

/** Only sizes where every font pixel lands on whole screen pixels. Anything in between looks smudged. */
public enum TextSize
{
	EXTRA_SMALL("Extra small"),
	SMALL("Small"),
	NORMAL("Normal"),
	BIG("Big"),
	VERY_BIG("Very big");

	private static final FontRenderContext FRC = new FontRenderContext(null, false, false);

	private final String label;
	private Font font;
	private Rectangle2D digit;

	TextSize(String label)
	{
		this.label = label;
	}

	/** Null for EXTRA_SMALL, which uses PixelFont. */
	private Font font()
	{
		if (font == null && this != EXTRA_SMALL)
		{
			Font base = this == SMALL || this == BIG ? FontManager.getRunescapeSmallFont() : FontManager.getRunescapeFont();
			font = this == BIG || this == VERY_BIG ? base.deriveFont(base.getSize2D() * 2) : base;
			digit = font.createGlyphVector(FRC, "0").getVisualBounds();
		}
		return font;
	}

	/** Height of a digit in pixels. */
	int height()
	{
		return font() == null ? PixelFont.HEIGHT : (int) Math.ceil(digit.getHeight());
	}

	int width(Graphics2D g, String text)
	{
		return font() == null ? PixelFont.width(text) : g.getFontMetrics(font()).stringWidth(text);
	}

	/** Draws without outline. top is the top edge of the digits. */
	void draw(Graphics2D g, String text, int x, int top)
	{
		if (font() == null)
		{
			PixelFont.draw(g, text, x, top);
			return;
		}
		g.setFont(font());
		g.drawString(text, x, (int) Math.round(top - digit.getY()));
	}

	/** This size, or the largest smaller one that fits. */
	TextSize fit(Graphics2D g, int maxWidth, int maxHeight, String text)
	{
		TextSize size = this;
		while (size != EXTRA_SMALL && (size.height() > maxHeight || size.width(g, text) > maxWidth))
		{
			size = values()[size.ordinal() - 1];
		}
		return size;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
