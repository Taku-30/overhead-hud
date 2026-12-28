package com.overheadhud;

/** What happens when the enemy bar and your bars would cover each other. */
public enum Overlap
{
	ON_TOP("Enemy on top"),
	BEHIND("Enemy behind"),
	AVOID("Avoid");

	private final String label;

	Overlap(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
