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
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.engines.events.models.EventType;
import org.lightning.digital.game.engines.events.templates.locationRewards.LocationRewards;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "location_rewards")
public class LocationRewardsData {
	
	@XmlElement(name ="location_reward")
	private List<LocationRewards> locationReward;
	
	private Map<EventType, LocationRewards> rewardsByEventType = new HashMap<>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(locationReward == null)
			locationReward = new ArrayList<LocationRewards>();
		for(LocationRewards lr : locationReward) {
			if (lr.isEnabled())
				if (rewardsByEventType.containsKey(lr.getEventType())) {
					throw new GameServerError("An message with this eventType: " + lr.getEventType() + " already exists in the list. The message cannot be repeated.");
				}
				rewardsByEventType.put(lr.getEventType(), lr);
		}
		locationReward.clear();
		locationReward = null;
	}
	
	public Collection<LocationRewards> getLocationRewards() {
		return rewardsByEventType.values();
	}
	
	public LocationRewards getLocationReward(EventType eventType) {
		return rewardsByEventType.get(eventType);
	}
	
	
	
	public int size() {
		return this.rewardsByEventType.size();
	}
}
