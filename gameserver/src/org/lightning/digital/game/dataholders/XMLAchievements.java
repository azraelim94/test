package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElements;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.engines.achievements.handler.models.AchievData;
import org.lightning.digital.game.engines.achievements.handler.models.CollectData;
import org.lightning.digital.game.engines.achievements.handler.models.CraftData;
import org.lightning.digital.game.engines.achievements.handler.models.EnterWorldData;
import org.lightning.digital.game.engines.achievements.handler.models.EnterZoneData;
import org.lightning.digital.game.engines.achievements.handler.models.HuntData;
import org.lightning.digital.game.engines.achievements.handler.models.HuntSpawnedData;
import org.lightning.digital.game.engines.achievements.handler.models.LegionMemberAddData;
import org.lightning.digital.game.engines.achievements.handler.models.LegionMemberEnterGameData;
import org.lightning.digital.game.engines.achievements.handler.models.OnCustomAchievEventData;
import org.lightning.digital.game.engines.achievements.handler.models.PvpEventKillData;
import org.lightning.digital.game.engines.achievements.handler.models.PvpRankedKillData;
import org.lightning.digital.game.engines.achievements.handler.models.PvpSoloKillData;
import org.lightning.digital.game.engines.achievements.handler.models.PvpWorldKillData;
import org.lightning.digital.game.engines.achievements.handler.models.PvpZoneKillData;
import org.lightning.digital.game.engines.achievements.handler.models.QuestData;
import org.lightning.digital.game.engines.achievements.handler.models.SkillLearnData;
import org.lightning.digital.game.engines.achievements.handler.models.UseData;
import org.lightning.digital.game.engines.achievements.handler.models.XMLAchievement;
import org.lightning.digital.game.engines.achievements.handler.models.XmlAchievementData;

/**
 *
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "achievement_scripts")
public class XMLAchievements {

	@XmlElements({
		@XmlElement(name = "achiev", type = AchievData.class),
		@XmlElement(name = "collect", type = CollectData.class),
		@XmlElement(name = "craft", type = CraftData.class),
		@XmlElement(name = "hunt", type = HuntData.class),
		@XmlElement(name = "hunt_spawned", type = HuntSpawnedData.class),
		@XmlElement(name = "pvp_ranked_kill", type = PvpRankedKillData.class),
		@XmlElement(name = "pvp_world_kill", type = PvpWorldKillData.class),
		@XmlElement(name = "pvp_event_kill", type = PvpEventKillData.class),
		@XmlElement(name = "pvp_zone_kill", type = PvpZoneKillData.class),
		@XmlElement(name = "pvp_solo_kill", type = PvpSoloKillData.class),
		@XmlElement(name = "quest", type = QuestData.class),
		@XmlElement(name = "skill_learn", type = SkillLearnData.class),
		@XmlElement(name = "use", type = UseData.class),
		@XmlElement(name = "world", type = EnterWorldData.class),
		@XmlElement(name = "xml_achievement", type = XmlAchievementData.class),
		@XmlElement(name = "zone", type = EnterZoneData.class),
		@XmlElement(name = "legion_member_add", type = LegionMemberAddData.class),
		@XmlElement(name = "legion_member_enter_game", type = LegionMemberEnterGameData.class),
		@XmlElement(name = "on_custom_event", type = OnCustomAchievEventData.class)})
	protected List<XMLAchievement> data;

	/**
	 * @return the data
	 */
	public List<XMLAchievement> getAchievement() {
		if(data == null)
			return new ArrayList<XMLAchievement>();
		return data;
	}

	/**
	 * @param data the data to set
	 */
	public void setData(List<XMLAchievement> data) {
		this.data = data;
	}
	
	public int size() {
		if(this.data == null)
			return 0;
		return data.size();
	}

}
