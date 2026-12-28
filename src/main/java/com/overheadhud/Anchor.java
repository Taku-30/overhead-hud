package com.overheadhud;

public enum Anchor
{
	AUTOMATIC("Automatic"),
	CHARACTER("Character"),
	TRUE_TILE("True tile"),
	TRUE_TILE_SMOOTH("True tile (smooth)");

	private final String label;

	Anchor(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
