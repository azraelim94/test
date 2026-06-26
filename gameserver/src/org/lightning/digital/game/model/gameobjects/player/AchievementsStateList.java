package org.lightning.digital.game.model.gameobjects.player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.SortedMap;
import java.util.TreeMap;

import org.lightning.digital.game.dataholders.AchievementsData;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.templates.achievement.AchievementTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 * @author Source
 */
public class AchievementsStateList {

	private static final Logger log = LoggerFactory.getLogger(AchievementsStateList.class);

	private final SortedMap<Integer, AchievementState> _achievements;
	private final AchievementsData _achievementData = DataManager.ACHIEVEMENT_DATA;

	/**
	 * Creates an empty achievements list
	 */
	public AchievementsStateList() {
		_achievements = new TreeMap<Integer, AchievementState>();
	}

	public synchronized boolean addAchievement(int achievementId, AchievementState achievementState) {
		if (_achievements.containsKey(achievementId) && !_achievements.get(achievementId).getStatus().equals(AchievementStatus.NONE)) {
			log.warn("Duplicate achievement.");
			return false;
		}
		_achievements.put(achievementId, achievementState);
		return true;
	}

	public synchronized boolean removeAchievement(int achievementId) {
		if (_achievements.containsKey(achievementId)) {
			_achievements.remove(achievementId);
			return true;
		}
		return false;
	}

	public AchievementState getAchievementState(int achievementId) {
		return _achievements.get(achievementId);
	}

	public Collection<AchievementState> getAllAchievementState() {
		return _achievements.values();
	}

	public int getActiveAchievementListSize() {
		return this.getActiveAchievements().size();
	}

	public Collection<AchievementState> getActiveAchievements() {
		Collection<AchievementState> list = new ArrayList<AchievementState>();
		for (AchievementState as : this.getAllAchievementState()) {
			AchievementStatus status = as.getStatus();
			if (status != AchievementStatus.COMPLETE && status != AchievementStatus.LOCKED && status != AchievementStatus.NONE) {
				list.add(as);
			}
		}
		return list;
	}

	public Collection<AchievementTemplate> getUnstarted() {
		Collection<AchievementTemplate> list = new ArrayList<AchievementTemplate>();
		for (AchievementTemplate template : _achievementData.getAchievementsData()) {
			if (hasAchievement(template.getId())) {
				continue;
			}
			list.add(template);
		}
		return list;
	}

	public boolean hasAchievement(int achievementId) {
		return _achievements.containsKey(achievementId);
	}

	public void changeAchievementStatus(Integer key, AchievementStatus newStatus) {
		_achievements.get(key).setStatus(newStatus);
	}

	public int size() {
		return this._achievements.size();
	}

	public SortedMap<Integer, AchievementState> getAchievements() {
		return this._achievements;
	}

}
