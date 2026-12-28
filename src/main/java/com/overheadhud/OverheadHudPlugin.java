package com.overheadhud;

import com.google.inject.Provides;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.Skill;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.InteractingChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.game.ItemEquipmentStats;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;
import net.runelite.client.game.NPCManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDependency;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.itemstats.ItemStatPlugin;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Overhead HUD",
	description = "HP, prayer, special attack and stamina bars, attack timer and active prayers above your character, and an enemy HP bar",
	tags = {"overhead", "hp", "prayer", "special", "stamina", "attack", "timer", "npc"}
)
@PluginDependency(ItemStatPlugin.class)
public class OverheadHudPlugin extends Plugin
{
	private static final double TICK_MS = 600;
	/** Combat counts as ongoing this long after the last hit. The hide delay from the settings comes on top. */
	private static final long BETWEEN_HITS_NS = 4_000_000_000L;
	private static final int IN_WILDERNESS_VARBIT = 5963;
	private static final int IN_PVP_AREA_VARBIT = 8121;
	/** Ticks left of the stamina potion, 0 without one. */
	private static final int STAMINA_POTION_VARBIT = 24;
	/** The stamina bar stays this many ticks after the last step, so that it does not blink. */
	private static final int RUNNING_LINGER = 3;
	private static final int UNARMED_SPEED = 4;
	private static final int SPELL_SPEED = 5;
	private static final int RAPID_STYLE = 1;
	private static final int SALAMANDER_CATEGORY = 6;

	/** Player animations that are not attacks: eating or drinking, and common blocks. Extend while testing. */
	private static final Set<Integer> NOT_ATTACKS = Set.of(829, 403, 404, 424, 425, 1156, 4177);
	/** Standard spellbook combat casts (always 5 ticks). */
	private static final Set<Integer> SPELL_CASTS = Set.of(711, 1162, 1167, 7855, 1978, 1979, 8972, 8977, 10091, 10092);

	/** Message sent by the True Tile Movement Animations plugin. */
	private static final String MOVEMENT_NAMESPACE = "true-tile-movement-animation";
	private static final String MOVEMENT_NAME = "True Tile Movement";
	private static final String MOVEMENT_LOCATION = "local-player-model-location";
	/** The message comes at least once per tick, so after two silent ticks the model is no longer trusted. */
	private static final long MOVEMENT_MAX_AGE_NS = 1_200_000_000L;

	@Inject
	private Client client;
	@Inject
	private OverheadHudConfig config;
	@Inject
	private OverlayManager overlayManager;
	@Inject
	private ItemManager itemManager;
	@Inject
	private NPCManager npcManager;
	@Inject
	private PluginManager pluginManager;
	@Inject
	private ClientThread clientThread;
	@Inject
	private GameHealthBars gameHealthBars;
	@Inject
	private PlayerOverlay playerOverlay;

	private final AttackClock clock = new AttackClock();
	private final List<HudPrayer> visiblePrayers = new ArrayList<>();

	private long tickStart = System.nanoTime();
	private long lastCombat;
	private boolean everInCombat;
	private boolean animationChanged;
	private int foodTicks;
	private int lastFrame;

	private final TileGlide glide = new TileGlide();
	private boolean trueTileMovementOn;
	private Rectangle playerBounds;
	private LocalPoint movementModel;
	private long movementTime;

	private NPC target;
	private int targetMaxHp;
	private int targetHp;
	private double targetFraction = 1;

	private WorldPoint lastTile;
	private int ticksSinceRun = RUNNING_LINGER + 1;
	private boolean runOn;
	private int runSeconds;

	private int specEnergy;
	private int specCost;
	private AttackType attackType;
	private boolean praying;
	private int prayerSeconds = -1;

	@Provides
	OverheadHudConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(OverheadHudConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(playerOverlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(playerOverlay);
		clientThread.invoke(() -> gameHealthBars.update(false));
		reset();
	}

	private void reset()
	{
		clock.reset();
		movementModel = null;
		glide.reset();
		playerBounds = null;
		setTarget(null);
		everInCombat = false;
		animationChanged = false;
		foodTicks = 0;
		visiblePrayers.clear();
		praying = false;
		lastTile = null;
		ticksSinceRun = RUNNING_LINGER + 1;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			reset();
		}
	}

