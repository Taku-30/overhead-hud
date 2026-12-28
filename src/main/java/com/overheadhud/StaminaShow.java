package com.overheadhud;

/** When the stamina bar is visible. */
public enum StaminaShow
{
	NEVER("Never"),
	RUNNING("While running"),
	RUN_ON("When run is on"),
	ALWAYS("Always");

	private final String label;

	StaminaShow(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
