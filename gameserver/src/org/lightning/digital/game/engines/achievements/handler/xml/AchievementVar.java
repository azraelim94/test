package org.lightning.digital.game.engines.achievements.handler.xml;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementVar", propOrder = {"npc"})
public class AchievementVar {

	protected List<AchievementNpc> npc;
	@XmlAttribute(required = true)
	protected int value;

	public boolean operate(AchievementEnv env, AchievementState qs) {
		int var = -1;
		if (qs != null)
			var = qs.getAchievementVars().getAchievementVars();
		if (var != value)
			return false;
		for (AchievementNpc achievementNpc : npc) {
			if (achievementNpc.operate(env, qs))
				return true;
		}
		return false;
	}

}
