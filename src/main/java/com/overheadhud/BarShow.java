package com.overheadhud;

/** When the HP or the special attack bar is visible. */
public enum BarShow
{
	IN_COMBAT("In combat"),
	NOT_FULL("Combat or not full"),
	ALWAYS("Always");

	private final String label;

	BarShow(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
