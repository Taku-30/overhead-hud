package com.overheadhud;

import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.MenuEntry;
import net.runelite.api.widgets.Widget;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.itemstats.Effect;
import net.runelite.client.plugins.itemstats.ItemStatChangesService;
import net.runelite.client.plugins.itemstats.StatChange;
import net.runelite.client.plugins.itemstats.stats.Stat;
import net.runelite.client.plugins.itemstats.stats.Stats;

/**
 * What the inventory item under the mouse would restore. Amounts are the full ones, also when part would be wasted,
 * and 0 when the mouse is on something else.
 */
class HoveredItem
{
	private static final int INVENTORY_INTERFACE = 149;
	/** Item Stats does not know special attack energy, so the only potion for it is handled here. */
	private static final String SURGE_POTION = "Surge potion";
	private static final int SURGE_ENERGY = 25;

	private final Client client;
	private final ItemManager itemManager;
	private final ItemStatChangesService itemStats;

	@Inject
	HoveredItem(Client client, ItemManager itemManager, ItemStatChangesService itemStats)
	{
		this.client = client;
		this.itemManager = itemManager;
		this.itemStats = itemStats;
	}

	int hitpoints()
	{
		return restores(Stats.HITPOINTS);
	}

	int prayer()
	{
		return restores(Stats.PRAYER);
	}

	/** In percent. */
	int runEnergy()
	{
		return restores(Stats.RUN_ENERGY);
	}

	int specialAttack()
	{
		int id = itemId();
		return id >= 0 && itemManager.getItemComposition(id).getName().startsWith(SURGE_POTION) ? SURGE_ENERGY : 0;
	}

	private int restores(Stat stat)
	{
		int id = itemId();
		Effect effect = id < 0 ? null : itemStats.getItemStatChanges(id);
		if (effect == null)
		{
			return 0;
		}
		for (StatChange change : effect.calculate(client).getStatChanges())
		{
			if (change.getStat() == stat)
			{
				return Math.max(0, change.getTheoretical());
			}
		}
		return 0;
	}

	/** Item id, or -1. */
	private int itemId()
	{
		MenuEntry[] menu = client.getMenu().getMenuEntries();
		// The last entry is the one a left click would use.
		Widget widget = menu.length == 0 ? null : menu[menu.length - 1].getWidget();
		return widget == null || widget.getId() >>> 16 != INVENTORY_INTERFACE ? -1 : widget.getItemId();
	}
}
