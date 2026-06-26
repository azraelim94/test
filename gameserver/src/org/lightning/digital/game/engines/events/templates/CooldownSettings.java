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

import org.lightning.digital.game.engines.events.models.EventCooldownType;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "cooldown_settigs")
public class CooldownSettings {

	@XmlAttribute(name = "time")
	private int cooldownTime;
	
	@XmlAttribute(name = "count")
	private int maxEnterCount = 999;
	
	@XmlAttribute(name = "premium_count")
	private int premiumMaxEnterCount = this.maxEnterCount;
	
	@XmlAttribute(name = "type")
	private EventCooldownType cooldownEventType = EventCooldownType.PLAYER;
	
	public int getCooldownTime() {
		return cooldownTime;
	}

	public int getMaxEnterCount() {
		return maxEnterCount;
	}

	public void setMaxEnter(int maxEnter) {
		this.maxEnterCount = maxEnter;
	}
	
	public int getPremiumEnterCount() {
		return premiumMaxEnterCount;
	}

	public void setPremiumEnterCount(int premiumEnterCount) {
		this.premiumMaxEnterCount = premiumEnterCount;
	}
	
	public EventCooldownType getCooldownType() {
		return cooldownEventType;
	}

	public void setCooldownType(EventCooldownType cooldownType) {
		this.cooldownEventType = cooldownType;
	}
}
