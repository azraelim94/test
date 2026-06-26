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
package org.lightning.digital.game.model.account;

import java.sql.Timestamp;

/**
 * @author WeRn
 *
 */
public class PlayerDeleting {

	private int playerId;
	private Timestamp startTime;
	private Timestamp endTime;
	private int status;

	public PlayerDeleting(int playerId, int status, Timestamp startTime, Timestamp endTime) {
		this.playerId = playerId;
		this.status = status;
		this.startTime = startTime;
		this.endTime = endTime;
	}
	
	public int getPlayerId() {
		return playerId;
	}
	
	public int getStatus() {
		return status;
	}

	public Timestamp getStartTime() {
		return startTime;
	}

	public Timestamp getEndTime() {
		return endTime;
	}
}
