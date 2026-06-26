package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.EnterZone;
import org.lightning.digital.game.engines.zone.models.ZoneName;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "EnterZoneData")
public class EnterZoneData extends XMLAchievement {

	@XmlAttribute(name = "amount", required = true)
	protected int amount;
	@XmlAttribute(name = "zoneName")
	protected String zoneName;

	@Override
	public void register(AchievementEngine achievementEngine) {
		EnterZone template = new EnterZone(id, amount, ZoneName.get(zoneName));
		achievementEngine.addAchievementHandler(template);
	}

}
