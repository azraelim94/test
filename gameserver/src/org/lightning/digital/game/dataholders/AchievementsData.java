package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.services.AchievementService;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.achievement.AchievementTemplate;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "achievements")
public class AchievementsData {

	@XmlElement(name = "achievement", required = true)
	protected List<AchievementTemplate> achievementsData;
	@XmlTransient
	private Map<Integer, AchievementTemplate> achievementData = new HashMap<>();
	@XmlTransient
	private Map<Integer, List<AchievementTemplate>> sortedByFactionId = new HashMap<>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		achievementData.clear();
		sortedByFactionId.clear();
		if(achievementsData == null)
			return;
		for (AchievementTemplate achievement : achievementsData) {
			achievementData.put(achievement.getId(), achievement);
		}
	}

	public AchievementTemplate getAchievementById(int id) {
		return achievementData.get(id);
	}

	public List<AchievementTemplate> getAchievementsByNpcFaction(int npcFactionId, Player player) {
		List<AchievementTemplate> factionAchievements = sortedByFactionId.get(npcFactionId);
		List<AchievementTemplate> achievements = new ArrayList<AchievementTemplate>();
		AchievementEnv achievementEnv = new AchievementEnv(null, player, 0);
		for (AchievementTemplate achievementTemplate : factionAchievements) {
			if (!AchievementEngine.getInstance().isHaveHandler(achievementTemplate.getId()))
				continue;
			if (achievementTemplate.getMinlevelPermitted() != 0 && player.getLevel() < achievementTemplate.getMinlevelPermitted())
				continue;
			achievementEnv.setAchievementId(achievementTemplate.getId());
			if (AchievementService.getInstance().checkStartConditions(achievementEnv))
				achievements.add(achievementTemplate);
		}
		return achievements;
	}

	public int size() {
		return achievementData.size();
	}

	/**
	 * @return the achievementsData
	 */
	public List<AchievementTemplate> getAchievementsData() {
		if(achievementsData == null)
			return new ArrayList<AchievementTemplate>();
		return achievementsData;
	}

	/**
	 * @param achievementsData the achievementsData to set
	 */
	public void setAchievementsData(List<AchievementTemplate> achievementsData) {
		this.achievementsData = achievementsData;
		afterUnmarshal(null, null);
	}

}
