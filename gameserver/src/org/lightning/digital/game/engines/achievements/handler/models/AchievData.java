package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.Achiev;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievData")
public class AchievData extends XMLAchievement {

	@XmlAttribute(name = "achiev", required = true)
	protected List<Integer> achiev;

	@Override
	public void register(AchievementEngine achievementEngine) {
		Achiev template = new Achiev(id, achiev);
		achievementEngine.addAchievementHandler(template);
	}

}
