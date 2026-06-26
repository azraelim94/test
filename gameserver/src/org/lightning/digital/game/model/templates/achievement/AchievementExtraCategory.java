package org.lightning.digital.game.model.templates.achievement;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;

/**
 *
 * @author Source
 */
@XmlType(name = "AchievementExtraCategory")
@XmlEnum
public enum AchievementExtraCategory {

	NONE,
	HUNT_DUNGEON;

}
