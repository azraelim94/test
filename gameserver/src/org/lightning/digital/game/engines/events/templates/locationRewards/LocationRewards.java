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

import org.lightning.digital.game.engines.events.models.EventType;
import org.lightning.digital.game.engines.events.models.rating.EventRatingType;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "location_reward")
public class LocationRewards {

	@XmlElement(name = "reward")
	private List<LocationReward> rewards;
	
	@XmlAttribute(name = "event_type")
	private EventType eventType;
	
	@XmlAttribute(name = "event_rating_type")
	private EventRatingType eventRatingType;
	
	@XmlAttribute(name = "is_enabled")
	private boolean enabled;
	
	@XmlAttribute(name = "is_enable_premium")
	private boolean enabledPremium;
	
	@XmlAttribute(name = "premium_rate")
	private float premiumRate;
	
	public List<LocationReward> getRewards() {
		return rewards;
	}

	public EventType getEventType() {
		return eventType;
	}

	public EventRatingType getEventRatingType() {
		return eventRatingType;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public boolean isEnabledPremium() {
		return enabledPremium;
	}

	public float getPremiumRate() {
		return premiumRate;
	}

	public LocationReward getPositionReward(int position) {
		for(LocationReward r : rewards)
			if(r.getPositionMin() >= position && r.getPositionMax() < position)
				return r;
		return null;
	}
}
