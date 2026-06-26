package org.lightning.digital.game.engines.achievements.handler.models;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.templates.Use;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UseData")
public class UseData extends XMLAchievement {

	@XmlElement(name = "item", required = true)
	protected List<AchievementVarData> items = new ArrayList<AchievementVarData>();
	@XmlElement(name = "skill", required = true)
	protected List<AchievementVarData> skills = new ArrayList<AchievementVarData>();
	@XmlAttribute(name = "all")
	protected boolean isAll = true;

	@Override
	public void register(AchievementEngine achievementEngine) {
		FastMap<Integer, AchievementVarData> useItems = new FastMap<Integer, AchievementVarData>();
		for (AchievementVarData item : items) {
			useItems.put(item.getId(), item);
		}
		FastMap<Integer, AchievementVarData> useSkills = new FastMap<Integer, AchievementVarData>();
		for (AchievementVarData skill : skills) {
			useSkills.put(skill.getId(), skill);
		}
		Use template = new Use(id, useItems, useSkills, isAll);
		achievementEngine.addAchievementHandler(template);
	}

}
