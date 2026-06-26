package org.lightning.digital.game.engines.achievements.handler.xml.conditions;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "StatusAchievementCondition")
public class StatusAchievementCondition extends AchievementCondition {

	@XmlAttribute(required = true)
	protected AchievementStatus value;
	@XmlAttribute(name = "achievement_id")
	protected Integer achievementId;

	@Override
	public boolean doCheck(AchievementEnv env) {
		Player player = env.getPlayer();
		int qstatus = 0;
		int id = env.getAchievementId();
		if (achievementId != null)
			id = achievementId;
		AchievementState as = player.getAchievementsStateList().getAchievementState(id);
		if (as != null)
			qstatus = as.getStatus().value();

		switch (getOp()) {
			case EQUAL:
				return qstatus == value.value();
			case GREATER:
				return qstatus > value.value();
			case GREATER_EQUAL:
				return qstatus >= value.value();
			case LESSER:
				return qstatus < value.value();
			case LESSER_EQUAL:
				return qstatus <= value.value();
			case NOT_EQUAL:
				return qstatus != value.value();
			default:
				return false;
		}
	}

}
