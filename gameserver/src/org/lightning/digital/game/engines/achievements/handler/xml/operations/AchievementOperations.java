package org.lightning.digital.game.engines.achievements.handler.xml.operations;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElements;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementEnv;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementOperations", propOrder = {"operations"})
public class AchievementOperations {

	@XmlElements({
		@XmlElement(name = "take_item", type = TakeItemAchievementOperation.class),
		@XmlElement(name = "npc_dialog", type = NpcDialogAchievementOperation.class),
		@XmlElement(name = "set_achievement_status", type = SetStatusAchievementOperation.class),
		@XmlElement(name = "give_item", type = GiveItemAchievementOperation.class),
		@XmlElement(name = "start_achievement", type = StartAchievementOperation.class),
		@XmlElement(name = "npc_use", type = ActionItemUseAchievementOperation.class),
		@XmlElement(name = "set_achievement_var", type = SetVarAchievementOperation.class),
		@XmlElement(name = "collect_items", type = CollectItemAchievementOperation.class)})
	protected List<AchievementOperation> operations;
	@XmlAttribute
	protected Boolean override;

	/**
	 * Gets the value of the override property.
	 *
	 * @return possible object is {@link Boolean }
	 */
	public boolean isOverride() {
		if (override == null) {
			return true;
		}
		else {
			return override;
		}
	}

	public boolean operate(AchievementEnv env) {
		if (operations != null) {
			for (AchievementOperation oper : operations) {
				oper.doOperate(env);
			}
		}
		return isOverride();
	}

}
