package com.overheadhud;

/** When the prayer bar is visible. */
public enum PrayerShow
{
	IN_COMBAT("In combat"),
	PRAYING("Combat or praying"),
	ALWAYS("Always");

	private final String label;

	PrayerShow(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
