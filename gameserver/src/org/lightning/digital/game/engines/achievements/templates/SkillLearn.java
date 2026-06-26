package org.lightning.digital.game.engines.achievements.templates;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementSkill;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.skill.PlayerSkillList;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
public class SkillLearn extends GeneralAchievementHandler {

	private final FastMap<Integer, AchievementSkill> skills;
	private final boolean isAll;

	public SkillLearn(int achievementId, FastMap<Integer, AchievementSkill> skills, boolean isAll) {
		super(achievementId);
		this.skills = skills;
		this.isAll = isAll;
	}

	@Override
	public void register() {
		for (AchievementSkill skill : skills.values()) {
			ae.registerSkillLearn(skill.getId(), achievementId);
		}
	}

	@Override
	public boolean onSkillLearnEvent(AchievementEnv env, int skillId) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as != null && as.getStatus() == AchievementStatus.START) {
			if (skills.containsKey(skillId)) {
				PlayerSkillList skillList = player.getSkillList();
				if (isAll) {
					for (AchievementSkill skill : skills.values()) {
						if (!skillList.isSkillPresent(skill.getId())) {
							return false;
						}
						int level = skillList.getSkillLevel(skill.getId());
						if (level < skill.getLevel()) {
							return false;
						}
					}
				}
				else {
					if (!skillList.isSkillPresent(skillId)) {
						return false;
					}
					int level = skillList.getSkillLevel(skillId);
					if (level < skills.get(skillId).getLevel()) {
						return false;
					}
				}

				as.setStatus(AchievementStatus.REWARD);
				updateAchievementStatus(env);
				return true;
			}
		}
		return false;
	}

}
