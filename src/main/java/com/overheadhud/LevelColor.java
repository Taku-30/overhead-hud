package com.overheadhud;

public enum LevelColor
{
	DYNAMIC("Dynamic"),
	FIXED("Fixed");

	private final String label;

	LevelColor(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
