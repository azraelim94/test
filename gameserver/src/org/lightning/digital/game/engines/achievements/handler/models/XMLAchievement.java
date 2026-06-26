package org.lightning.digital.game.engines.achievements.handler.models;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlSeeAlso;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.achievements.AchievementEngine;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AchievementScriptData")
@XmlSeeAlso({AchievData.class, CollectData.class, AchievementItem.class, EnterWorldData.class, EnterZoneData.class,
			 HuntData.class, HuntSpawnedData.class, PvpRankedKillData.class, PvpWorldKillData.class, PvpEventKillData.class, PvpZoneKillData.class,
			 QuestData.class, XmlAchievementData.class, SkillLearnData.class, UseData.class, 
			 LegionMemberAddData.class, LegionMemberEnterGameData.class})
public abstract class XMLAchievement {

	@XmlAttribute(name = "id", required = true)
	protected int id;
	@XmlAttribute(name = "movie", required = false)
	protected int achievementMovie;

	/**
	 * Gets the value of the id property.
	 *
	 * @return
	 */
	public int getId() {
		return id;
	}

	public int getAchievementMovie() {
		return achievementMovie;
	}

	public abstract void register(AchievementEngine achievementEngine);

}
