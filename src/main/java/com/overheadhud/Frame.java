package com.overheadhud;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Path2D;

/** A box with an optional border and rounded corners. Corners that touch another box are left square. */
final class Frame
{
	final int x;
	final int y;
	final int w;
	final int h;
	final int border;
	private final int radius;
	private final Color color;
	private boolean topLeft = true;
	private boolean topRight = true;
	private boolean bottomRight = true;
	private boolean bottomLeft = true;

	Frame(int x, int y, int w, int h, int radius, int border, Color color)
	{
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
		this.border = border;
		this.radius = Math.min(radius, Math.min(w, h) / 2);
		this.color = color;
	}

	Frame corners(boolean topLeft, boolean topRight, boolean bottomRight, boolean bottomLeft)
	{
		this.topLeft = topLeft;
		this.topRight = topRight;
		this.bottomRight = bottomRight;
		this.bottomLeft = bottomLeft;
		return this;
	}

	/** Draws the border and then the content, which is cut to the shape inside the border. */
	void draw(Graphics2D g, Runnable content)
	{
		Shape inside = shape(border);
		if (border > 0)
		{
			Area line = new Area(shape(0));
			line.subtract(new Area(inside));
			g.setColor(color);
			g.fill(line);
		}
		Shape clip = g.getClip();
		g.clip(inside);
		content.run();
		g.setClip(clip);
	}

	private Shape shape(int inset)
	{
		double l = x + inset;
		double t = y + inset;
		double r = x + w - inset;
		double b = y + h - inset;
		double c = Math.max(0, radius - inset);
		Path2D p = new Path2D.Double();
		p.moveTo(l + (topLeft ? c : 0), t);
		corner(p, r, t, r, t + c, r - c, t, topRight);
		corner(p, r, b, r - c, b, r, b - c, bottomRight);
		corner(p, l, b, l, b - c, l + c, b, bottomLeft);
		corner(p, l, t, l + c, t, l, t + c, topLeft);
		p.closePath();
		return p;
	}

	/** Line to the start of the corner and a curve around it, or straight to the corner point. */
	private static void corner(Path2D p, double x, double y, double endX, double endY, double startX, double startY,
		boolean round)
	{
		if (round)
		{
			p.lineTo(startX, startY);
			p.quadTo(x, y, endX, endY);
		}
		else
		{
			p.lineTo(x, y);
		}
	}
}
