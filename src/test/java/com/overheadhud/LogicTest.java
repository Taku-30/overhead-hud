package com.overheadhud;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.SpritePixels;
import net.runelite.api.coords.LocalPoint;
import org.junit.Test;

public class LogicTest
{
	@Test
	public void clockCountsFourThreeTwoOne()
	{
		AttackClock clock = new AttackClock();
		assertEquals(0, clock.number());
		for (int round = 0; round < 2; round++)
		{
			clock.attack(4);
			assertEquals(1, clock.number());
			for (int expected : new int[]{4, 3, 2})
			{
				clock.tick();
				assertEquals(expected, clock.number());
				assertTrue(!clock.isReady());
			}
			clock.tick();
			assertEquals(1, clock.number());
			assertTrue(clock.isReady());
		}
		clock.tick();
		assertEquals("stays on 1 while waiting", 1, clock.number());
	}

	@Test
	public void healthEstimate()
	{
		assertEquals(0, Health.estimate(0, 30, 99));
		assertEquals(99, Health.estimate(30, 30, 99));
		assertEquals(50, Health.estimate(15, 30, 99), 2);
		for (int max = 1; max < 600; max += 7)
		{
			for (int hp = 1; hp <= max; hp++)
			{
				int ratio = 1 + 29 * hp / max;
				assertEquals(hp, Health.estimate(ratio, 30, max), max / 58.0 + 1.5);
			}
		}
	}

	@Test
	public void colorsFade()
	{
		Color g = Color.GREEN, y = Color.YELLOW, r = Color.RED;
		assertEquals(g, Health.color(1, g, y, r));
		assertEquals(y, Health.color(0.5, g, y, r));
		assertEquals(r, Health.color(0, g, y, r));
	}

	@Test
	public void specCosts()
	{
		assertEquals(25, SpecCosts.forWeapon("Dragon dagger (p++)"));
		assertEquals(50, SpecCosts.forWeapon("Magic shortbow (i)"));
		assertEquals(55, SpecCosts.forWeapon("Magic shortbow"));
		assertEquals(0, SpecCosts.forWeapon("Rune scimitar"));
		assertEquals(35, SpecCosts.forWeapon("Burning claws"));
		assertEquals(75, SpecCosts.forWeapon("Keris partisan of the sun"));
		assertEquals(60, SpecCosts.forWeapon(4153, "Granite maul"));
		assertEquals(50, SpecCosts.forWeapon(24225, "Granite maul"));
	}

	@Test
	public void prayerTime()
	{
		assertEquals(-1, PrayerDrain.secondsLeft(61, 20, 0));
		assertEquals(101, PrayerDrain.secondsLeft(61, 20, 36));
	}

	@Test
	public void levelColors()
	{
		Color green = EnemyBar.levelColor(0, 10);
		Color yellow = EnemyBar.levelColor(1, 10);
		Color red = EnemyBar.levelColor(10, 10);
		assertEquals(green, EnemyBar.levelColor(-50, 10));
		assertEquals(yellow, EnemyBar.levelColor(9, 10));
		assertEquals(red, EnemyBar.levelColor(200, 10));
		assertTrue(!green.equals(yellow) && !yellow.equals(red) && green.getGreen() > green.getRed());
	}

	@Test
	public void everyPrayerIsListed()
	{
		for (net.runelite.api.Prayer p : net.runelite.api.Prayer.values())
		{
			// Ruinous Powers are not part of the normal game
			boolean listed = p.name().startsWith("RP_");
			for (HudPrayer h : HudPrayer.values())
			{
				listed |= h.prayer == p;
			}
			assertTrue(p.name(), listed);
		}
	}

	private static SpritePixels sprite(int w, int h, int color)
	{
		int[] pixels = new int[w * h];
		Arrays.fill(pixels, color);
		return (SpritePixels) Proxy.newProxyInstance(LogicTest.class.getClassLoader(), new Class[]{SpritePixels.class},
			(p, m, a) ->
			{
				switch (m.getName())
				{
					case "getWidth":
						return w;
					case "getHeight":
						return h;
					case "getPixels":
						return pixels;
					case "equals":
						return p == a[0];
					default:
						return System.identityHashCode(p);
				}
			});
	}

