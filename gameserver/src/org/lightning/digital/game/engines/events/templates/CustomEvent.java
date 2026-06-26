/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.engines.events.templates;

import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.ServerVariablesDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.NpcData;
import org.lightning.digital.game.dataholders.NpcDropData;
import org.lightning.digital.game.dataholders.NpcSkillData;
import org.lightning.digital.game.engines.events.models.EntryType;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.drop.NpcDrop;
import org.lightning.digital.game.model.templates.custom_events_schedule.ScheduleGroup2;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnMap;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.models.InstanceType;


/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "custom_event")
public class CustomEvent {
	
	@XmlElement(name = "descriptions")
	private Descriptions descriptions;
	
	@XmlElement(name = "restrictions")
	private Restrictions restrictions;
	
	@XmlElement(name = "cooldown_settings")
	private CooldownSettings cooldownSettings;
	
	@XmlElement(name = "color_announces")
	private ColorAnnounces colorAnnounces;
	
	@XmlElement(name = "registrators")
	private Registrators registrators;
	
	@XmlElement(name = "entry_points")
	private EntryPoints entryPoints;
	
	@XmlElement(name = "schedule_group")
	private ScheduleGroup scheduleGroup;
	
	@XmlElement(name = "registration_properties")
	private RegistrationProperties regProperties;
	
	@XmlElement(name = "spawns", required = false)
	private SpawnMap spawnMap;
	
	@XmlElement(name = "npc_templates", required = false)
	private NpcData npcData;
	
	@XmlElement(name = "npc_drops", required = false)
	private NpcDropData npcDropData;
	
	@XmlElement(name = "npc_skill_templates", required = false)
	private NpcSkillData npcSkillsData;
	
	@XmlAttribute(name = "event_id")
	private int eventId;
	
	@XmlAttribute(name = "world_id")
	private int worldId;
	
	@XmlAttribute(name = "instance_type")
	private InstanceType instanceType;
	
	@XmlAttribute(name = "permanent_instance")
	private boolean permanentInstance;
	
	@XmlAttribute(name = "is_enabled")
	private boolean isEnabled;
	
	@XmlAttribute(name = "hide_info")
	private boolean hideInfo;
	
	@XmlAttribute(name = "elyos_morph_id")
	private int elyosMorphId;
	
	@XmlAttribute(name = "asmos_morph_id")
	private int asmosMorphId;
	
	@XmlAttribute(name = "run_at_startup")
	private boolean runAtStartup;

	@XmlAttribute(name = "allowed_classes")
	public String aClasses;
	
	@XmlTransient
	private PlayerClass[] allowedClasses;
	
	@XmlTransient
	private int avgStartTime;
	
	@XmlTransient
	private long lastStartTime;
	
	@XmlTransient
	public String SERVER_VARIABLES_KEY;
	
	@XmlTransient
	private int readinessCheckCount = 0;
	
	@XmlTransient
	private ScheduleGroup2 activeSchedule;
	/**
	 * Permanent instances have link on their WorldMapInstance
	 * after instance creation
	 */
	@XmlTransient
	private WorldMapInstance eventInstance = null;

	public Restrictions getRestrictions() {
		return restrictions;
	}
	
	public CooldownSettings getCooldownSettings() {
		return cooldownSettings;
	}
	
	public Descriptions getDescriptions() {
		return descriptions;
	}
	
	public ColorAnnounces getColorAnnounces() {
		return colorAnnounces;
	}
	
	public Registrators getRegistrators() {
		return registrators;
	}
	
	public EntryPoints getEntryPoints() {
		return entryPoints;
	}

	public List<Schedule> getSchedule() {
		return scheduleGroup.getSchedule();
	}
	
	public RegistrationProperties getRegProperties() {
		return regProperties;
	}

	public SpawnMap getSpawnMap() {
		return spawnMap;
	}

	public NpcData getNpcData() {
		return npcData;
	}

