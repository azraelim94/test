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
package org.lightning.digital.game.model.templates.item;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.zone.models.ZoneName;
import org.lightning.digital.game.model.Gender;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;

/**
 * @author Rolandas
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UseLimits")
public class ItemUseLimits {

	@XmlAttribute(name = "usedelay")
	private int useDelay;

	@XmlAttribute(name = "usedelayid")
	private int useDelayId;

	@XmlAttribute(name = "ownership_world")
	private int ownershipWorldId;

	@XmlAttribute(name = "usearea")
	private String usearea;

	@XmlAttribute(name = "gender")
	private Gender genderPermitted;

	@XmlAttribute(name = "ride_usable")
	private Boolean rideUsable;

	@XmlAttribute(name = "rank_min")
	private int minRank;

	@XmlAttribute(name = "rank_max")
	private int maxRank = AbyssRankEnum.SUPREME_COMMANDER.getId();

	@XmlAttribute(name = "purchable_rank_min")
	private int minRankPuchable;

	@XmlAttribute(name = "recommend_rank")
	private int recommendRank;

	@XmlAttribute(name = "guild_level")
	private int guildLevel;

	@XmlAttribute(name = "pack_count")
	private int packCount = -1;

	public int getDelayId() {
		return useDelayId;
	}

	public void setDelayId(int delayId) {
		useDelayId = delayId;
	}

	public int getDelayTime() {
		return useDelay;
	}

	public void setDelayTime(int useDelay) {
		this.useDelay = useDelay;
	}

	public ZoneName getUseArea() {
		  if (this.usearea == null)
			  return null;

		  try {
		      return ZoneName.createOrGet(this.usearea);
		  }
		  catch (Exception e) {
		      return null;
		  }
	}

	public int getOwnershipWorld() {
		return ownershipWorldId;
	}

	public Gender getGenderPermitted() {
		return genderPermitted;
	}

	public boolean isRideUsable() {
		if (rideUsable == null)
			return false;
		return rideUsable;
	}

	public int getMinRank() {
		return minRank;
	}

	public int getMaxRank() {
		return maxRank;
	}

	public int getMinRankPurchable() {
		return minRankPuchable;
	}
	
	public int getRecommendRank() {
		return recommendRank;
	}

	public boolean verifyRank(int rank) {
		return minRank <= rank && maxRank >= rank;
	}

	public int getGuildLevelPermitted() {
		return guildLevel;
	}

	public int getPackCount() {
		return packCount;
	}
}
