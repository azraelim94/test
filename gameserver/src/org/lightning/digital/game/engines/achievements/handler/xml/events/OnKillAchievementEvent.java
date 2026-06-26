package org.lightning.digital.game.engines.achievements.handler.xml.events;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.handler.models.AchievementMonster;
import org.lightning.digital.game.engines.achievements.handler.xml.operations.AchievementOperations;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.model.gameobjects.Npc;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "OnKillAchievementEvent", propOrder = {"monster", "complite"})
public class OnKillAchievementEvent extends AchievementEvent {

	@XmlElement(name = "monster")
	protected List<AchievementMonster> monster;
	protected AchievementOperations complite;

	public List<AchievementMonster> getMonsters() {
		if (monster == null) {
			monster = new ArrayList<AchievementMonster>();
		}
		return this.monster;
	}

	@Override
	public boolean operate(AchievementEnv env) {
		if (monster == null || !(env.getVisibleObject() instanceof Npc))
			return false;

		AchievementState as = env.getPlayer().getAchievementsStateList().getAchievementState(env.getAchievementId());
		if (as == null)
			return false;

		Npc npc = (Npc) env.getVisibleObject();
		for (AchievementMonster m : monster) {
			if (m.getNpcIds().contains(npc.getNpcId())) {
				int var = as.getAchievementVarById(m.getVar());
				if (var >= (m.getStartVar() == null ? 0 : m.getStartVar()) && var < m.getEndVar()) {
					as.setAchievementVarById(m.getVar(), var + 1);
//					PacketSendUtility.sendPacket(env.getPlayer(), new SM_QUEST_ACTION(env.getAchievementId(), as.getStatus(), as
//							.getAchievementVars().getAchievementVars(), as.getFlags()));
				}
			}
		}

		if (complite != null) {
			for (AchievementMonster m : monster) {
				if (as.getAchievementVarById(m.getVar()) != as.getAchievementVarById(m.getVar()))
					return false;
			}
			complite.operate(env);
		}
		return false;
	}

}
