package org.lightning.digital.game.engines.achievements.handler.xml.operations;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SetVarAchievementOperation")
public class SetVarAchievementOperation extends AchievementOperation {

	@XmlAttribute(name = "var_id", required = true)
	protected int varId;
	@XmlAttribute(required = true)
	protected int value;

	@Override
	public void doOperate(AchievementEnv env) {
		Player player = env.getPlayer();
		int achievementId = env.getAchievementId();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as != null) {
			as.getAchievementVars().setVarById(varId, value);
//			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(achievementId, as.getStatus(), as.getAchievementVars()
//					.getAchievementVars(), as.getFlags()));
		}
	}

}
