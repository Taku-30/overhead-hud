package com.overheadhud;

import java.awt.Color;
import java.util.EnumSet;
import java.util.Set;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(OverheadHudConfig.GROUP)
public interface OverheadHudConfig extends Config
{
	/** Kept from the plugin's first name, so that saved settings are not lost. */
	String GROUP = "aiooverhead";

	@ConfigSection(
		name = "Visibility",
		description = "When each part is shown. Remove a whole bar in Bar order.",
		position = 0
	)
	String visibility = "visibility";

	@ConfigItem(
		keyName = "hpShow",
		name = "HP bar",
		description = "Combat or not full also shows it until your HP is full again",
		position = 0,
		section = visibility
	)
	default BarShow hpShow()
	{
		return BarShow.IN_COMBAT;
	}

	@ConfigItem(
		keyName = "prayerShow",
		name = "Prayer bar",
		description = "Combat or praying also shows it while any prayer is on",
		position = 1,
		section = visibility
	)
	default PrayerShow prayerShow()
	{
		return PrayerShow.PRAYING;
	}

	@ConfigItem(
		keyName = "specShow",
		name = "Special attack bar",
		description = "Combat or not full also shows it until your energy is full again",
		position = 2,
		section = visibility
	)
	default BarShow specShow()
	{
		return BarShow.IN_COMBAT;
	}

	@ConfigItem(
		keyName = "timerShow",
		name = "Attack timer",
		description = "When the attack timer is shown",
		position = 5,
		section = visibility
	)
	default PartShow timerShow()
	{
		return PartShow.IN_COMBAT;
	}

	@ConfigItem(
		keyName = "styleShow",
		name = "Attack style",
		description = "When the attack style box is shown",
		position = 6,
		section = visibility
	)
	default PartShow styleShow()
	{
		return PartShow.IN_COMBAT;
	}

	@ConfigItem(
		keyName = "iconShow",
		name = "Prayer icons",
		description = "Icons are only drawn for prayers that are on",
		position = 7,
		section = visibility
	)
	default PartShow iconShow()
	{
		return PartShow.ALWAYS;
	}

	@ConfigSection(
		name = "Size and position",
		description = "Width, place and scaling",
		position = 1
	)
	String general = "general";

	@ConfigItem(
		keyName = "hideDelay",
		name = "Hide delay",
		description = "How long the bars stay after combat ends",
		position = 8,
		section = visibility
	)
	@Range(min = 0, max = 60)
	@Units(Units.SECONDS)
	default int hideDelay()
	{
		return 5;
	}

	@ConfigItem(
		keyName = "playerWidth",
		name = "Player bar width",
		description = "Width of your bars",
		position = 3,
		section = general
	)
	@Range(min = 60, max = 200)
	@Units(Units.PIXELS)
	default int playerWidth()
	{
		return 96;
	}

	@ConfigItem(
		keyName = "heightOffset",
		name = "Height offset",
		description = "Moves your bars up or down",
		position = 4,
		section = general
	)
	@Range(min = -100, max = 200)
	@Units(Units.PIXELS)
	default int heightOffset()
	{
		return 30;
	}

	@ConfigSection(
		name = "HP bar",
		description = "Your hitpoints",
		position = 4,
		closedByDefault = true
	)
	String hpSection = "hpSection";

	@ConfigItem(
		keyName = "hpText",
		name = "HP text",
		description = "What is written on the bar",
		position = 1,
		section = hpSection
	)
	default HpText hpText()
	{
		return HpText.VALUE;
	}

	@ConfigItem(
		keyName = "hpFull",
		name = "Color at 100%",
		description = "Bar color at full HP",
		position = 2,
		section = hpSection
	)
	default Color hpFull()
	{
		return new Color(0x00A81C);
	}

	@ConfigItem(
		keyName = "hpHalf",
		name = "Color at 50%",
		description = "Bar color at half HP",
		position = 3,
		section = hpSection
	)
	default Color hpHalf()
	{
		return new Color(0xF0C000);
	}

