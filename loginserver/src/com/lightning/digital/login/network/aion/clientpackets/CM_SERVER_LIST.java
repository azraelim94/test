/*
 *   Lightning Digital - Login Server Aion - core Aion emulator emu.
 *   Copyright (C) 2018-2019  Lightning Digital <lightning-digital.ru>
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.lightning.digital.login.network.aion.clientpackets;

import java.nio.ByteBuffer;

import com.lightning.digital.login.GameServerTable;
import com.lightning.digital.login.controller.AccountController;
import com.lightning.digital.login.network.aion.AionAuthResponse;
import com.lightning.digital.login.network.aion.AionClientPacket;
import com.lightning.digital.login.network.aion.LoginConnection;
import com.lightning.digital.login.network.aion.serverpackets.SM_LOGIN_FAIL;

/**
 * @author WeRn
 */
public class CM_SERVER_LIST extends AionClientPacket {

	private int accountId;
	private int loginOk;

	public CM_SERVER_LIST(ByteBuffer buf, LoginConnection client) {
		super(buf, client, 0x05);
	}

	@Override
	protected void readImpl() {
		accountId = readD();
		loginOk = readD();
		readD();// unk
	}

	@Override
	protected void runImpl() {
		LoginConnection con = getConnection();
		if (con.getSessionKey().checkLogin(accountId, loginOk)) {
			if (GameServerTable.getGameServers().size() == 0)
				con.close(new SM_LOGIN_FAIL(AionAuthResponse.NO_GS_REGISTERED), false);
			else
				
				AccountController.getInstance().loadGSCharactersCount(accountId, con);
		}
		else {
			/**
			 * Session key is not ok - inform client that smth went wrong - dc client
			 */
			con.close(new SM_LOGIN_FAIL(AionAuthResponse.SYSTEM_ERROR), false);
		}
	}
}
