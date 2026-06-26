package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.PvpZoneKill;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PvpZoneKillData")
public class PvpZoneKillData extends XMLAchievement {

	@XmlAttribute(name = "zone")
	protected String zone;
	@XmlAttribute(name = "amount")
	protected int amount;

	@Override
	public void register(AchievementEngine achievementEngine) {
		PvpZoneKill template = new PvpZoneKill(id, zone, amount);
		achievementEngine.addAchievementHandler(template);
	}

}
