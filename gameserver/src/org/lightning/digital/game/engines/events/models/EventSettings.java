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
package org.lightning.digital.game.engines.events.models;

import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author WeRn
 *
 */
public class EventSettings {

	private Player player;
	private boolean bandit = false;
	private boolean outcast = false;
	private EventTeam team = EventTeam.NONE;
	private boolean removePremiumBuff = false;
	private boolean inEventLocation = false;
	
	public EventSettings(Player player) {
		this.player = player;
	}
	
	public boolean isBandit() {
		return bandit;
	}
	
	public void setBandit(boolean value) {
		this.bandit = value;
	}

	public Player getPlayer() {
		return player;
	}

	public boolean isOutcast() {
		return outcast;
	}

	public void setOutcast(boolean outcast) {
		this.outcast = outcast;
	}
	
	public EventTeam getEventTeam() {
		return this.team;
	}
	
	public void setEventTeam(EventTeam value) {
		this.team = value;
	}

	public boolean isRemovePremiumBuff() {
		return removePremiumBuff;
	}

	public void setRemovePremiumBuff(boolean removePremiumBuff) {
		this.removePremiumBuff = removePremiumBuff;
	}

	public boolean isInEventLocation() {
		return inEventLocation;
	}

	public void setInEventLocation(boolean inEventLocation) {
		this.inEventLocation = inEventLocation;
	}
}
