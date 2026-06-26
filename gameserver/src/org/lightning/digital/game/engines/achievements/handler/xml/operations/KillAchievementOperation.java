package org.lightning.digital.game.engines.achievements.handler.xml.operations;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.model.gameobjects.Npc;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "KillAchievementOperation")
public class KillAchievementOperation extends AchievementOperation {

	@Override
	public void doOperate(AchievementEnv env) {
		if (env.getVisibleObject() instanceof Npc)
			((Npc) env.getVisibleObject()).getController().onDie(env.getPlayer());

	}

}
