package org.lightning.digital.game.engines.achievements.handler.xml.operations;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.services.AchievementService;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CollectItemAchievementOperation", propOrder = {"_true", "_false"})
public class CollectItemAchievementOperation extends AchievementOperation {

	@XmlElement(name = "true", required = true)
	protected AchievementOperations _true;
	@XmlElement(name = "false", required = true)
	protected AchievementOperations _false;
	@XmlAttribute
	protected Boolean removeItems;

	@Override
	public void doOperate(AchievementEnv env) {
		if (AchievementService.getInstance().collectItemCheck(env, removeItems == null))
			_true.operate(env);
		else
			_false.operate(env);
	}

}
