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

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;


/**
 * @author ViAl
 *
 */
@XmlRootElement(name = "registrator_spawn")
public class RegistratorSpawn {
	
	@XmlAttribute(name = "is_enabled")
	private boolean isEnabled;
	@XmlAttribute(name = "world_id")
	private int worldId;
	@XmlAttribute(name = "event_id")
	private int eventId;
	@XmlAttribute(name = "npc_id")
	private int npcId;
	@XmlAttribute(name = "x")
	private float x;
	@XmlAttribute(name = "y")
	private float y;
	@XmlAttribute(name = "z")
	private float z;
	@XmlAttribute(name = "h")
	private int h;
	
	public boolean isEnabled() {
		return isEnabled;
	}
	
	public int getWorldId() {
		return worldId;
	}
	
	public int getEventId() {
		return eventId;
	}
	
	public int getNpcId() {
		return npcId;
	}
	
	public float getX() {
		return x;
	}
	
	public float getY() {
		return y;
	}
	
	public float getZ() {
		return z;
	}
	
	public int getH() {
		return h;
	}
	
	
}
