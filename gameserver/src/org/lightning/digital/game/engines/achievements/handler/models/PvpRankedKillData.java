package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.PvpRankedKill;
import org.lightning.digital.game.model.PlayerClass;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PvpRankedKillData")
public class PvpRankedKillData extends XMLAchievement {

	@XmlAttribute(name = "rank")
	protected int rank;
	@XmlAttribute(name = "class")
	protected PlayerClass targetClass;
	@XmlAttribute(name = "amount")
	protected int amount;

	@Override
	public void register(AchievementEngine achievementEngine) {
		PvpRankedKill template = new PvpRankedKill(id, rank, targetClass, amount);
		achievementEngine.addAchievementHandler(template);
	}

}
