package org.lightning.digital.game.engines.achievements.handler.xml.events;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.handler.xml.AchievementVar;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "OnTalkAchievementEvent", propOrder = {"var"})
public class OnTalkAchievementEvent extends AchievementEvent {

	protected List<AchievementVar> var;

	@Override
	public boolean operate(AchievementEnv env) {
		if (conditions == null || conditions.checkConditionOfSet(env)) {
			AchievementState as = env.getPlayer().getAchievementsStateList().getAchievementState(env.getAchievementId());
			for (AchievementVar achievementVar : var) {
				if (achievementVar.operate(env, as))
					return true;
			}
		}
		return false;
	}

}
