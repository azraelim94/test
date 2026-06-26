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
package org.lightning.digital.game.model.gameobjects.player;

/**
 * @author ViAl
 */
public class PortalCooldown {

	private int worldId;
	private long reuseTime;
	private int enterCount;

	public PortalCooldown(int worldId, long reuseTime, int enterCount) {
		this.worldId = worldId;
		this.reuseTime = reuseTime;
		this.enterCount = enterCount;
	}
	
	public void increaseEnterCount() {
		this.enterCount++;
	}
	
	public void decreaseEnterCount() {
		this.enterCount--;
	}
	
	public int getWorldId() {
		return worldId;
	}

	public long getReuseTime() {
		return reuseTime;
	}
	
	public int getEnterCount() {
		return enterCount;
	}
}
