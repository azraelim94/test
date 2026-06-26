package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.LegionMemberAddHandler;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "LegionMemberAddData")
public class LegionMemberAddData extends XMLAchievement {

	@XmlAttribute(name = "members_count")
	protected int membersCount;

	@Override
	public void register(AchievementEngine achievementEngine) {
		LegionMemberAddHandler template = new LegionMemberAddHandler(id, membersCount);
		achievementEngine.addAchievementHandler(template);
	}

}
