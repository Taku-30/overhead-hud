package com.overheadhud;

/** What a place in the stack of bars holds. */
public enum Bar
{
	HP("HP"),
	PRAYER("Prayer"),
	SPEC("Special attack"),
	STAMINA("Stamina"),
	NONE("None");

	private final String label;

	Bar(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
