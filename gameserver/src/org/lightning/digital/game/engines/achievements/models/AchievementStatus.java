package org.lightning.digital.game.engines.achievements.models;

import javax.xml.bind.annotation.XmlEnum;

/**
 *
 * @author Source
 */
@XmlEnum
public enum AchievementStatus {

	NONE(0), // Default status. Aborted achievements and the achievements, where the achievement timer ended. Used for beginning a new
	// achievement. Stored together with other achievements in the player's achievement list, so don't count them! Invisible
	// in the player's achievement list
	START(3), // Accepted achievements
	REWARD(4), // The achievements, that are finished. "Go and get your reward"
	COMPLETE(5), // Completed achievements
	LOCKED(6); // Not (yet) available achievements

	private final int id;

	private AchievementStatus(int id) {
		this.id = id;
	}

	public int value() {
		return id;
	}

}
