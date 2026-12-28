package com.overheadhud;

public enum HpText
{
	VALUE("HP / max"),
	PERCENT("Percent"),
	BOTH("Both"),
	NONE("None");

	private final String label;

	HpText(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
