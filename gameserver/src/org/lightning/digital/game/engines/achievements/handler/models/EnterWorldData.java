package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.EnterWorld;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "EnterWorldData")
public class EnterWorldData extends XMLAchievement {

	@XmlAttribute(name = "worldId", required = true)
	protected int worldId;
	@XmlAttribute(name = "amount", required = true)
	protected int amount;

	@Override
	public void register(AchievementEngine achievementEngine) {
		EnterWorld template = new EnterWorld(id, amount, worldId);
		achievementEngine.addAchievementHandler(template);
	}

}
