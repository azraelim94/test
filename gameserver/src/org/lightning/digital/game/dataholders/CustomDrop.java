/**
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.lightning.digital.game.dataholders;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.model.drop.NpcDrop;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ViAl
 */
@XmlRootElement(name = "custom_drop")
@XmlAccessorType(XmlAccessType.FIELD)
public class CustomDrop {
	
	private static final Logger log = LoggerFactory.getLogger(CustomDrop.class);
	
	@XmlElement(name = "npc_drop")
	private List<NpcDrop> npcDrop;
	@XmlTransient
	private Map<Integer, NpcDrop> dropById = new HashMap<Integer, NpcDrop>();

	public NpcDrop getNpcDrop(int npcId) {
		return dropById.get(npcId);
	}
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(npcDrop == null)
			return;
		for(NpcDrop drop : npcDrop) {
			if(dropById.containsKey(drop.getNpcId())) {
				log.warn("Trying to set custom drop for npc "+drop.getNpcId()+" twice!");
			}
			else {
				dropById.put(drop.getNpcId(), drop);
			}
		}
		npcDrop.clear();
		npcDrop = null;
	}

	public int size() {
		return dropById.size();
	}
	
	public void clear() {
		this.dropById.clear();
	}
	
	public Map<Integer, NpcDrop> getDrop() {
		return this.dropById;
	}
	
	public void addDrop(Map<Integer, NpcDrop> drop) {
		this.dropById.putAll(drop);
	}
}
