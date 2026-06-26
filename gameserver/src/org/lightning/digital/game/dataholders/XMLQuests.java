/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 * aion-unique is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-unique is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.dataholders;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElements;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.engines.quests.handler.models.CraftingRewardsData;
import org.lightning.digital.game.engines.quests.handler.models.FountainRewardsData;
import org.lightning.digital.game.engines.quests.handler.models.ItemCollectingData;
import org.lightning.digital.game.engines.quests.handler.models.ItemOrdersData;
import org.lightning.digital.game.engines.quests.handler.models.KillInWorldData;
import org.lightning.digital.game.engines.quests.handler.models.KillInZoneData;
import org.lightning.digital.game.engines.quests.handler.models.KillSpawnedData;
import org.lightning.digital.game.engines.quests.handler.models.MentorMonsterHuntData;
import org.lightning.digital.game.engines.quests.handler.models.MonsterHuntData;
import org.lightning.digital.game.engines.quests.handler.models.RelicRewardsData;
import org.lightning.digital.game.engines.quests.handler.models.ReportOnLevelUpData;
import org.lightning.digital.game.engines.quests.handler.models.ReportToData;
import org.lightning.digital.game.engines.quests.handler.models.ReportToManyData;
import org.lightning.digital.game.engines.quests.handler.models.SkillUseData;
import org.lightning.digital.game.engines.quests.handler.models.WorkOrdersData;
import org.lightning.digital.game.engines.quests.handler.models.XMLQuest;
import org.lightning.digital.game.engines.quests.handler.models.XmlQuestData;

/**
 * @author MrPoke
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "quest_scripts")
public class XMLQuests {

	@XmlElements({ @XmlElement(name = "report_to", type = ReportToData.class),
		@XmlElement(name = "monster_hunt", type = MonsterHuntData.class),
		@XmlElement(name = "xml_quest", type = XmlQuestData.class),
		@XmlElement(name = "item_collecting", type = ItemCollectingData.class),
		@XmlElement(name = "relic_rewards", type = RelicRewardsData.class),
		@XmlElement(name = "crafting_rewards", type = CraftingRewardsData.class),
		@XmlElement(name = "report_to_many", type = ReportToManyData.class),
		@XmlElement(name = "kill_in_world", type = KillInWorldData.class),
		@XmlElement(name = "kill_in_zone", type = KillInZoneData.class),
		@XmlElement(name = "skill_use", type = SkillUseData.class),
		@XmlElement(name = "kill_spawned", type = KillSpawnedData.class),
		@XmlElement(name = "mentor_monster_hunt", type = MentorMonsterHuntData.class),
		@XmlElement(name = "fountain_rewards", type = FountainRewardsData.class),
		@XmlElement(name = "item_order", type = ItemOrdersData.class),
		@XmlElement(name = "work_order", type = WorkOrdersData.class),
		@XmlElement(name = "report_on_levelup", type = ReportOnLevelUpData.class)})
	protected List<XMLQuest> data;

	/**
	 * @return the data
	 */
	public List<XMLQuest> getQuest() {
		return data;
	}

	/**
	 * @param data
	 *          the data to set
	 */
	public void setData(List<XMLQuest> data) {
		this.data = data;
	}
}
