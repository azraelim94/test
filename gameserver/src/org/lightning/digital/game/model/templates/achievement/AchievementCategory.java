package org.lightning.digital.game.model.templates.achievement;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;

/**
 *
 * @author Source
 */
@XmlType(name = "AchievementCategory")
@XmlEnum
public enum AchievementCategory {

	NONE(0),
	PVP(1),
	QUEST(2),
	CRAFT(3),
	HUNT(4),
	ZONE(5),
	ACHIEV(6),
	COLLECT(7),
	USE(8);

	private final int id;

	private AchievementCategory(int id) {
		this.id = id;
	}

	public int getId() {
		return id;
	}

}
