package org.lightning.digital.game.engines.achievements.models;

import javax.xml.bind.annotation.XmlEnum;

/**
 *
 * @author Source
 */
@XmlEnum
public enum AchievementConditionUnionType {

	AND,
	OR;

	public String value() {
		return name();
	}

	public static AchievementConditionUnionType fromValue(String v) {
		return valueOf(v);
	}

}
