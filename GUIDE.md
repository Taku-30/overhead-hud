# Overhead HUD: tester's guide

Suomeksi: [OHJE.md](OHJE.md)

This guide is for testers who run the plugin from its source code. It is test version 0.9.4 by Taku-30, and RuneLite has not reviewed it. It runs in its own RuneLite development client and does not change your normal RuneLite.

## 1. Install once

1. Install IntelliJ IDEA (the free Community version is enough): https://www.jetbrains.com/idea/download
2. Install Java 11 (Eclipse Temurin): https://adoptium.net/temurin/releases/?version=11
   You can also let IntelliJ download it in step 2.4.

## 2. Open the project

1. Unzip into a normal folder, for example `Documents\overhead-hud`.
2. IntelliJ: **File > Open** and pick the folder that contains `build.gradle`.
3. Accept **Trust Project** and wait while Gradle downloads RuneLite. The first time takes longest.
4. If it complains about the Java version: **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JVM** and pick 11.

## 3. Start

- Click the elephant icon (Gradle) on the right edge of IntelliJ, open **Tasks > application** and double-click **run**.
- Or type in IntelliJ's terminal, in the project folder: `.\gradlew.bat run` (Windows) or `./gradlew run` (Mac and Linux).

RuneLite opens in developer mode. Open the settings with the wrench icon, search for **Overhead HUD** and check that it is on.

## 4. Log in

**Jagex account:** open RuneLite's side panel, click the Jagex login icon and choose **Add Jagex Account**. Pick a character and press **Play Now**.

If you do not see it, this is RuneLite's older way:

1. Open **RuneLite (configure)** from the Start menu.
2. Type `--insecure-write-credentials` into **Client arguments** and save.
3. Start RuneLite once from the Jagex Launcher. It creates the file `.runelite/credentials.properties`.
4. Close RuneLite and start the plugin again as in section 3.

> **Keep your account safe:** that file lets anyone into your account without a password. Do not share it with anyone, not even the author of this plugin, and do not add it to GitHub. Delete it and the argument from step 2 when you stop testing.

## 5. Test

You do not have to go through everything. The first ten rows already tell a lot.

For the test, turn off **All Overhead Prayers**, **PlatyPlates** and other plugins that draw the same things above your character.

Start with a weak enemy, such as a chicken or a cow.

