package org.lightning.digital.game.model.templates.achievement;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "FinishedAchievement")
public class FinishedAchievementCond {

	@XmlAttribute(name = "achievement_ids")
	protected List<Integer> achievementIds = new ArrayList<Integer>();
	@XmlAttribute(name = "quest_ids")
	protected List<Integer> questIds = new ArrayList<Integer>();
	@XmlAttribute(name = "reward")
	protected int reward;

	public List<Integer> getAchievementIds() {
		return achievementIds;
	}

	public List<Integer> getQuestIds() {
		return questIds;
	}

	public Integer getReward() {
		return reward;
	}

}
