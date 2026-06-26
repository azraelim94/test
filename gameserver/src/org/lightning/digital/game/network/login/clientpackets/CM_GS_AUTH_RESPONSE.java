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

import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.network.login.LoginServer;
import org.lightning.digital.game.network.login.LoginServerConnection.State;
import org.lightning.digital.game.network.login.LsClientPacket;
import org.lightning.digital.game.network.login.serverpackets.SM_ACCOUNT_LIST;
import org.lightning.digital.game.network.login.serverpackets.SM_GS_AUTH;

import com.aionemu.commons.utils.ExitCode;

/**
 * This packet is response for SM_GS_AUTH its notify Gameserver if registration
 * was ok or what was wrong.
 * 
 * @author WeRN
 */
public class CM_GS_AUTH_RESPONSE extends LsClientPacket {

	private int response;

	public CM_GS_AUTH_RESPONSE(int opCode) {
		super(opCode);
	}

	@Override
	public void readImpl() {
		response = readC();
	}

	@Override
	public void runImpl() {
		if (response == 0) {
			getConnection().setState(State.AUTHED);
			sendPacket(new SM_ACCOUNT_LIST(LoginServer.getInstance().getLoggedInAccounts()));
		}
		else if (response == 1) {
			LoggerManager.error("GameServer is not authenticated at LoginServer side, shutting down!", LoggerType.CLIENT_PACKET);
			System.exit(ExitCode.CODE_ERROR);
		}
		else if (response == 2) {
			LoggerManager.info("GameServer is already registered at LoginServer side! trying again...", LoggerType.CLIENT_PACKET );
			ThreadPoolManager.getInstance().schedule(() -> {
				CM_GS_AUTH_RESPONSE.this.sendPacket(new SM_GS_AUTH());
			}, 10000);
		}
	}
}
