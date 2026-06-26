package org.lightning.digital.game.engines.achievements.handler.xml.conditions;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElements;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementConditionUnionType;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementConditions", propOrder = {"conditions"})
public class AchievementConditions {

	@XmlElements({
		@XmlElement(name = "achievement_status", type = StatusAchievementCondition.class),
		@XmlElement(name = "npc_id", type = NpcIdAchievementCondition.class),
		@XmlElement(name = "pc_inventory", type = PcInventoryAchievementCondition.class),
		@XmlElement(name = "achievement_var", type = VarAchievementCondition.class)})
	protected List<AchievementCondition> conditions;
	@XmlAttribute(required = true)
	protected AchievementConditionUnionType operate;

	public boolean checkConditionOfSet(AchievementEnv env) {
		boolean inCondition = (operate == AchievementConditionUnionType.AND);
		for (AchievementCondition cond : conditions) {
			boolean bCond = cond.doCheck(env);
			switch (operate) {
				case AND:
					if (!bCond)
						return false;
					inCondition = inCondition && bCond;
					break;
				case OR:
					if (bCond)
						return true;
					inCondition = inCondition || bCond;
					break;
			}
		}
		return inCondition;
	}

}
