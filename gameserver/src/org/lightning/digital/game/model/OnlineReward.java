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
package org.lightning.digital.game.model;

import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author WeRn
 *
 */
public class OnlineReward {

	private final Player player;
	private int tolls;
	private int ap;
	private int gp;
	private final int[] letterIds;
	private final long creationTime;
	private boolean isRewarded;
	
	public OnlineReward(Player player, int tolls, int ap, int gp, int[] letterIds) {
		this.player = player;
		this.tolls = tolls;
		this.ap = ap;
		this.gp = gp;
		this.letterIds = letterIds;
		this.creationTime = System.currentTimeMillis();
		this.setRewarded(false);
	}

	public boolean isRewarded() {
		return isRewarded;
	}

	public void setRewarded(boolean isRewarded) {
		this.isRewarded = isRewarded;
	}

	public long getCreationTime() {
		return creationTime;
	}

	public int[] getLetterIds() {
		return letterIds;
	}

	public int getTolls() {
		return tolls;
	}

	public void setTolls(int tolls) {
		this.tolls = tolls;
	}

	public Player getPlayer() {
		return player;
	}

	public int getAp() {
		return ap;
	}

	public void setAp(int ap) {
		this.ap = ap;
	}

	public int getGp() {
		return gp;
	}

	public void setGp(int gp) {
		this.gp = gp;
	}
	
	
}
