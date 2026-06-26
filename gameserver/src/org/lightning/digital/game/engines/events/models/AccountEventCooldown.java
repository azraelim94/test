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

/**
 * @author WeRn
 *
 */
public class AccountEventCooldown {

	private int accountId;
	private int eventId;
	private long reuseTime;
	private int enterCount;
	
	public AccountEventCooldown(int accountId, int eventId, long reuseTime, int enterCount) {
		this.accountId = accountId;
		this.eventId = eventId;
		this.reuseTime = reuseTime;
		this.enterCount = enterCount;
	}

	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	public int getEventId() {
		return eventId;
	}

	public void setEventId(int eventId) {
		this.eventId = eventId;
	}

	public long getReuseTime() {
		return reuseTime;
	}

	public void setReuseTime(long reuseTime) {
		this.reuseTime = reuseTime;
	}

	public int getEnterCount() {
		return enterCount;
	}

	public void setEnterCount(int enterCount) {
		this.enterCount = enterCount;
	}
	
	public void increaseEnterCount() {
		this.enterCount = this.enterCount + 1;
	}
}
