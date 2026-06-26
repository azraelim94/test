package org.lightning.digital.game.engines.achievements.handler.xml.conditions;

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
@XmlType(name = "VarAchievementCondition")
public class VarAchievementCondition extends AchievementCondition {

	@XmlAttribute(required = true)
	protected int value;
	@XmlAttribute(name = "var_id", required = true)
	protected int varId;

	@Override
	public boolean doCheck(AchievementEnv env) {
		AchievementState as = env.getPlayer().getAchievementsStateList().getAchievementState(env.getAchievementId());
		if (as == null) {
			return false;
		}
		int var = as.getAchievementVars().getVarById(varId);
		switch (getOp()) {
			case EQUAL:
				return var == value;
			case GREATER:
				return var > value;
			case GREATER_EQUAL:
				return var >= value;
			case LESSER:
				return var < value;
			case LESSER_EQUAL:
				return var <= value;
			case NOT_EQUAL:
				return var != value;
			default:
				return false;
		}
	}

}
