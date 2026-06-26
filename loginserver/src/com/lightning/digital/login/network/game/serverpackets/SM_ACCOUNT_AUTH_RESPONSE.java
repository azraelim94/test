/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.lightning.digital.login.network.game.serverpackets;

import com.lightning.digital.login.model.AccountTime;
import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.GsServerPacket;

/**
 * In this packet LoginServer is answering on GameServer request about valid authentication data and also sends account
 * name of user that is authenticating on GameServer.
 * 
 * @author WeRn
 */
public class SM_ACCOUNT_AUTH_RESPONSE extends GsServerPacket {

	private int accountId;
	private boolean ok;
	private String accountName;
	private byte accessLevel;
	private boolean isPremium;
	private long premiumEndTime;
	private int balance;

	public SM_ACCOUNT_AUTH_RESPONSE(int accountId, boolean ok, String accountName, byte accessLevel, boolean isPremium, long premiumEndTime, int balance) {
		this.accountId = accountId;
		this.ok = ok;
		this.accountName = accountName;
		this.accessLevel = accessLevel;
		this.isPremium = isPremium;
		this.premiumEndTime = premiumEndTime;
		this.balance = balance;
	}

	@Override
	protected void writeImpl(GsConnection con) {
		writeC(1);
		writeD(accountId);
		writeC(ok ? 1 : 0);

		if (ok) {
			writeS(accountName);
			AccountTime accountTime = con.getGameServerInfo().getAccountFromGameServer(accountId).getAccountTime();
			writeQ(accountTime.getAccumulatedOnlineTime());
			writeQ(accountTime.getAccumulatedRestTime());
			writeC(accessLevel);
			writeC(isPremium ? 1 : 0);
			writeQ(premiumEndTime);
			writeD(balance);
		}
	}
}
