package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.CustomAchievementHandler;

/**
 *
 * @author ViAl
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "OnCustomAchievEventData")
public class OnCustomAchievEventData extends XMLAchievement {

	@XmlAttribute(name = "trigger_count")
	protected int triggerCount;

	@Override
	public void register(AchievementEngine achievementEngine) {
		CustomAchievementHandler template = new CustomAchievementHandler(id, triggerCount);
		achievementEngine.addAchievementHandler(template);
	}

}
