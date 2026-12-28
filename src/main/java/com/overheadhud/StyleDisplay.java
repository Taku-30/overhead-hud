package com.overheadhud;

public enum StyleDisplay
{
	TEXT("Text"),
	ICON("Icon");

	private final String label;

	StyleDisplay(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
