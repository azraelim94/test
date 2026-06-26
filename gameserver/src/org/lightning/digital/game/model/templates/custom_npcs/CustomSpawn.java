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
package org.lightning.digital.game.model.templates.custom_npcs;

import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.dataholders.NpcData;
import org.lightning.digital.game.dataholders.NpcDropData;
import org.lightning.digital.game.model.templates.spawns.SpawnMap;


/**
 * @author ViAl
 *
 */
@XmlRootElement(name = "custom_spawn")
public class CustomSpawn {
	@XmlElement(name = "spawn_map", required = true)
	private List<SpawnMap> spawnMap;
	@XmlElement(name = "npc_templates", required = true)
	private NpcData npcData;
	@XmlElement(name = "npc_drops", required = true)
	private NpcDropData npcDropData;
	@XmlAttribute(name = "id")
	private int id;
	@XmlAttribute(name = "name")
	private String name;
	@XmlAttribute(name = "is_enabled")
	private boolean isEnabled;
	@XmlAttribute(name = "schedule_spawn", required = false)
	private String scheduleSpawn = "";
	@XmlAttribute(name = "schedule_despawn", required = false)
	private String scheduleDespawn = "";
	
	public List<SpawnMap> getSpawnMaps() {
		return spawnMap;
	}
	
	public NpcData getNpcData() {
		return npcData;
	}
	
	public NpcDropData getNpcDropData() {
		return npcDropData;
	}
	
	public int getId() {
		return id;
	}
	
	public String getName() {
		return name;
	}

	public boolean isEnabled() {
		return isEnabled;
	}

	
	public String getScheduleSpawn() {
		return scheduleSpawn;
	}

	
	public String getScheduleDespawn() {
		return scheduleDespawn;
	}
	
}
