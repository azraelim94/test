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

import java.sql.Timestamp;

/**
 * @author WeRn
 *
 */
public class PlayerInfo {

	private int playerId;
	private int accountId;
	private String accountName;
	private String playerName;
	private Race race;
	private PlayerClass playerClass;
	private int status;
	private Timestamp lastOnline;
	
	public PlayerInfo(int playerId, int accountId, String playerName, Race race, PlayerClass playerClass, int status, Timestamp lastOnline) {
		this.playerId = playerId;
		this.accountId = accountId;
		this.playerName = playerName;
		this.race = race;
		this.playerClass = playerClass;
		this.status = status;
		this.lastOnline = lastOnline;
	}

	public int getPlayerId() {
		return playerId;
	}

	public void setPlayerId(int playerId) {
		this.playerId = playerId;
	}
	public String getAccountName() {
		return accountName;
	}

	public int getAccountId() {
		return accountId;
	}


	
	public String getPlayerName() {
		return playerName;
	}

	public Race getRace() {
		return race;
	}

	public PlayerClass getPlayerClass() {
		return playerClass;
	}

	public int getStatus() {
		return status;
	}

	public Timestamp getLastOnline() {
		return lastOnline;
	}
}