	@Test
	public void gameBarsAreHiddenAndRestored()
	{
		Map<Integer, SpritePixels> cache = new HashMap<>();
		cache.put(2176, sprite(30, 5, 0x00FF00));
		cache.put(2177, sprite(30, 5, 0xFF0000));
		cache.put(2200, sprite(30, 5, 0x00FFFF));
		cache.put(2201, sprite(25, 25, 0x00FF00));
		SpritePixels other = sprite(30, 7, 0x123456);
		Map<Integer, SpritePixels> overrides = new HashMap<>();
		overrides.put(2177, other);
		int[] resets = {0};
		Client client = (Client) Proxy.newProxyInstance(LogicTest.class.getClassLoader(), new Class[]{Client.class},
			(p, m, a) ->
			{
				switch (m.getName())
				{
					case "getSpriteOverrides":
						return overrides;
					case "getSprites":
						return cache.containsKey(a[1]) ? new SpritePixels[]{cache.get(a[1])} : null;
					case "createSpritePixels":
						return sprite((int) a[1], (int) a[2], 0);
					case "resetHealthBarCaches":
						resets[0]++;
						return null;
					default:
						return null;
				}
			});
		GameHealthBars bars = new GameHealthBars(client);
		bars.update(false);
		assertEquals(0, resets[0]);
		bars.update(true);
		bars.update(true);
		assertEquals("only the green and red bar", 2, overrides.size());
		assertEquals(0, overrides.get(2176).getPixels()[0]);
		assertEquals(1, resets[0]);
		overrides.put(2176, other);
		bars.update(true);
		assertTrue("hidden again after another plugin", overrides.get(2176) != other);
		bars.update(false);
		assertTrue(overrides.get(2176) == other && overrides.get(2177) == other);
		assertEquals(3, resets[0]);
	}

	@Test
	public void trueTileGlidesAndSnaps()
	{
		TileGlide glide = new TileGlide();
		assertTrue(glide.at(0.5) == null);
		glide.tick(new LocalPoint(1000, 1000, -1));
		assertEquals(1000, glide.at(0.5).getX());
		glide.tick(new LocalPoint(1256, 1128, -1));
		assertEquals(1000, glide.at(0).getX());
		assertEquals(1128, glide.at(0.5).getX());
		assertEquals(1128, glide.at(1).getY());
		glide.tick(new LocalPoint(1256, 1128, -1));
		assertEquals("stands still", 1256, glide.at(0).getX());
		glide.tick(new LocalPoint(6000, 1128, -1));
		assertEquals("teleport", 6000, glide.at(0).getX());
	}

	@Test
	public void pixelFontCoversOurTexts()
	{
		assertEquals(3 + 1 + 3 + 1 + 3, PixelFont.width("9/1"));
		for (char c : "0123456789/%:-NoSpecxNeedLvl".toCharArray())
		{
			BufferedImage img = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
			PixelFont.draw(img.createGraphics(), String.valueOf(c), 0, 0);
			int dots = 0;
			for (int i = 0; i < 64; i++)
			{
				dots += img.getRGB(i % 8, i / 8) == 0 ? 0 : 1;
			}
			assertTrue("glyph " + c, dots > 0);
		}
	}

	@Test
	public void eatingDelaysTheAttack()
	{
		assertEquals(3, FoodDelay.fromMessage("You eat the shrimps."));
		assertEquals(2, FoodDelay.fromMessage("You eat the karambwan."));
		assertEquals(0, FoodDelay.fromMessage("They heal some health."));

		AttackClock clock = new AttackClock();
		clock.delay(3);
		assertTrue("food before the fight costs nothing", clock.isReady());
		clock.attack(4);
		clock.tick();
		clock.delay(3);
		for (int expected : new int[]{7, 6, 5, 4, 3, 2})
		{
			assertEquals(expected, clock.number());
			assertTrue(!clock.isReady());
			clock.tick();
		}
		assertEquals(1, clock.number());
		assertTrue(clock.isReady());
		for (int i = 0; i < 5; i++)
		{
			clock.tick();
		}
		clock.delay(3);
		assertTrue("weapon had been ready for longer than the delay", clock.isReady());
		clock.attack(4);
		clock.tick();
		assertEquals("next cycle is normal", 4, clock.number());
	}

	@Test
	public void attackTypes()
	{
		assertEquals(AttackType.STAB, AttackType.of(17, 0, null));
		assertEquals(AttackType.SLASH, AttackType.of(17, 2, null));
		assertEquals(AttackType.STAB, AttackType.of(17, 3, null));
		assertEquals(AttackType.CRUSH, AttackType.of(0, 1, null));
		assertEquals(AttackType.CRUSH, AttackType.of(10, 2, null));
		assertEquals(AttackType.STANDARD, AttackType.of(3, 1, null));
		assertEquals(AttackType.HEAVY, AttackType.of(5, 1, null));
		assertEquals(AttackType.HEAVY, AttackType.of(7, 0, null));
		assertEquals(AttackType.LIGHT, AttackType.of(19, 3, null));
		assertEquals(AttackType.STANDARD, AttackType.of(6, 1, null));
		assertEquals("autocast", AttackType.MAGIC, AttackType.of(18, 4, null));
		assertEquals("unknown category", AttackType.CRUSH, AttackType.of(999, 0, null));
	}

	@Test
	public void runEnergyFollowsTheWiki()
	{
		assertEquals(59, RunEnergy.drain(0, 1, false));
		assertEquals(59, RunEnergy.drain(-20, 1, false));
		assertEquals(85, RunEnergy.drain(64, 99, false));
		assertEquals(85, RunEnergy.drain(90, 99, false));
		assertEquals(25, RunEnergy.drain(64, 99, true));
		assertEquals(101, RunEnergy.secondsLeft(10_000, 59));
	}
}