	@ConfigItem(
		keyName = "hpEmpty",
		name = "Color at 0%",
		description = "Bar color when almost dead",
		position = 4,
		section = hpSection
	)
	default Color hpEmpty()
	{
		return new Color(0xD81E12);
	}

	@ConfigItem(
		keyName = "hpTextColor",
		name = "Text color",
		description = "HP text color",
		position = 5,
		section = hpSection
	)
	default Color hpTextColor()
	{
		return new Color(0xFFFFFF);
	}

	@ConfigItem(
		keyName = "hpLetters",
		name = "Text size",
		description = "Shrinks by itself if the bar is too small for it",
		position = 6,
		section = hpSection
	)
	default TextSize hpLetters()
	{
		return TextSize.NORMAL;
	}

	@ConfigItem(
		keyName = "hpHeight",
		name = "Bar height",
		description = "HP bar height",
		position = 7,
		section = hpSection
	)
	@Range(min = 6, max = 40)
	@Units(Units.PIXELS)
	default int hpHeight()
	{
		return 17;
	}

	@ConfigSection(
		name = "Prayer bar",
		description = "Your prayer points",
		position = 5,
		closedByDefault = true
	)
	String prayerSection = "prayerSection";

	@ConfigItem(
		keyName = "prayerText",
		name = "Prayer text",
		description = "Points, estimated time left, or points on the left and time on the right",
		position = 1,
		section = prayerSection
	)
	default PrayerText prayerText()
	{
		return PrayerText.POINTS;
	}

	@ConfigItem(
		keyName = "showFlick",
		name = "Show flick line",
		description = "Line that crosses the bar once every game tick",
		position = 2,
		section = prayerSection
	)
	default boolean showFlick()
	{
		return true;
	}

	@ConfigItem(
		keyName = "prayerColor",
		name = "Bar color",
		description = "Prayer bar color",
		position = 3,
		section = prayerSection
	)
	default Color prayerColor()
	{
		return new Color(0x16A3A8);
	}

	@ConfigItem(
		keyName = "flickColor",
		name = "Flick line color",
		description = "Flick line color",
		position = 4,
		section = prayerSection
	)
	default Color flickColor()
	{
		return new Color(0xFFFFFF);
	}

	@ConfigItem(
		keyName = "prayerTextColor",
		name = "Text color",
		description = "Prayer text color",
		position = 5,
		section = prayerSection
	)
	default Color prayerTextColor()
	{
		return new Color(0xFFFFFF);
	}

	@ConfigItem(
		keyName = "prayerLetters",
		name = "Text size",
		description = "Shrinks by itself if the bar is too small for it",
		position = 6,
		section = prayerSection
	)
	default TextSize prayerLetters()
	{
		return TextSize.SMALL;
	}

	@ConfigItem(
		keyName = "prayerHeight",
		name = "Bar height",
		description = "Prayer bar height",
		position = 7,
		section = prayerSection
	)
	@Range(min = 6, max = 40)
	@Units(Units.PIXELS)
	default int prayerHeight()
	{
		return 12;
	}

	@ConfigSection(
		name = "Special attack bar",
		description = "Your special attack energy",
		position = 6,
		closedByDefault = true
	)
	String specSection = "specSection";

