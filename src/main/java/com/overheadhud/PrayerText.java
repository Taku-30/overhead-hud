package com.overheadhud;

public enum PrayerText
{
	POINTS("Points"),
	TIME("Time left"),
	BOTH("Both"),
	NONE("None");

	private final String label;

	PrayerText(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
