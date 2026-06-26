package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.LegionMemberEnterGameHandler;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "LegionMemberEnterGameData")
public class LegionMemberEnterGameData extends XMLAchievement {

	@XmlAttribute(name = "members_count")
	protected int membersCount;

	@Override
	public void register(AchievementEngine achievementEngine) {
		LegionMemberEnterGameHandler template = new LegionMemberEnterGameHandler(id, membersCount);
		achievementEngine.addAchievementHandler(template);
	}

}
