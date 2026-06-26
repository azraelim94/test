package org.lightning.digital.game.engines.achievements.handler.xml.operations;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SetStatusAchievementOperation")
public class SetStatusAchievementOperation extends AchievementOperation {

	@XmlAttribute(required = true)
	protected AchievementStatus status;

	@Override
	public void doOperate(AchievementEnv env) {
		Player player = env.getPlayer();
		int achievementId = env.getAchievementId();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as != null) {
			as.setStatus(status);
//			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(achievementId, as.getStatus(), as.getAchievementVars()
//					.getAchievementVars(), as.getFlags()));
			if (as.getStatus() == AchievementStatus.COMPLETE)
				player.getController().updateNearbyQuests();
		}
	}

}
