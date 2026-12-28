package com.overheadhud;

/** When the attack timer, the attack style or the prayer icons are visible. */
public enum PartShow
{
	NEVER("Never"),
	IN_COMBAT("In combat"),
	ALWAYS("Always");

	private final String label;

	PartShow(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
