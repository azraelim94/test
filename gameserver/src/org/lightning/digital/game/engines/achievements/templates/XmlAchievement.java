package org.lightning.digital.game.engines.achievements.templates;

import java.util.Iterator;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementMonster;
import org.lightning.digital.game.engines.achievements.handler.models.XmlAchievementData;
import org.lightning.digital.game.engines.achievements.handler.xml.events.OnKillAchievementEvent;
import org.lightning.digital.game.engines.achievements.handler.xml.events.OnTalkAchievementEvent;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 *
 * @author Source
 */
public class XmlAchievement extends GeneralAchievementHandler {

	private final XmlAchievementData xmlAchievementData;

	public XmlAchievement(XmlAchievementData xmlAchievementData) {
		super(xmlAchievementData.getId());
		this.xmlAchievementData = xmlAchievementData;
	}

	@Override
	public void register() {
		if (xmlAchievementData.getStartNpcId() != null) {
			ae.registerAchievementNpc(xmlAchievementData.getStartNpcId()).addOnAchievementStart(getAchievementId());
			ae.registerAchievementNpc(xmlAchievementData.getStartNpcId()).addOnTalkEvent(getAchievementId());
		}
		if (xmlAchievementData.getEndNpcId() != null)
			ae.registerAchievementNpc(xmlAchievementData.getEndNpcId()).addOnTalkEvent(getAchievementId());

		for (OnTalkAchievementEvent talkEvent : xmlAchievementData.getOnTalkEvent())
			for (int npcId : talkEvent.getIds())
				ae.registerAchievementNpc(npcId).addOnTalkEvent(getAchievementId());

		for (OnKillAchievementEvent killEvent : xmlAchievementData.getOnKillEvent()) {
			for (AchievementMonster monster : killEvent.getMonsters()) {
				Iterator<Integer> iterator = monster.getNpcIds().iterator();
				while (iterator.hasNext()) {
					int monsterId = iterator.next();
					ae.registerAchievementNpc(monsterId).addOnKillEvent(getAchievementId());
				}
			}
		}
	}

	@Override
	public boolean onKillEvent(AchievementEnv env) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		env.setAchievementId(getAchievementId());
		for (OnKillAchievementEvent killEvent : xmlAchievementData.getOnKillEvent()) {
			if (killEvent.operate(env))
				return true;
		}
		return false;
	}

}