| Test | You should see |
|---|---|
| Stand still with no prayer on | Nothing |
| Turn on Protect from Melee | Prayer bar and icon |
| Visibility: "Prayer bar" = In combat and "Prayer icons" = In combat | Prayer bar and icon disappear out of combat |
| Visibility: HP, Prayer and Spec = Always, Attack timer and style = In combat | Bars are always there, boxes only in combat |
| "HP bar" = Combat or not full, HP not full after combat | The bar stays until your HP is full |
| "Attack timer" and "Attack style" = Never | No boxes, not even in combat |
| Attack with a 4-tick weapon | Green 1 on the hit, then 4, 3, 2 and green 1 again |
| Switch a ranged weapon to rapid | The timer is one tick shorter |
| Eat food while the timer is counting | 3 ticks are added (karambwan 2) |
| Eat food and a karambwan on the same tick (members) | 5 ticks are added |
| Point at food with HP missing | A pale green part of the HP bar shows the healing |
| Same, when the food heals too much | That part is almost white |
| Point at a prayer potion or super restore (members) | The prayer bar shows how much it restores |
| Point at a Surge potion (members) | The spec bar shows 25% more |
| Frame: "Corner rounding" 8, "Border thickness" 0 and 3 | The bars are rounded as one group, the border disappears and gets thicker |
| Frame: "Border thickness" 0, "Line between bars" 1-3 | No border, but a line between the bars |
| Run out of combat | The stamina bar appears and disappears about 2 s after you stop |
| Visibility: "Stamina in combat" = Always, press the run button | The bar changes color |
| Visibility: "Stamina in combat" = When run is on | The bar is there only when run is on |
| Point at an energy or stamina potion while the bar is visible | The restored amount, almost white if it is too much |
| Bar order: swap Bar 1-4, set one to None | The order changes, None leaves the bar out |
| Attack timer: "Distance from bars" 0 | The box joins the bars with one shared border |
| Change the attack style in combat options | The icon or text changes (Stab, Slash, Crush, Magic) |
| Change ranged weapon, "Display" = Icon | Thrown: dart (Light), bow: arrows (Standard), crossbow: bolts (Heavy) |
| Change the timer's "Number size" with "Match bar height" on | The number changes, the box does not |
| An enemy hits you while the timer is counting | The timer does not restart |
| Change weapon | The marks and count on the spec bar change |
| Hit an enemy | The enemy's HP drops and its color fades |
| Try all five text sizes | Text is sharp and centered; text that is too big shrinks |
| "Prayer text" = Both, prayer on | Points on the left, time on the right |
| "Other prayers side" and "stacking" | Protection prayers stay in the middle, the others move to the chosen side |
| Stretched Mode on, "Counter Stretched Mode" on and off | The bars get smaller and larger |
| Stand right next to an enemy, "Overlap" = Avoid | The enemy bar moves above your bars |
| Same, "Overlap" = Enemy on top and Enemy behind | The enemy bar is drawn over or behind yours |
| Enemy bar: "Same as" = HP | Same size, text size and colors as your own HP bar |
| "Same as" = Prayer, Special attack or Stamina | Size and text size change, colors stay the enemy bar's own |
| Hold a spec weapon in a bank (members) | Marks and number of specs match the weapon |
| Change bar heights with "Match bar height" on | The timer is as tall as all the bars together |
| Turn on any prayer, "Show prayers" = All | The icon is above the HP bar |
| Run with True Tile Movement on, "Follow" = Automatic | The bars follow the moving character, not the outline left behind |
| Same, "Follow" = True tile (smooth) | The bars glide from one true tile to the next |
| Same, "Follow" = True tile | The bars jump from tile to tile once per tick |
| Look at enemies of different levels | Your level or below is green, 1-9 above yellow, 10 or more above red |
| Turn on "Hide game health bars", hit an enemy | The game's green and red bars disappear from everyone |
| Turn that setting or the whole plugin off | The game's bars come back |
| End combat | The bars disappear about 9 s after the last hit (4 s + 5 s hide delay) |

If the game's own HP bar or prayer icon is under the HUD, adjust **Height offset**.

## 6. Making changes

Edit the code, close the development client and press `run` again. The logic tests run with `gradlew.bat test`.

| What | Where |
|---|---|
| Special attack costs | `SpecCosts.java` |
| Animations that are not attacks | `NOT_ATTACKS`, `OverheadHudPlugin.java` |
| Spell animations | `SPELL_CASTS`, `OverheadHudPlugin.java` |
| Prayer icons | `HudPrayer.java` |
| Settings | `OverheadHudConfig.java` |

## 7. Known limits

- **The attack timer** detects attacks from your animation. The eating delay is read from the game's "You eat" message, so wine and other drinks are not included. Special cases (such as the harmonised staff) are missing.
- **The food and potion preview** uses RuneLite's own Item Stats plugin.
- **Attack style** comes from a table of weapon types. The newest types are missing from it, and those use the weapon's best attack bonus.
- **Stamina time** estimates how long the energy lasts if you run all the time. It assumes that a stamina potion lasts until the end and ignores the ring of endurance.
- **The Surge potion preview** does not know the potion's five-minute cooldown.
- **Special attack costs** are a hand-written list that has not been fully checked. A missing weapon shows "No spec".
- **Zeal** is shown as text because its icon number is missing. The number 1423 for **Mystic Vigour** is an assumption.
- **Enemy HP** is an estimate, because the game only sends the length of the bar.
- **Hiding the game's health bars** affects all players and enemies, because the game cannot hide just one. Special bars (such as those of some raids) stay visible. Hiding is off in the Wilderness and PvP areas.

## 8. Send feedback

Copy this and fill it in:

```
Version: 0.9.4
What I did:
What should have happened:
What happened:
Weapon, enemy and place:
Stretched Mode on (yes/no):
Other plugins above the character:
Picture or video:
```

If the plugin does not start, copy the first error line and about 20 lines after it from IntelliJ's **Run** or **Build** window. Do not send the `credentials.properties` file.