	public NpcDropData getNpcDropData() {
		return npcDropData;
	}

	public NpcSkillData getNpcSkillsData() {
		return npcSkillsData;
	}

	public int getEventId() {
		return eventId;
	}
	
	public int getWorldId() {
		return worldId;
	}
	
	public InstanceType getInstanceType() {
		return instanceType;
	}

	public boolean isPermanentInstance() {
		return permanentInstance;
	}

	public boolean isEnabled() {
		return isEnabled;
	}
	
	public boolean isHideInfo() {
		return hideInfo;
	}

	public int getElyosMorphId() {
		return elyosMorphId;
	}

	public int getAsmosMorphId() {
		return asmosMorphId;
	}

	public boolean isRunAtStartup() {
		return runAtStartup;
	}
	


	public PlayerClass[] getAllowedClasses() {
		return allowedClasses;
	}
	
	public void setAllowedClasses(PlayerClass[] allowedClasses) {
		this.allowedClasses = allowedClasses;
	}

	@XmlTransient
	public WorldMapInstance getEventInstance() {
		return eventInstance;
	}

	public void setEventInstance(WorldMapInstance eventInstance) {
		this.eventInstance = eventInstance;
	}
	
	public String getAvgStartTime() {
		if(avgStartTime == 0)
			avgStartTime = MySQLDataBaseLoader.get(ServerVariablesDAO.class).load(SERVER_VARIABLES_KEY);
		if(avgStartTime == 0)
			return "рассчитывается";
		else
			return avgStartTime / 60 + " min "+avgStartTime % 60 + " sec";
	}

	public void updateAvgStartTime() {
		long currTime = System.currentTimeMillis();
		if(this.lastStartTime != 0) {
			int newAvgTime = (int) (Math.abs((currTime - this.lastStartTime)) / 1000);
			if(this.avgStartTime == 0)
				this.avgStartTime = newAvgTime;
			else
				this.avgStartTime = (int) (this.avgStartTime + newAvgTime) / 2;
			MySQLDataBaseLoader.get(ServerVariablesDAO.class).store(SERVER_VARIABLES_KEY, this.avgStartTime);
		}
		this.lastStartTime = currTime;
	}
	
	public NpcTemplate getNpcTemplate(int npcId) {
		NpcTemplate npcTemplate = null;
		if (this.getNpcData() != null) {
			npcTemplate = this.getNpcData().getNpcTemplate(npcId);
		}
		if(npcTemplate == null) {
			npcTemplate = DataManager.NPC_DATA.getNpcTemplate(npcId);
		}
		if (this.getNpcData() != null && this.getNpcDropData() != null) {
			if(this.getNpcData().getNpcTemplate(npcId) != null) {
					NpcDrop npcDrop = this.getNpcDropData().getNpcDrop(npcId);
					if (npcDrop != null)
						npcTemplate.setNpcDrop(npcDrop);
				}
		}
		else {
			NpcDrop npcDrop = DataManager.NPC_DROP_DATA.getNpcDrop(npcId);
		  npcTemplate.setNpcDrop(npcDrop);
		}
		return npcTemplate;
	}
	
	public int increaseReadynessCheck() {
		this.readinessCheckCount++;
		if(this.readinessCheckCount >= 3601) //1hour
			this.readinessCheckCount = 0;
		return this.readinessCheckCount;
	}

	
	/**
	 * @return the activeSchedule
	 */
	public ScheduleGroup2 getActiveSchedule() {
		return activeSchedule;
	}

	
	/**
	 * @param activeSchedule the activeSchedule to set
	 */
	public void setActiveSchedule(ScheduleGroup2 activeSchedule) {
		this.activeSchedule = activeSchedule;
	}
	
	public boolean isRankedEvent() {
		EntryType et = this.regProperties.getEntryType();
		return (et == EntryType.COMBO_TVT_RANKED || et == EntryType.COMBO_RACE_RANKED);
	}
	

}
			
	
	
			
		
