package com.overheadhud;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Not a unit test: starts a development client with the plugin loaded. Used by the Gradle task "run". */
public class OverheadHudPluginTest
{
	@SuppressWarnings("unchecked")
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(OverheadHudPlugin.class);
		RuneLite.main(args);
	}
}
