package org.lightning.digital.game.engines.achievements.handler.xml.operations;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementEnv;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementOperation")
@XmlSeeAlso({TakeItemAchievementOperation.class, StartAchievementOperation.class, SetVarAchievementOperation.class,
			 NpcDialogAchievementOperation.class, GiveItemAchievementOperation.class, SetStatusAchievementOperation.class})
public abstract class AchievementOperation {

	public abstract void doOperate(AchievementEnv env);

}
