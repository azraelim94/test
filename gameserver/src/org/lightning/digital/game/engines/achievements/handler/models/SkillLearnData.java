package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.SkillLearn;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SkillLearnData")
public class SkillLearnData extends XMLAchievement {

	@XmlElement(name = "skill", required = true)
	protected List<AchievementSkill> skills;
	@XmlAttribute(name = "all")
	protected boolean isAll = true;

	@Override
	public void register(AchievementEngine achievementEngine) {
		FastMap<Integer, AchievementSkill> list = new FastMap<Integer, AchievementSkill>();
		for (AchievementSkill skill : skills) {
			list.put(skill.getId(), skill);
		}
		SkillLearn template = new SkillLearn(id, list, isAll);
		achievementEngine.addAchievementHandler(template);
	}

}