	@ConfigItem(
		keyName = "showSpecPercent",
		name = "Show percent",
		description = "Write the energy percent",
		position = 1,
		section = specSection
	)
	default boolean showSpecPercent()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showSpecCount",
		name = "Show number of specs",
		description = "Write how many special attacks you can use",
		position = 2,
		section = specSection
	)
	default boolean showSpecCount()
	{
		return true;
	}

	@ConfigItem(
		keyName = "specReady",
		name = "Color when ready",
		description = "Color when you can use a special attack",
		position = 3,
		section = specSection
	)
	default Color specReady()
	{
		return new Color(0xE0B400);
	}

	@ConfigItem(
		keyName = "specNotReady",
		name = "Color when not ready",
		description = "Color when energy is too low or the weapon has no special attack",
		position = 4,
		section = specSection
	)
	default Color specNotReady()
	{
		return new Color(0x6B655B);
	}

	@ConfigItem(
		keyName = "specTextColor",
		name = "Text color",
		description = "Special attack text color",
		position = 5,
		section = specSection
	)
	default Color specTextColor()
	{
		return new Color(0xFFFFFF);
	}

	@ConfigItem(
		keyName = "specLetters",
		name = "Text size",
		description = "Shrinks by itself if the bar is too small for it",
		position = 6,
		section = specSection
	)
	default TextSize specLetters()
	{
		return TextSize.SMALL;
	}

	@ConfigItem(
		keyName = "specHeight",
		name = "Bar height",
		description = "Special attack bar height",
		position = 7,
		section = specSection
	)
	@Range(min = 6, max = 40)
	@Units(Units.PIXELS)
	default int specHeight()
	{
		return 12;
	}

	@ConfigSection(
		name = "Attack timer",
		description = "Ticks until your next attack",
		position = 8,
		closedByDefault = true
	)
	String timerSection = "timerSection";

	@ConfigItem(
		keyName = "timerColor",
		name = "Number color",
		description = "Color of the counting numbers",
		position = 1,
		section = timerSection
	)
	default Color timerColor()
	{
		return new Color(0xF4E9C4);
	}

	@ConfigItem(
		keyName = "timerHitColor",
		name = "Color of number 1",
		description = "Color on the tick you can attack",
		position = 2,
		section = timerSection
	)
	default Color timerHitColor()
	{
		return new Color(0x5DFF6E);
	}

	@ConfigItem(
		keyName = "timerNumberSize",
		name = "Number size",
		description = "Works with Match bar height too. Shrinks if the box is too small for it.",
		position = 3,
		section = timerSection
	)
	default TextSize timerNumberSize()
	{
		return TextSize.BIG;
	}

	@ConfigItem(
		keyName = "timerBox",
		name = "Box size",
		description = "Not used when Match bar height is on",
		position = 4,
		section = timerSection
	)
	@Range(min = 16, max = 80)
	@Units(Units.PIXELS)
	default int timerBox()
	{
		return 39;
	}

	@ConfigSection(
		name = "Overhead prayers",
		description = "Prayer icons above the bars",
		position = 10,
		closedByDefault = true
	)
	String iconSection = "iconSection";

	@ConfigItem(
		keyName = "shownPrayers",
		name = "Show prayers",
		description = "Which active prayers are shown. Selected uses the list below.",
		position = 0,
		section = iconSection
	)
	default PrayerFilter shownPrayers()
	{
		return PrayerFilter.ALL;
	}

	@ConfigItem(
		keyName = "protectSize",
		name = "Protect icon size",
		description = "Size of protection prayer icons",
		position = 1,
		section = iconSection
	)
	@Range(min = 12, max = 60)
	@Units(Units.PIXELS)
	default int protectSize()
	{
		return 25;
	}

	@ConfigItem(
		keyName = "otherSize",
		name = "Other icon size",
		description = "Size of the other icons",
		position = 2,
		section = iconSection
	)
	@Range(min = 8, max = 60)
	@Units(Units.PIXELS)
	default int otherSize()
	{
		return 18;
	}

	@ConfigItem(
		keyName = "selectedPrayers",
		name = "Selected prayers",
		description = "Used when Show prayers is Selected. Ctrl-click picks several.",
		position = 5,
		section = iconSection
	)
	default Set<HudPrayer> selectedPrayers()
	{
		return EnumSet.of(
			HudPrayer.PROTECT_FROM_MELEE, HudPrayer.PROTECT_FROM_MISSILES, HudPrayer.PROTECT_FROM_MAGIC,
			HudPrayer.ZEAL, HudPrayer.PIETY, HudPrayer.RIGOUR, HudPrayer.AUGURY);
	}

	@ConfigSection(
		name = "Enemy bar",
		description = "HP bar above your target",
		position = 11,
		closedByDefault = true
	)
	String enemySection = "enemySection";

	@ConfigItem(
		keyName = "showEnemy",
		name = "Show enemy bar",
		description = "Draw an HP bar above your target",
		position = 0,
		section = enemySection
	)
	default boolean showEnemy()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showName",
		name = "Show name",
		description = "Write the name",
		position = 1,
		section = enemySection
	)
	default boolean showName()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showLevel",
		name = "Show level",
		description = "Write the combat level",
		position = 2,
		section = enemySection
	)
	default boolean showLevel()
	{
		return true;
	}

	@ConfigItem(
		keyName = "levelColor",
		name = "Level color",
		description = "Dynamic: green up to your level, yellow a little above, red far above",
		position = 3,
		section = enemySection
	)
	default LevelColor levelColor()
	{
		return LevelColor.DYNAMIC;
	}

	@ConfigItem(
		keyName = "fixedLevelColor",
		name = "Fixed level color",
		description = "Used when Level color is Fixed",
		position = 4,
		section = enemySection
	)
	default Color fixedLevelColor()
	{
		return new Color(0xFFE14D);
	}

	@ConfigItem(
		keyName = "enemyText",
		name = "HP text",
		description = "HP is an estimate, because the game only sends the length of the bar",
		position = 6,
		section = enemySection
	)
	default HpText enemyText()
	{
		return HpText.BOTH;
	}

	@ConfigItem(
		keyName = "enemyFull",
		name = "Color at 100%",
		description = "Bar color at full HP",
		position = 7,
		section = enemySection
	)
	default Color enemyFull()
	{
		return new Color(0x00A81C);
	}

	@ConfigItem(
		keyName = "enemyHalf",
		name = "Color at 50%",
		description = "Bar color at half HP",
		position = 8,
		section = enemySection
	)
	default Color enemyHalf()
	{
		return new Color(0xF0C000);
	}

	@ConfigItem(
		keyName = "enemyEmpty",
		name = "Color at 0%",
		description = "Bar color when almost dead",
		position = 9,
		section = enemySection
	)
	default Color enemyEmpty()
	{
		return new Color(0xD81E12);
	}

	@ConfigItem(
		keyName = "enemyTextColor",
		name = "Text color",
		description = "Enemy HP text color",
		position = 10,
		section = enemySection
	)
	default Color enemyTextColor()
	{
		return new Color(0xFFFFFF);
	}

	@ConfigItem(
		keyName = "enemyLetters",
		name = "Text size",
		description = "Shrinks by itself if the bar is too small for it",
		position = 11,
		section = enemySection
	)
	default TextSize enemyLetters()
	{
		return TextSize.NORMAL;
	}

	@ConfigItem(
		keyName = "enemyWidth",
		name = "Bar width",
		description = "Enemy bar width. Used when Same as is Own settings.",
		position = 12,
		section = enemySection
	)
	@Range(min = 60, max = 240)
	@Units(Units.PIXELS)
	default int enemyWidth()
	{
		return 106;
	}

	@ConfigItem(
		keyName = "enemyHeight",
		name = "Bar height",
		description = "Enemy bar height. Used when Same as is Own settings.",
		position = 13,
		section = enemySection
	)
	@Range(min = 6, max = 40)
	@Units(Units.PIXELS)
	default int enemyHeight()
	{
		return 17;
	}

	@ConfigItem(
		keyName = "enemyOffset",
		name = "Height offset",
		description = "Moves the enemy bar up or down",
		position = 14,
		section = enemySection
	)
	@Range(min = -100, max = 200)
	@Units(Units.PIXELS)
	default int enemyOffset()
	{
		return 15;
	}

	@ConfigItem(
		keyName = "anchor",
		name = "Follow",
		description = "Automatic follows the true tile smoothly when True Tile Movement is on, otherwise your character",
		position = 5,
		section = general
	)
	default Anchor anchor()
	{
		return Anchor.AUTOMATIC;
	}

	@ConfigItem(
		keyName = "timerMatch",
		name = "Match bar height",
		description = "Scales the timer to the height of the bars next to it",
		position = 1,
		section = timerSection
	)
	default boolean timerMatch()
	{
		return true;
	}

	@ConfigItem(
		keyName = "redLevels",
		name = "Red from levels above",
		description = "How many levels above you turns the level red. Below that it is yellow.",
		position = 4,
		section = enemySection
	)
	@Range(min = 2, max = 100)
	default int redLevels()
	{
		return 10;
	}

	@ConfigItem(
		keyName = "nameLetters",
		name = "Name and level size",
		description = "Size of the name and level",
		position = 14,
		section = enemySection
	)
	default TextSize nameLetters()
	{
		return TextSize.NORMAL;
	}

	@ConfigItem(
		keyName = "hideGameBars",
		name = "Hide game health bars",
		description = "Hides the game's own health bars from everyone, not only you and your target. Not used in the Wilderness or PvP areas.",
		position = 9,
		section = visibility
	)
	default boolean hideGameBars()
	{
		return false;
	}

	@ConfigItem(
		keyName = "counterStretched",
		name = "Counter Stretched Mode",
		description = "Keeps bars and icons the size you set, although Stretched Mode enlarges the game",
		position = 7,
		section = general
	)
	default boolean counterStretched()
	{
		return true;
	}

	@ConfigItem(
		keyName = "otherSide",
		name = "Other prayers side",
		description = "Side of the protection prayer where the other prayers are drawn",
		position = 3,
		section = iconSection
	)
	default Side otherSide()
	{
		return Side.RIGHT;
	}

	@ConfigItem(
		keyName = "otherStacking",
		name = "Other prayers stacking",
		description = "Row goes sideways, Column goes upwards and Overlapping is a tight row",
		position = 4,
		section = iconSection
	)
	default Stacking otherStacking()
	{
		return Stacking.ROW;
	}

	@ConfigItem(
		keyName = "enemyOverlap",
		name = "Overlap",
		description = "When the enemy bar and your bars would cover each other: draw it on top, behind, or lift it above yours",
		position = 15,
		section = enemySection
	)
	default Overlap enemyOverlap()
	{
		return Overlap.AVOID;
	}

	@ConfigItem(
		keyName = "enemyLook",
		name = "Same as",
		description = "Copies the size and text size of one of your bars. HP copies its colors too, others use the colors below.",
		position = 1,
		section = enemySection
	)
	default EnemyLook enemyLook()
	{
		return EnemyLook.OWN;
	}

	@ConfigItem(
		keyName = "showHeal",
		name = "Show food healing",
		description = "Shows how much the food under the mouse would heal",
		position = 20,
		section = hpSection
	)
	default boolean showHeal()
	{
		return true;
	}

	@ConfigItem(
		keyName = "healColor",
		name = "Healing color",
		description = "Used when nothing would be wasted",
		position = 21,
		section = hpSection
	)
	default Color healColor()
	{
		return new Color(0xA8E6A1);
	}

	@ConfigItem(
		keyName = "overhealColor",
		name = "Overheal color",
		description = "Used when the food heals more than you are missing",
		position = 22,
		section = hpSection
	)
	default Color overhealColor()
	{
		return new Color(0xF4F7E8);
	}

	@ConfigItem(
		keyName = "foodDelay",
		name = "Include eating delay",
		description = "Adds the delay from eating to the timer",
		position = 20,
		section = timerSection
	)
	default boolean foodDelay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showPrayerRestore",
		name = "Show potion restore",
		description = "Shows how much the potion under the mouse would restore",
		position = 20,
		section = prayerSection
	)
	default boolean showPrayerRestore()
	{
		return true;
	}

	@ConfigItem(
		keyName = "prayerRestoreColor",
		name = "Restore color",
		description = "Used when nothing would be wasted",
		position = 21,
		section = prayerSection
	)
	default Color prayerRestoreColor()
	{
		return new Color(0xA6E8EA);
	}

	@ConfigItem(
		keyName = "prayerOverColor",
		name = "Over-restore color",
		description = "Used when the potion restores more than you are missing",
		position = 22,
		section = prayerSection
	)
	default Color prayerOverColor()
	{
		return new Color(0xF4F7E8);
	}

	@ConfigItem(
		keyName = "showSpecRestore",
		name = "Show potion restore",
		description = "Shows what the Surge potion under the mouse would restore. Does not know its five minute cooldown.",
		position = 20,
		section = specSection
	)
	default boolean showSpecRestore()
	{
		return true;
	}

	@ConfigItem(
		keyName = "specRestoreColor",
		name = "Restore color",
		description = "Used when nothing would be wasted",
		position = 21,
		section = specSection
	)
	default Color specRestoreColor()
	{
		return new Color(0xF6E59A);
	}

	@ConfigItem(
		keyName = "specOverColor",
		name = "Over-restore color",
		description = "Used when the potion restores more than you are missing",
		position = 22,
		section = specSection
	)
	default Color specOverColor()
	{
		return new Color(0xF4F7E8);
	}

	@ConfigSection(
		name = "Frame",
		description = "Border and corners of the bars as one whole. Also used by the enemy bar.",
		position = 3,
		closedByDefault = true
	)
	String frameSection = "frameSection";

	@ConfigItem(
		keyName = "barCorner",
		name = "Corner rounding",
		description = "0 is square. Rounds the whole group of bars, not each bar.",
		position = 0,
		section = frameSection
	)
	@Range(min = 0, max = 20)
	@Units(Units.PIXELS)
	default int barCorner()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "barBorder",
		name = "Border thickness",
		description = "0 removes the outer border. Lines between the bars have their own setting.",
		position = 1,
		section = frameSection
	)
	@Range(min = 0, max = 6)
	@Units(Units.PIXELS)
	default int barBorder()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "barBorderColor",
		name = "Border color",
		description = "Outer border",
		position = 2,
		section = frameSection
	)
	@Alpha
	default Color barBorderColor()
	{
		return new Color(0x0B0A09);
	}

	@ConfigItem(
		keyName = "barLine",
		name = "Line between bars",
		description = "Works without the border too. 0 removes the lines.",
		position = 3,
		section = frameSection
	)
	@Range(min = 0, max = 6)
	@Units(Units.PIXELS)
	default int barLine()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "barLineColor",
		name = "Line color",
		description = "Lines between the bars",
		position = 4,
		section = frameSection
	)
	@Alpha
	default Color barLineColor()
	{
		return Draw.BORDER;
	}

	@ConfigItem(
		keyName = "timerDistance",
		name = "Distance from bars",
		description = "0 joins the box to the bars",
		position = 30,
		section = timerSection
	)
	@Range(min = 0, max = 100)
	@Units(Units.PIXELS)
	default int timerDistance()
	{
		return 2;
	}

	@ConfigItem(
		keyName = "timerBackground",
		name = "Background color",
		description = "Color of the box",
		position = 31,
		section = timerSection
	)
	@Alpha
	default Color timerBackground()
	{
		return new Color(0x24211D);
	}

	@ConfigItem(
		keyName = "timerCorner",
		name = "Corner rounding",
		description = "0 is square",
		position = 32,
		section = timerSection
	)
	@Range(min = 0, max = 20)
	@Units(Units.PIXELS)
	default int timerCorner()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "timerBorder",
		name = "Border thickness",
		description = "0 removes the border",
		position = 33,
		section = timerSection
	)
	@Range(min = 0, max = 6)
	@Units(Units.PIXELS)
	default int timerBorder()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "timerBorderColor",
		name = "Border color",
		description = "Border of the box",
		position = 34,
		section = timerSection
	)
	@Alpha
	default Color timerBorderColor()
	{
		return new Color(0x0B0A09);
	}

	@ConfigItem(
		keyName = "timerBorderHit",
		name = "Color border on number 1",
		description = "The border takes the color of number 1 when you can attack",
		position = 35,
		section = timerSection
	)
	default boolean timerBorderHit()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showMarks",
		name = "Show tick marks",
		description = "One small mark for every tick of the weapon speed",
		position = 36,
		section = timerSection
	)
	default boolean showMarks()
	{
		return true;
	}

	@ConfigItem(
		keyName = "markColor",
		name = "Tick mark color",
		description = "Ticks that are left",
		position = 37,
		section = timerSection
	)
	@Alpha
	default Color markColor()
	{
		return new Color(0xF4E9C4);
	}

	@ConfigItem(
		keyName = "markEmptyColor",
		name = "Used tick color",
		description = "Ticks that have passed",
		position = 38,
		section = timerSection
	)
	@Alpha
	default Color markEmptyColor()
	{
		return new Color(0x5A544B);
	}

	@ConfigItem(
		keyName = "markHeight",
		name = "Tick mark height",
		description = "Height of the marks",
		position = 39,
		section = timerSection
	)
	@Range(min = 1, max = 12)
	@Units(Units.PIXELS)
	default int markHeight()
	{
		return 3;
	}

	@ConfigSection(
		name = "Attack style",
		description = "Stab, slash, crush, ranged or magic above the attack timer",
		position = 9,
		closedByDefault = true
	)
	String styleSection = "styleSection";

	@ConfigItem(
		keyName = "styleDisplay",
		name = "Display",
		description = "Text or the icon of the attack type",
		position = 1,
		section = styleSection
	)
	default StyleDisplay styleDisplay()
	{
		return StyleDisplay.ICON;
	}

	@ConfigItem(
		keyName = "styleLetters",
		name = "Text size",
		description = "Shrinks by itself to fit the width of the timer",
		position = 2,
		section = styleSection
	)
	default TextSize styleLetters()
	{
		return TextSize.SMALL;
	}

	@ConfigItem(
		keyName = "styleTextColor",
		name = "Text color",
		description = "Attack style text color",
		position = 3,
		section = styleSection
	)
	default Color styleTextColor()
	{
		return new Color(0xFFFFFF);
	}

	@ConfigItem(
		keyName = "styleIconSize",
		name = "Icon size",
		description = "Size of the picture",
		position = 4,
		section = styleSection
	)
	@Range(min = 8, max = 60)
	@Units(Units.PIXELS)
	default int styleIconSize()
	{
		return 22;
	}

	@ConfigItem(
		keyName = "styleDistance",
		name = "Distance from timer",
		description = "0 joins the box to the timer",
		position = 5,
		section = styleSection
	)
	@Range(min = 0, max = 100)
	@Units(Units.PIXELS)
	default int styleDistance()
	{
		return 2;
	}

	@ConfigItem(
		keyName = "styleBackground",
		name = "Background color",
		description = "Color of the box",
		position = 6,
		section = styleSection
	)
	@Alpha
	default Color styleBackground()
	{
		return new Color(0x24211D);
	}

	@ConfigItem(
		keyName = "styleCorner",
		name = "Corner rounding",
		description = "0 is square",
		position = 7,
		section = styleSection
	)
	@Range(min = 0, max = 20)
	@Units(Units.PIXELS)
	default int styleCorner()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "styleBorder",
		name = "Border thickness",
		description = "0 removes the border",
		position = 8,
		section = styleSection
	)
	@Range(min = 0, max = 6)
	@Units(Units.PIXELS)
	default int styleBorder()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "styleBorderColor",
		name = "Border color",
		description = "Border of the box",
		position = 9,
		section = styleSection
	)
	@Alpha
	default Color styleBorderColor()
	{
		return new Color(0x0B0A09);
	}

	@ConfigSection(
		name = "Bar order",
		description = "Which bars you have and their order from top to bottom",
		position = 2,
		closedByDefault = true
	)
	String orderSection = "orderSection";

	@ConfigItem(
		keyName = "bar1",
		name = "Bar 1 (top)",
		description = "None leaves the place empty. A bar picked twice is drawn once.",
		position = 0,
		section = orderSection
	)
	default Bar bar1()
	{
		return Bar.HP;
	}

	@ConfigItem(
		keyName = "bar2",
		name = "Bar 2",
		description = "None leaves the place empty. A bar picked twice is drawn once.",
		position = 1,
		section = orderSection
	)
	default Bar bar2()
	{
		return Bar.PRAYER;
	}

	@ConfigItem(
		keyName = "bar3",
		name = "Bar 3",
		description = "None leaves the place empty. A bar picked twice is drawn once.",
		position = 2,
		section = orderSection
	)
	default Bar bar3()
	{
		return Bar.SPEC;
	}

	@ConfigItem(
		keyName = "bar4",
		name = "Bar 4",
		description = "None leaves the place empty. A bar picked twice is drawn once.",
		position = 3,
		section = orderSection
	)
	default Bar bar4()
	{
		return Bar.STAMINA;
	}

	@ConfigSection(
		name = "Stamina bar",
		description = "Run energy",
		position = 7,
		closedByDefault = true
	)
	String staminaSection = "staminaSection";

	@ConfigItem(
		keyName = "staminaIdle",
		name = "Stamina out of combat",
		description = "While running needs movement. When run is on follows the run button.",
		position = 3,
		section = visibility
	)
	default StaminaShow staminaIdle()
	{
		return StaminaShow.RUNNING;
	}

	@ConfigItem(
		keyName = "staminaCombat",
		name = "Stamina in combat",
		description = "While running needs movement. When run is on follows the run button.",
		position = 4,
		section = visibility
	)
	default StaminaShow staminaCombat()
	{
		return StaminaShow.NEVER;
	}

	@ConfigItem(
		keyName = "staminaText",
		name = "Stamina text",
		description = "Points, estimated running time left, or points on the left and time on the right",
		position = 2,
		section = staminaSection
	)
	default PrayerText staminaText()
	{
		return PrayerText.POINTS;
	}

	@ConfigItem(
		keyName = "staminaOn",
		name = "Color when run is on",
		description = "Bar color when the run button is on",
		position = 3,
		section = staminaSection
	)
	default Color staminaOn()
	{
		return new Color(0xB8743A);
	}

	@ConfigItem(
		keyName = "staminaOff",
		name = "Color when run is off",
		description = "Bar color when the run button is off",
		position = 4,
		section = staminaSection
	)
	default Color staminaOff()
	{
		return new Color(0x6B5644);
	}

	@ConfigItem(
		keyName = "staminaTextColor",
		name = "Text color",
		description = "Stamina text color",
		position = 5,
		section = staminaSection
	)
	default Color staminaTextColor()
	{
		return new Color(0xFFFFFF);
	}

	@ConfigItem(
		keyName = "staminaLetters",
		name = "Text size",
		description = "Shrinks by itself if the bar is too small for it",
		position = 6,
		section = staminaSection
	)
	default TextSize staminaLetters()
	{
		return TextSize.SMALL;
	}

	@ConfigItem(
		keyName = "staminaHeight",
		name = "Bar height",
		description = "Stamina bar height",
		position = 7,
		section = staminaSection
	)
	@Range(min = 6, max = 40)
	@Units(Units.PIXELS)
	default int staminaHeight()
	{
		return 12;
	}

	@ConfigItem(
		keyName = "showStaminaRestore",
		name = "Show potion restore",
		description = "Shows how much run energy the item under the mouse would restore",
		position = 8,
		section = staminaSection
	)
	default boolean showStaminaRestore()
	{
		return true;
	}

	@ConfigItem(
		keyName = "staminaRestoreColor",
		name = "Restore color",
		description = "Used when nothing would be wasted",
		position = 9,
		section = staminaSection
	)
	default Color staminaRestoreColor()
	{
		return new Color(0xF0CFA8);
	}

	@ConfigItem(
		keyName = "staminaOverColor",
		name = "Over-restore color",
		description = "Used when the potion restores more than you are missing",
		position = 10,
		section = staminaSection
	)
	default Color staminaOverColor()
	{
		return new Color(0xF4F7E8);
	}
}
