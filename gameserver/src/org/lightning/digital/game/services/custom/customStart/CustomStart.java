/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services.custom.customStart;

import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name ="custom_start")
public class CustomStart {

	@XmlElement(name = "custom_item")
	private List<CustomItem> customItem;
	
	@XmlAttribute(name = "player_class")
	private PlayerClass playerClass;
	
	@XmlAttribute(name = "race")
	private Race race;
	
	@XmlAttribute(name = "kinah")
	private long kinah = 0;
	
	@XmlAttribute(name = "toll")
	private int toll = 0;
	
	@XmlAttribute(name = "ap")
	private int ap = 0;
	
	@XmlAttribute(name = "gp")
	private int gp = 0;

	public List<CustomItem> getCustomItem() {
		return customItem;
	}

	public PlayerClass getPlayerClass() {
		return playerClass;
	}

	public Race getRace() {
		return race;
	}

	public long getKinah() {
		return kinah;
	}

	public int getToll() {
		return toll;
	}

	public int getAp() {
		return ap;
	}

	public int getGp() {
		return gp;
	}
}
