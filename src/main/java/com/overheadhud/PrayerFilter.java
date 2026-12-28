package com.overheadhud;

public enum PrayerFilter
{
	PROTECT_ONLY("Protect only"),
	ALL("All"),
	SELECTED("Selected");

	private final String label;

	PrayerFilter(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
