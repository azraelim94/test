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
package org.lightning.digital.game.services.anticheat;

import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author WeRn
 *
 */
public class PlayerAnticheatStatus {

	private Player player;
	private boolean admin;
	private int attackWarnCount = 0;
	
	public PlayerAnticheatStatus(Player player, boolean admin) {
		this.player = player;
		this.admin = admin;
	}

	public Player getPlayer() {
		return player;
	}

	public boolean isAdmin() {
		return admin;
	}

	public void setAdmin(boolean admin) {
		this.admin = admin;
	}

	public int getAttackWarnCount() {
		return attackWarnCount;
	}

	public void setAttackWarnCount(int attackWarnCount) {
		this.attackWarnCount = attackWarnCount;
	}
	
	public void increaseAttackWarnCount() {
		this.attackWarnCount += 1;
	}
	
	public void clearAttackWarnCount() {
		this.attackWarnCount = 0;
	}
}
