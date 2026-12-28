package com.overheadhud;

/** Which of your bars the enemy bar copies. */
public enum EnemyLook
{
	OWN("Own settings"),
	HP("HP"),
	PRAYER("Prayer"),
	SPEC("Special attack"),
	STAMINA("Stamina");

	private final String label;

	EnemyLook(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
