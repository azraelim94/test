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
package org.lightning.digital.game.engines.events.templates.battlegroundRewards;

import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.engines.events.models.ObjectStatus;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "reward")
public class BattlegroundReward {

	@XmlElement(name = "item")
	private List<BattlegroundRewardsItem> items;
	
	@XmlAttribute(name = "type")
	private ObjectStatus type;
	
	@XmlAttribute(name = "ap")
	private int abyssPoints;
	
	@XmlAttribute(name = "gp")
	private int gloryPoints;
	
	@XmlAttribute(name = "toll")
	private int toll;
	
	@XmlAttribute(name = "kinah")
	private long kinah;
	
	@XmlAttribute(name = "score")
	private int score;

	public List<BattlegroundRewardsItem> getItems() {
		return items;
	}

	public ObjectStatus getType() {
		return type;
	}

	public int getAbyssPoints() {
		return abyssPoints;
	}

	public int getGloryPoints() {
		return gloryPoints;
	}

	public int getToll() {
		return toll;
	}

	public long getKinah() {
		return kinah;
	}

	public int getScore() {
		return score;
	}
}
