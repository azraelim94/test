package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.Quest;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "QuestData")
public class QuestData extends XMLAchievement {

	@XmlAttribute(name = "quest", required = true)
	protected List<Integer> quests;

	@Override
	public void register(AchievementEngine achievementEngine) {
		Quest template = new Quest(id, quests);
		achievementEngine.addAchievementHandler(template);
	}

}
