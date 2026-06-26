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
package org.lightning.digital.game.model.gameobjects.player;

/**
 * @author WeRn
 *
 */
public class CommandCooldown {

	private Player player;
	private String commandName;
	private long cooldownSec;
	private long startTime;
	
	public CommandCooldown(Player player, String commandName, long cooldownSec, long startTime) {
		this.player = player;
		this.commandName = commandName;
		this.cooldownSec = cooldownSec;
		this.startTime = startTime;
	}
	
	public Player getPlayer() {
		return player;
	}
	
	public String getCommandName() {
		return commandName;
	}
	
	public long getCooldownSec() {
		return cooldownSec;
	}
	
	public long getStartTime() {
		return startTime;
	}
	
	public long getEndTimeToSeconds() {
		return (this.startTime / 1000) + this.cooldownSec;
	}
	
	public long getCooldown() {
		return getEndTimeToSeconds() - (System.currentTimeMillis() / 1000);
	}
}
