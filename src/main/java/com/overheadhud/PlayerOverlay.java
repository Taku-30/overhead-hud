package com.overheadhud;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.Skill;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

class PlayerOverlay extends Overlay
{
	private static final int GAP = 3;

	private final Client client;
	private final OverheadHudPlugin plugin;
	private final OverheadHudConfig config;
	private final SpriteManager spriteManager;
	private final HoveredItem hoveredItem;
	private final ItemManager itemManager;
	private final EnemyBar enemyBar;

	@Inject
	PlayerOverlay(Client client, OverheadHudPlugin plugin, OverheadHudConfig config, SpriteManager spriteManager,
		HoveredItem hoveredItem, ItemManager itemManager, EnemyBar enemyBar)
	{
		super(plugin);
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.spriteManager = spriteManager;
		this.hoveredItem = hoveredItem;
		this.itemManager = itemManager;
		this.enemyBar = enemyBar;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.UNDER_WIDGETS);
		setPriority(PRIORITY_HIGH);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		boolean behind = config.enemyOverlap() == Overlap.BEHIND;
		if (behind)
		{
			enemyBar.draw(g);
		}
		drawPlayer(g);
		if (!behind)
		{
			enemyBar.draw(g);
		}
		return null;
	}

	private void drawPlayer(Graphics2D g)
	{
		plugin.setPlayerBounds(null);
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return;
		}

		Map<Bar, Integer> bars = visibleBars();
		boolean timer = isVisible(config.timerShow());
		AttackType style = isVisible(config.styleShow()) ? plugin.getAttackType() : null;
		boolean icons = isVisible(config.iconShow()) && !plugin.getVisiblePrayers().isEmpty();
		if (bars.isEmpty() && !timer && style == null && !icons)
		{
			return;
		}

		Point anchor = locate(g, player);
		if (anchor == null)
		{
			return;
		}

		int w = plugin.scaled(config.playerWidth());
		int x = anchor.getX() - w / 2;
		int bottom = anchor.getY() - plugin.scaled(config.heightOffset());

		int line = config.barBorder();
		int between = config.barLine();
		int height = bars.isEmpty() ? 0
			: bars.values().stream().mapToInt(Integer::intValue).sum() + 2 * line + between * (bars.size() - 1);
		int top = bottom - height;

		int size = config.timerMatch() && height > 0 ? Math.max(18, height) : plugin.scaled(config.timerBox());
		boolean attached = timer && !bars.isEmpty() && config.timerDistance() == 0;

		Rectangle bounds = new Rectangle(x, top, w, height);
		if (!bars.isEmpty())
		{
			new Frame(x, top, w, height, plugin.scaled(config.barCorner()), line, config.barBorderColor())
				.corners(true, !attached || size < height, !attached, true)
				.draw(g, () -> drawBars(g, x + line, top + line, w - 2 * line, between, bars));
		}

		int side = x + w + plugin.scaled(config.timerDistance());
		boolean styleAttached = timer && style != null && config.styleDistance() == 0;
		if (timer)
		{
			// Attached boxes share one border line instead of drawing two next to each other.
			int boxX = attached ? side - Math.min(line, config.timerBorder()) : side;
			boolean hit = config.timerBorderHit() && plugin.getClock().number() == 1;
			Frame box = new Frame(boxX, bottom - size, size, size, plugin.scaled(config.timerCorner()), config.timerBorder(),
				hit ? config.timerHitColor() : config.timerBorderColor())
				.corners(!styleAttached && (!attached || size > height), !styleAttached, true, !attached);
			box.draw(g, () -> drawTimer(g, box));
			bounds.add(new Rectangle(box.x, box.y, box.w, box.h));
			side = boxX;
		}
		if (style != null)
		{
			int below = timer ? bottom - size - plugin.scaled(config.styleDistance()) : bottom;
			if (styleAttached)
			{
				below += Math.min(config.styleBorder(), config.timerBorder());
			}
			drawStyle(g, style, side, below, timer ? size : 0, styleAttached, bounds);
		}
		if (icons)
		{
			drawIcons(g, anchor.getX(), top - GAP, bounds);
		}
		plugin.setPlayerBounds(bounds);
	}

	/** Height of a bar without its border lines. */
	private int inner(int configured)
	{
		return Math.max(3, plugin.scaled(configured) - 2);
	}

	private boolean isVisible(PartShow show)
	{
		return show == PartShow.ALWAYS || show == PartShow.IN_COMBAT && plugin.isInCombat();
	}

	private boolean isVisible(BarShow show, boolean full)
	{
		return show == BarShow.ALWAYS || show == BarShow.NOT_FULL && !full || plugin.isInCombat();
	}

	/** Height of the bar without its lines, or 0 when it is not visible now. */
	private int visibleHeight(Bar bar)
	{
		switch (bar)
		{
			case HP:
				boolean healthy = client.getBoostedSkillLevel(Skill.HITPOINTS) >= client.getRealSkillLevel(Skill.HITPOINTS);
				return isVisible(config.hpShow(), healthy) ? inner(config.hpHeight()) : 0;
			case PRAYER:
				PrayerShow show = config.prayerShow();
				boolean visible = show == PrayerShow.ALWAYS || show == PrayerShow.PRAYING && plugin.isPraying()
					|| plugin.isInCombat();
				return visible ? inner(config.prayerHeight()) : 0;
			case SPEC:
				return isVisible(config.specShow(), plugin.getSpecEnergy() >= 100) ? inner(config.specHeight()) : 0;
			case STAMINA:
				return plugin.isStaminaVisible() ? inner(config.staminaHeight()) : 0;
			default:
				return 0;
		}
	}

	/** Heights of the bars to draw, in the order of the settings. */
	private Map<Bar, Integer> visibleBars()
	{
		Map<Bar, Integer> bars = new LinkedHashMap<>();
		for (Bar bar : new Bar[]{config.bar1(), config.bar2(), config.bar3(), config.bar4()})
		{
			int height = visibleHeight(bar);
			if (height > 0)
			{
				bars.put(bar, height);
			}
		}
		return bars;
	}

	/** All bars from top to bottom, with a line between them. */
	private void drawBars(Graphics2D g, int x, int y, int w, int line, Map<Bar, Integer> bars)
	{
		int next = y;
		for (Map.Entry<Bar, Integer> bar : bars.entrySet())
		{
			if (next > y)
			{
				g.setColor(config.barLineColor());
				g.fillRect(x, next, w, line);
				next += line;
			}
			int h = bar.getValue();
			switch (bar.getKey())
			{
				case HP:
					drawHp(g, x, next, w, h);
					break;
				case PRAYER:
					drawPrayer(g, x, next, w, h);
					break;
				case SPEC:
					drawSpec(g, x, next, w, h);
					break;
				default:
					drawStamina(g, x, next, w, h);
					break;
			}
			next += h;
		}
	}

	/** Screen position above the head, following whatever the user chose. */
	private Point locate(Graphics2D g, Player player)
	{
		LocalPoint point = null;
		switch (config.anchor())
		{
			case AUTOMATIC:
				point = plugin.getMovementModel();
				if (point == null && plugin.isTrueTileMovementOn())
				{
					point = plugin.getSmoothTrueTile();
				}
				break;
			case TRUE_TILE:
				point = LocalPoint.fromWorld(player.getWorldView(), player.getWorldLocation());
				break;
			case TRUE_TILE_SMOOTH:
				point = plugin.getSmoothTrueTile();
				break;
			default:
				break;
		}
		return point == null
			? player.getCanvasTextLocation(g, "", player.getLogicalHeight())
			: Perspective.getCanvasTextLocation(client, g, point, "", player.getLogicalHeight());
	}

	private void drawHp(Graphics2D g, int x, int y, int w, int h)
	{
		int hp = client.getBoostedSkillLevel(Skill.HITPOINTS);
		int max = Math.max(1, client.getRealSkillLevel(Skill.HITPOINTS));
		double f = (double) hp / max;
		Color fill = Health.color(f, config.hpFull(), config.hpHalf(), config.hpEmpty());
		Draw.bar(g, x, y, w, h, f, fill, Draw.HP_BACK);
		int heal = config.showHeal() ? hoveredItem.hitpoints() : 0;
		if (heal > 0)
		{
			Draw.restore(g, x, y, w, h, hp, heal, max, config.healColor(), config.overhealColor());
		}
		Draw.hpText(g, config.hpText(), hp, max, f, config.hpLetters(), config.hpTextColor(), x, y, w, h);
	}

	private void drawPrayer(Graphics2D g, int x, int y, int w, int h)
	{
		int points = client.getBoostedSkillLevel(Skill.PRAYER);
		int max = Math.max(1, client.getRealSkillLevel(Skill.PRAYER));
		Draw.bar(g, x, y, w, h, (double) points / max, config.prayerColor(), Draw.PRAYER_BACK);
		int restore = config.showPrayerRestore() ? hoveredItem.prayer() : 0;
		if (restore > 0)
		{
			Draw.restore(g, x, y, w, h, points, restore, max, config.prayerRestoreColor(), config.prayerOverColor());
		}
		if (config.showFlick())
		{
			g.setColor(config.flickColor());
			g.fillRect(x + (int) Math.round(plugin.getTickProgress() * (w - 2)), y, 2, h);
		}

		drawPoints(g, config.prayerText(), points, plugin.getPrayerSeconds(), config.prayerLetters(),
			config.prayerTextColor(), x, y, w, h);
	}

	private void drawStamina(Graphics2D g, int x, int y, int w, int h)
	{
		int percent = client.getEnergy() * 100 / RunEnergy.FULL;
		Draw.bar(g, x, y, w, h, percent / 100.0, plugin.isRunOn() ? config.staminaOn() : config.staminaOff(),
			Draw.STAMINA_BACK);
		int restore = config.showStaminaRestore() ? hoveredItem.runEnergy() : 0;
		if (restore > 0)
		{
			Draw.restore(g, x, y, w, h, percent, restore, 100, config.staminaRestoreColor(), config.staminaOverColor());
		}
		drawPoints(g, config.staminaText(), percent, plugin.getRunSeconds(), config.staminaLetters(),
			config.staminaTextColor(), x, y, w, h);
	}

	/** Points and time. Negative seconds mean that there is no time to show, as when no prayer is draining points. */
	private static void drawPoints(Graphics2D g, PrayerText mode, int points, int s, TextSize size, Color color,
		int x, int y, int w, int h)
	{
		String time = s < 0 ? "" : String.format("%d:%02d", s / 60, s % 60);
		String left = mode == PrayerText.TIME ? time : mode == PrayerText.NONE ? "" : Integer.toString(points);
		Draw.ends(g, left, mode == PrayerText.BOTH ? time : "", size, color, x, y, w, h);
	}

	private void drawSpec(Graphics2D g, int x, int y, int w, int h)
	{
		int energy = plugin.getSpecEnergy();
		int cost = plugin.getSpecCost();
		int uses = cost > 0 ? energy / cost : 0;
		Draw.bar(g, x, y, w, h, energy / 100.0, uses > 0 ? config.specReady() : config.specNotReady(), Draw.SPEC_BACK);
		int restore = config.showSpecRestore() ? hoveredItem.specialAttack() : 0;
		if (restore > 0)
		{
			Draw.restore(g, x, y, w, h, energy, restore, 100, config.specRestoreColor(), config.specOverColor());
		}

		g.setColor(Draw.BORDER);
		for (int c = cost; cost > 0 && c < 100; c += cost)
		{
			g.fillRect(x + w * c / 100, y, 1, h);
		}

		String percent = config.showSpecPercent() ? energy + "%" : "";
		String count = !config.showSpecCount() ? "" : cost <= 0 ? "No spec" : uses > 0 ? "Spec x" + uses : "Need " + cost + "%";
		Draw.ends(g, percent, count, config.specLetters(), config.specTextColor(), x, y, w, h);
	}

	private void drawTimer(Graphics2D g, Frame box)
	{
		AttackClock clock = plugin.getClock();
		int number = clock.number();
		Color ink = number == 1 ? config.timerHitColor() : config.timerColor();
		g.setColor(config.timerBackground());
		g.fillRect(box.x, box.y, box.w, box.h);

		// One mark for each tick of the weapon's speed. They move inwards when the corners are round.
		int inset = box.border + 1 + plugin.scaled(config.timerCorner()) / 4;
		int markHeight = config.showMarks() ? Math.max(1, plugin.scaled(config.markHeight())) : 0;
		int markTop = box.y + box.h - box.border - 1 - markHeight;
		int speed = clock.getSpeed();
		double step = (box.w - 2 * inset + 1) / (double) speed;
		for (int i = 0; markHeight > 0 && i < speed; i++)
		{
			g.setColor(i >= number ? config.markEmptyColor() : number == 1 ? config.timerHitColor() : config.markColor());
			int left = box.x + inset + (int) Math.round(i * step);
			int right = box.x + inset + (int) Math.round((i + 1) * step) - 1;
			g.fillRect(left, markTop, Math.max(1, right - left), markHeight);
		}

		String text = number == 0 ? "-" : Integer.toString(number);
		int top = box.y + box.border;
		int room = (markHeight > 0 ? markTop : box.y + box.h - box.border) - top;
		TextSize size = config.timerNumberSize().fit(g, box.w - 2 * box.border - 2, room - 2, text);
		Draw.text(g, text, size, ink, box.x + box.w / 2, top, room, 0);
	}

	/** Box with the attack type. As wide as the timer below it, or wider when the text needs it. */
	private void drawStyle(Graphics2D g, AttackType style, int x, int bottom, int minWidth, boolean attached, Rectangle bounds)
	{
		int border = config.styleBorder();
		boolean icon = config.styleDisplay() == StyleDisplay.ICON;
		int iconSize = plugin.scaled(config.styleIconSize());
		// The text may shrink to stay inside the timer's width.
		TextSize size = config.styleLetters().fit(g, Math.max(minWidth - 2 * border - 4, 0), Integer.MAX_VALUE, style.label);
		if (minWidth == 0)
		{
			size = config.styleLetters();
		}
		int w = Math.max(minWidth, 2 * border + (icon ? iconSize + 2 : size.width(g, style.label) + 4));
		int h = 2 * border + (icon ? iconSize + 2 : size.height() + 4);
		TextSize letters = size;

		Frame box = new Frame(x, bottom - h, w, h, plugin.scaled(config.styleCorner()), border, config.styleBorderColor())
			.corners(true, true, !attached, !attached);
		box.draw(g, () ->
		{
			g.setColor(config.styleBackground());
			g.fillRect(box.x, box.y, box.w, box.h);
			if (icon)
			{
				drawPicture(g, picture(style), box.x + (box.w - iconSize) / 2, box.y + (box.h - iconSize) / 2, iconSize);
			}
			else
			{
				Draw.text(g, style.label, letters, config.styleTextColor(), box.x + box.w / 2, box.y, box.h, 0);
			}
		});
		bounds.add(new Rectangle(box.x, box.y, box.w, box.h));
	}

	/** Pictures come from the running game. Null until the game has loaded the picture. */
	private BufferedImage picture(AttackType style)
	{
		return style.iconItem < 0
			? spriteManager.getSprite(AttackType.MAGIC_SPRITE, 0)
			: itemManager.getImage(style.iconItem, style.iconQuantity, false);
	}

	/** Item pictures have wide empty edges, so only the visible part is scaled to the given size. */
	private static void drawPicture(Graphics2D g, BufferedImage picture, int x, int y, int size)
	{
		Rectangle visible = picture == null ? null : Draw.visible(picture);
		if (visible == null)
		{
			return;
		}
		BufferedImage img = picture.getSubimage(visible.x, visible.y, visible.width, visible.height);
		double scale = Math.min((double) size / img.getWidth(), (double) size / img.getHeight());
		int w = (int) Math.round(img.getWidth() * scale);
		int h = (int) Math.round(img.getHeight() * scale);
		Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.drawImage(img, x + (size - w) / 2, y + (size - h) / 2, w, h, null);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
			old == null ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : old);
	}

	/**
	 * Protection prayers stay in the middle above the top bar. The others start beside that place, on the chosen side,
	 * and keep their position whether or not a protection prayer is on.
	 */
	private void drawIcons(Graphics2D g, int centre, int bottom, Rectangle bounds)
	{
		int protect = plugin.scaled(config.protectSize());
		int other = plugin.scaled(config.otherSize());
		boolean right = config.otherSide() == Side.RIGHT;
		int x = right ? centre + protect / 2 + GAP : centre - protect / 2 - GAP - other;
		int y = bottom - other;

		for (HudPrayer p : plugin.getVisiblePrayers())
		{
			if (p.isProtect())
			{
				drawIcon(g, p, centre - protect / 2, bottom - protect, protect, bounds);
				continue;
			}
			drawIcon(g, p, x, y, other, bounds);
			switch (config.otherStacking())
			{
				case COLUMN:
					y -= other + 2;
					break;
				case OVERLAP:
					x += (right ? 1 : -1) * Math.max(4, other * 2 / 5);
					break;
				default:
					x += (right ? 1 : -1) * (other + 2);
					break;
			}
		}
	}

	private void drawIcon(Graphics2D g, HudPrayer p, int x, int y, int size, Rectangle bounds)
	{
		bounds.add(new Rectangle(x, y, size, size));
		BufferedImage img = p.spriteId < 0 ? null : spriteManager.getSprite(p.spriteId, 0);
		if (img == null)
		{
			// Not loaded yet or id unknown
			String name = p.toString().substring(0, Math.min(4, p.toString().length()));
			Draw.text(g, name, TextSize.EXTRA_SMALL, Color.WHITE, x + size / 2, y, size, 0);
			return;
		}
		double scale = Math.min((double) size / img.getWidth(), (double) size / img.getHeight());
		int iw = (int) Math.round(img.getWidth() * scale);
		int ih = (int) Math.round(img.getHeight() * scale);
		g.drawImage(img, x + (size - iw) / 2, y + size - ih, iw, ih, null);
	}
}
