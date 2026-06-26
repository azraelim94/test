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
package org.lightning.digital.game.model.templates.spawns.assaults;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.siege.AssaultType;
import org.lightning.digital.game.model.templates.spawns.Spawn;


/**
 * @author Whoop
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AssaultWave")
public class AssaultWave {
	
	@XmlAttribute(name = "wave")
	private AssaultType wave;
	@XmlElement(name = "spawn")
	private List<Spawn> spawns;
	@XmlTransient
	private int worldId;
	@XmlTransient
	private int siegeId;
	
	public AssaultType getAssaultType() {
		return wave;
	}
	
	public List<Spawn> getSpawns() {
		return spawns;
	}

	public int getWorldId() {
		return worldId;
	}

	public void setWorldId(int worldId) {
		this.worldId = worldId;
	}

	
	public int getSiegeId() {
		return siegeId;
	}

	
	public void setSiegeId(int siegeId) {
		this.siegeId = siegeId;
	}
}
