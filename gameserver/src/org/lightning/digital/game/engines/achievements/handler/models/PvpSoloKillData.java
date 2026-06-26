package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.PvpSoloKill;
import org.lightning.digital.game.model.PlayerClass;

/**
 *
 * @author ViAl
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PvpSoloKillData")
public class PvpSoloKillData extends XMLAchievement {

	@XmlAttribute(name = "rank")
	protected int rank;
	@XmlAttribute(name = "class")
	protected PlayerClass targetClass;
	@XmlAttribute(name = "amount")
	protected int amount;

	@Override
	public void register(AchievementEngine achievementEngine) {
		PvpSoloKill template = new PvpSoloKill(id, rank, targetClass, amount);
		achievementEngine.addAchievementHandler(template);
	}

}
