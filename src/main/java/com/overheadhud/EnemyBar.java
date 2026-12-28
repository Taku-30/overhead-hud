package com.overheadhud;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.client.util.Text;

/** HP bar above the target. {@link PlayerOverlay} draws it before or after your own bars. */
class EnemyBar
{
	private static final Color RED = new Color(0xFF7A5C);
	private static final Color YELLOW = new Color(0xFFE14D);
	private static final Color GREEN = new Color(0x7DFF6B);

	private final Client client;
	private final OverheadHudPlugin plugin;
	private final OverheadHudConfig config;

	@Inject
	EnemyBar(Client client, OverheadHudPlugin plugin, OverheadHudConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
	}

	void draw(Graphics2D g)
	{
		NPC npc = plugin.getTarget();
		Player player = client.getLocalPlayer();
		if (!config.showEnemy() || npc == null || player == null || !plugin.isInCombat())
		{
			return;
		}
		Point anchor = npc.getCanvasTextLocation(g, "", npc.getLogicalHeight());
		if (anchor == null)
		{
			return;
		}

		TextSize size = config.nameLetters();
		String name = config.showName() && npc.getName() != null ? Text.removeTags(npc.getName()) : "";
		String level = config.showLevel() ? "Lvl " + npc.getCombatLevel() : "";
		int nameWidth = name.isEmpty() ? 0 : size.width(g, name) + 5;
		int row = name.isEmpty() && level.isEmpty() ? 0 : size.height() + 5;

		EnemyLook look = config.enemyLook();
		int w = plugin.scaled(look == EnemyLook.OWN ? config.enemyWidth() : config.playerWidth());
		int h = plugin.scaled(height(look));
		int x = anchor.getX() - w / 2;
		int y = anchor.getY() - plugin.scaled(config.enemyOffset()) - h;

		Rectangle mine = plugin.getPlayerBounds();
		int fullWidth = Math.max(w, nameWidth + size.width(g, level));
		if (config.enemyOverlap() == Overlap.AVOID && mine != null && mine.intersects(new Rectangle(x, y - row, fullWidth, h + row)))
		{
			y = mine.y - 4 - h;
		}

		double f = plugin.getTargetFraction();
		// Colors are copied only from the HP bar, because the other bars' colors do not mean health.
		boolean hpColors = look == EnemyLook.HP;
		Color fill = hpColors
			? Health.color(f, config.hpFull(), config.hpHalf(), config.hpEmpty())
			: Health.color(f, config.enemyFull(), config.enemyHalf(), config.enemyEmpty());
		Color ink = hpColors ? config.hpTextColor() : config.enemyTextColor();
		int line = config.barBorder();
		Frame box = new Frame(x, y, w, h, plugin.scaled(config.barCorner()), line, config.barBorderColor());
		box.draw(g, () ->
		{
			Draw.bar(g, box.x + line, box.y + line, w - 2 * line, h - 2 * line, f, fill, Draw.HP_BACK);
			Draw.hpText(g, config.enemyText(), plugin.getTargetHp(), plugin.getTargetMaxHp(), f, letters(look),
				ink, box.x + line, box.y + line, w - 2 * line, h - 2 * line);
		});

		Color color = config.levelColor() == LevelColor.FIXED ? config.fixedLevelColor()
			: levelColor(npc.getCombatLevel() - player.getCombatLevel(), config.redLevels());
		Draw.text(g, name, size, Color.WHITE, x, y - row, row, -1);
		Draw.text(g, level, size, color, x + nameWidth, y - row, row, -1);
	}

	private int height(EnemyLook look)
	{
		switch (look)
		{
			case HP:
				return config.hpHeight();
			case PRAYER:
				return config.prayerHeight();
			case SPEC:
				return config.specHeight();
			case STAMINA:
				return config.staminaHeight();
			default:
				return config.enemyHeight();
		}
	}

	private TextSize letters(EnemyLook look)
	{
		switch (look)
		{
			case HP:
				return config.hpLetters();
			case PRAYER:
				return config.prayerLetters();
			case SPEC:
				return config.specLetters();
			case STAMINA:
				return config.staminaLetters();
			default:
				return config.enemyLetters();
		}
	}

	/** Up to your own level is green, a little above is yellow and redFrom levels or more above is red. */
	static Color levelColor(int above, int redFrom)
	{
		return above <= 0 ? GREEN : above < redFrom ? YELLOW : RED;
	}
}
