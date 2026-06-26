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

package org.lightning.digital.game.network.login.clientpackets;

import org.lightning.digital.game.model.account.AccountTime;
import org.lightning.digital.game.network.login.LoginServer;
import org.lightning.digital.game.network.login.LsClientPacket;

/**
 * In this packet LoginServer is answering on GameServer request about valid
 * authentication data and also sends account name of user that is
 * authenticating on GameServer.
 * 
 * @author WeRn
 */
public class CM_ACOUNT_AUTH_RESPONSE extends LsClientPacket {

	private int accountId;
	private boolean result;
	private String accountName;
	private AccountTime accountTime;
	private byte accessLevel;
	private boolean isPremium;
	private long endPremiumTime;
	private int balance;

	public CM_ACOUNT_AUTH_RESPONSE(int opCode) {
		super(opCode);
	}

	@Override
	public void readImpl() {
		accountId = readD();
		result = readC() == 1;

		if (result) {
			accountName = readS();
			accountTime = new AccountTime();

			accountTime.setAccumulatedOnlineTime(readQ());
			accountTime.setAccumulatedRestTime(readQ());

			accessLevel = (byte) readC();
			isPremium = readC() == 1;
			endPremiumTime = readQ();
			balance = readD();
			
		}
	}

	@Override
	public void runImpl() {
		LoginServer.getInstance().accountAuthenticationResponse(accountId, accountName, result, accountTime, accessLevel, isPremium, endPremiumTime, balance);
	}
}
