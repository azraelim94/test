package org.lightning.digital.game.engines.achievements.models;

import javax.xml.bind.annotation.XmlEnum;

/**
 *
 * @author Source
 */
@XmlEnum
public enum AchievementConditionOperation {

	EQUAL,
	GREATER,
	GREATER_EQUAL,
	LESSER,
	LESSER_EQUAL,
	NOT_EQUAL,
	IN,
	NOT_IN;

	public String value() {
		return name();
	}

	public static AchievementConditionOperation fromValue(String v) {
		return valueOf(v);
	}

}
