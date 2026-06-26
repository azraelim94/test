package org.lightning.digital.game.engines.achievements.handler.xml.conditions;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementConditionOperation;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementCondition")
@XmlSeeAlso({NpcIdAchievementCondition.class, PcInventoryAchievementCondition.class, VarAchievementCondition.class, StatusAchievementCondition.class})
public abstract class AchievementCondition {

	@XmlAttribute(required = true)
	protected AchievementConditionOperation op;

	public AchievementConditionOperation getOp() {
		return op;
	}

	public abstract boolean doCheck(AchievementEnv env);

}
