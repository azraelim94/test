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
package org.lightning.digital.game.engines.events.templates.locationRewards;

import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "reward")
public class LocationReward {
	
	@XmlElement(name = "item")
	private List<LocationRewardsItem> items;
	
	@XmlAttribute(name = "position_min")
	private int positionMin;
	
	@XmlAttribute(name = "position_max")
	private int positionMax;
	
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

	public List<LocationRewardsItem> getItems() {
		return items;
	}

	public int getPositionMin() {
		return positionMin;
	}

	public int getPositionMax() {
		return positionMax;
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