	@Subscribe
	public void onInteractingChanged(InteractingChanged event)
	{
		Player me = client.getLocalPlayer();
		if (me == null)
		{
			return;
		}
		Actor source = event.getSource();
		if (source == me && isAttackable(event.getTarget()))
		{
			setTarget((NPC) event.getTarget());
		}
		else if (event.getTarget() == me && isAttackable(source))
		{
			NPC npc = (NPC) source;
			if (target == null)
			{
				setTarget(npc);
			}
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		if (event.getNpc() == target)
		{
			setTarget(null);
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		Actor actor = event.getActor();
		boolean myHit = event.getHitsplat().isMine();
		if (myHit && actor instanceof NPC)
		{
			markCombat();
		}
		else if (actor == client.getLocalPlayer() && (target != null || actor.getInteracting() != null))
		{
			markCombat();
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		boolean fromGame = event.getType() == ChatMessageType.SPAM || event.getType() == ChatMessageType.GAMEMESSAGE;
		if (fromGame && config.foodDelay())
		{
			// Food and karambwan eaten on the same tick add up.
			foodTicks += FoodDelay.fromMessage(event.getMessage());
		}
	}

	@Subscribe
	public void onPluginMessage(PluginMessage event)
	{
		if (!MOVEMENT_NAMESPACE.equals(event.getNamespace()) || !MOVEMENT_LOCATION.equals(event.getName()))
		{
			return;
		}
		Map<String, Object> data = event.getData();
		movementModel = null;
		if (data != null && Boolean.TRUE.equals(data.get("active"))
			&& data.get("x") instanceof Number && data.get("y") instanceof Number && data.get("worldView") instanceof Number)
		{
			movementModel = new LocalPoint(((Number) data.get("x")).intValue(), ((Number) data.get("y")).intValue(),
				((Number) data.get("worldView")).intValue());
			movementTime = System.nanoTime();
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (event.getActor() == client.getLocalPlayer())
		{
			animationChanged = true;
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		tickStart = System.nanoTime();
		Player me = client.getLocalPlayer();
		if (me == null)
		{
			return;
		}

		glide.tick(LocalPoint.fromWorld(me.getWorldView(), me.getWorldLocation()));
		trueTileMovementOn = findTrueTileMovement();
		gameHealthBars.update(config.hideGameBars() && !isPvp());
		ItemEquipmentStats weapon = readWeapon();
		attackType = AttackType.of(client.getVarbitValue(VarbitID.COMBAT_WEAPON_CATEGORY),
			client.getVarpValue(VarPlayerID.COM_MODE), weapon);
		clock.tick();
		clock.delay(foodTicks);
		foodTicks = 0;
		if (clock.isReady() && isAttacking(me))
		{
			clock.attack(attackSpeed(weapon, me.getAnimation()));
			setTarget((NPC) me.getInteracting());
			markCombat();
		}
		animationChanged = false;
		lastFrame = me.getAnimationFrame();

		if (isAttackable(me.getInteracting()))
		{
			setTarget((NPC) me.getInteracting());
		}
		else if (!isInCombat())
		{
			setTarget(null);
		}
		if (!isInCombat())
		{
			clock.reset();
		}
		updateTargetHealth();
		specEnergy = client.getVarpValue(VarPlayerID.SA_ENERGY) / 10;
		updatePrayers();
		updateRun(me.getWorldLocation());
	}

	private void updateRun(WorldPoint tile)
	{
		runOn = client.getVarpValue(VarPlayerID.OPTION_RUN) == 1;
		// Two tiles in a tick is running. The last step of a run can be a single tile. Longer jumps are teleports.
		int moved = lastTile == null || tile == null ? 0 : lastTile.distanceTo(tile);
		boolean ran = moved == 2 || moved == 1 && runOn;
		ticksSinceRun = ran ? 0 : Math.min(ticksSinceRun + 1, RUNNING_LINGER + 1);
		lastTile = tile;
		int drain = RunEnergy.drain(client.getWeight(), client.getBoostedSkillLevel(Skill.AGILITY),
			client.getVarbitValue(STAMINA_POTION_VARBIT) > 0);
		runSeconds = RunEnergy.secondsLeft(client.getEnergy(), drain);
	}

	/**
	 * There is no "player attacked" event. While the weapon is ready and we target an NPC, a newly started animation
	 * is taken as the attack. Animations during the cooldown, such as blocks, are ignored.
	 */
	private boolean isAttacking(Player me)
	{
		int animation = me.getAnimation();
		boolean started = animationChanged || me.getAnimationFrame() < lastFrame;
		return started && animation != -1 && !NOT_ATTACKS.contains(animation) && isAttackable(me.getInteracting());
	}

	private int attackSpeed(ItemEquipmentStats weapon, int animation)
	{
		if (SPELL_CASTS.contains(animation))
		{
			return SPELL_SPEED;
		}
		if (weapon == null || weapon.getAspeed() <= 0)
		{
			return UNARMED_SPEED;
		}
		int speed = weapon.getAspeed();
		boolean ranged = weapon.getArange() > 0 && weapon.getArange() > weapon.getAmagic()
			&& weapon.getArange() > Math.max(weapon.getAstab(), Math.max(weapon.getAslash(), weapon.getAcrush()));
		boolean rapid = client.getVarpValue(VarPlayerID.COM_MODE) == RAPID_STYLE
			&& client.getVarbitValue(VarbitID.COMBAT_WEAPON_CATEGORY) != SALAMANDER_CATEGORY;
		return ranged && rapid ? speed - 1 : speed;
	}

	/** Reads the worn weapon and updates the special attack cost. */
	private ItemEquipmentStats readWeapon()
	{
		specCost = 0;
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		Item item = worn == null ? null : worn.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());
		if (item == null || item.getId() < 0)
		{
			return null;
		}
		specCost = SpecCosts.forWeapon(item.getId(), itemManager.getItemComposition(item.getId()).getName());
		return equipment(item);
	}

	private ItemEquipmentStats equipment(Item item)
	{
		ItemStats stats = itemManager.getItemStats(item.getId());
		return stats == null ? null : stats.getEquipment();
	}

	private void updatePrayers()
	{
		int drain = 0;
		praying = false;
		for (Prayer p : Prayer.values())
		{
			if (client.getVarbitValue(p.getVarbit()) == 1)
			{
				praying = true;
				drain += PrayerDrain.effect(p);
			}
		}

		visiblePrayers.clear();
		for (HudPrayer p : HudPrayer.values())
		{
			if (client.getVarbitValue(p.prayer.getVarbit()) == 1 && isSelected(p))
			{
				visiblePrayers.add(p);
			}
		}

		prayerSeconds = PrayerDrain.secondsLeft(
			client.getBoostedSkillLevel(Skill.PRAYER), prayerBonus(), drain);
	}

	private boolean isSelected(HudPrayer p)
	{
		switch (config.shownPrayers())
		{
			case PROTECT_ONLY:
				return p.isProtect();
			case SELECTED:
				return config.selectedPrayers().contains(p);
			default:
				return true;
		}
	}

	private int prayerBonus()
	{
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		int bonus = 0;
		if (worn != null)
		{
			for (Item item : worn.getItems())
			{
				ItemEquipmentStats stats = item.getId() < 0 ? null : equipment(item);
				bonus += stats == null ? 0 : stats.getPrayer();
			}
		}
		return bonus;
	}

	private void setTarget(NPC npc)
	{
		if (npc == target)
		{
			return;
		}
		target = npc;
		targetFraction = 1;
		Integer max = npc == null ? null : npcManager.getHealth(npc.getId());
		targetMaxHp = max == null ? 0 : max;
		targetHp = targetMaxHp;
	}

	private void updateTargetHealth()
	{
		if (target == null)
		{
			return;
		}
		int ratio = target.getHealthRatio();
		int scale = target.getHealthScale();
		// -1 while the game's own HP bar is hidden: keep the last known value
		if (ratio < 0 || scale <= 0)
		{
			return;
		}
		if (targetMaxHp > 0)
		{
			targetHp = Health.estimate(ratio, scale, targetMaxHp);
			targetFraction = (double) targetHp / targetMaxHp;
		}
		else
		{
			targetFraction = (double) ratio / scale;
		}
	}

	private static boolean isAttackable(Actor actor)
	{
		if (!(actor instanceof NPC) || actor.isDead())
		{
			return false;
		}
		NPCComposition composition = ((NPC) actor).getTransformedComposition();
		if (composition == null || composition.getActions() == null)
		{
			return false;
		}
		for (String action : composition.getActions())
		{
			if ("Attack".equals(action))
			{
				return true;
			}
		}
		return false;
	}

	private boolean findTrueTileMovement()
	{
		for (Plugin p : pluginManager.getPlugins())
		{
			if (p.getName() != null && p.getName().startsWith(MOVEMENT_NAME) && pluginManager.isPluginEnabled(p))
			{
				return true;
			}
		}
		return false;
	}

	private boolean isPvp()
	{
		return client.getVarbitValue(IN_WILDERNESS_VARBIT) == 1 || client.getVarbitValue(IN_PVP_AREA_VARBIT) == 1;
	}

	private void markCombat()
	{
		lastCombat = System.nanoTime();
		everInCombat = true;
	}

	boolean isInCombat()
	{
		return everInCombat && System.nanoTime() - lastCombat <= config.hideDelay() * 1_000_000_000L + BETWEEN_HITS_NS;
	}

	/** 0..1 within the current game tick. */
	double getTickProgress()
	{
		return Math.min(1, (System.nanoTime() - tickStart) / 1e6 / TICK_MS);
	}

	/** Where True Tile Movement draws the character, or null when it does not. */
	LocalPoint getMovementModel()
	{
		return movementModel != null && System.nanoTime() - movementTime <= MOVEMENT_MAX_AGE_NS ? movementModel : null;
	}

	boolean isTrueTileMovementOn()
	{
		return trueTileMovementOn;
	}

	LocalPoint getSmoothTrueTile()
	{
		return glide.at(getTickProgress());
	}

	/** A size from the settings, reduced by as much as Stretched Mode is going to enlarge it. */
	int scaled(int size)
	{
		if (!config.counterStretched() || !client.isStretchedEnabled())
		{
			return size;
		}
		Dimension real = client.getRealDimensions();
		Dimension stretched = client.getStretchedDimensions();
		if (real == null || stretched == null || stretched.width <= real.width)
		{
			return size;
		}
		return (int) Math.round((double) size * real.width / stretched.width);
	}

	/** Area covered by the player's bars and icons, or null when nothing is drawn. */
	Rectangle getPlayerBounds()
	{
		return playerBounds;
	}

	void setPlayerBounds(Rectangle bounds)
	{
		playerBounds = bounds;
	}

	AttackClock getClock()
	{
		return clock;
	}

	List<HudPrayer> getVisiblePrayers()
	{
		return visiblePrayers;
	}

	boolean isStaminaVisible()
	{
		switch (isInCombat() ? config.staminaCombat() : config.staminaIdle())
		{
			case ALWAYS:
				return true;
			case RUN_ON:
				return runOn;
			case RUNNING:
				return ticksSinceRun <= RUNNING_LINGER;
			default:
				return false;
		}
	}

	/** Whether the run button is on. */
	boolean isRunOn()
	{
		return runOn;
	}

	/** How long the energy lasts when running all the time. */
	int getRunSeconds()
	{
		return runSeconds;
	}

	boolean isPraying()
	{
		return praying;
	}

	int getPrayerSeconds()
	{
		return prayerSeconds;
	}

	/** Null when it is not known or the selected option does not attack. */
	AttackType getAttackType()
	{
		return attackType;
	}

	int getSpecEnergy()
	{
		return specEnergy;
	}

	int getSpecCost()
	{
		return specCost;
	}

	NPC getTarget()
	{
		return target;
	}

	int getTargetHp()
	{
		return targetHp;
	}

	int getTargetMaxHp()
	{
		return targetMaxHp;
	}

	double getTargetFraction()
	{
		return targetFraction;
	}
}
