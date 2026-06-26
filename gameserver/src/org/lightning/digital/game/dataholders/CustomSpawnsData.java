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
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.model.templates.custom_npcs.CustomSpawn;


/**
 * @author ViAl
 *
 */
@XmlRootElement(name = "custom_spawns")
@XmlAccessorType(XmlAccessType.FIELD)
public class CustomSpawnsData {

	@XmlElement(name = "custom_spawn")
	private List<CustomSpawn> spawns;
	
	@XmlTransient
	private HashMap<Integer, CustomSpawn> spawnsById = new HashMap<Integer, CustomSpawn>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(spawns == null)
			spawns = new ArrayList<CustomSpawn>();
		for(CustomSpawn npc : spawns) {
			spawnsById.put(npc.getId(), npc);
		}
		spawns.clear();
		spawns = null;
	}

	public CustomSpawn getCustomSpawn(int id) {
		return spawnsById.get(id);
	}
	
	public Collection<CustomSpawn> getCustomSpawns() {
		return spawnsById.values();
	}
	
	public int size() {
		return spawnsById.size();
	}
	
}
