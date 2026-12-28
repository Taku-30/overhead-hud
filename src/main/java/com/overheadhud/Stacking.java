package com.overheadhud;

public enum Stacking
{
	ROW("Row"),
	COLUMN("Column"),
	OVERLAP("Overlapping");

	private final String label;

	Stacking(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
