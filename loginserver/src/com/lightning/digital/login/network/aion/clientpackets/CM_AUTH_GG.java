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

import com.lightning.digital.login.network.aion.AionAuthResponse;
import com.lightning.digital.login.network.aion.AionClientPacket;
import com.lightning.digital.login.network.aion.LoginConnection;
import com.lightning.digital.login.network.aion.serverpackets.SM_AUTH_GG;
import com.lightning.digital.login.network.aion.serverpackets.SM_LOGIN_FAIL;
import com.lightning.digital.sdk.models.ConnectionState;

/**
 * @author -Nemesiss-
 */
public class CM_AUTH_GG extends AionClientPacket {

	private int sessionId;

	public CM_AUTH_GG(ByteBuffer buf, LoginConnection client) {
		super(buf, client, 0x07);
	}

	@Override
	protected void readImpl() {
		sessionId = readD();
		readD();
		readD();
		readD();
		readD();
		readB(0x0B);
	}

	@Override
	protected void runImpl() {
		LoginConnection con = getConnection();
		if (con.getSessionId() == sessionId) {
			con.setState(ConnectionState.AUTHED_GG);
			con.sendPacket(new SM_AUTH_GG(sessionId));
		}
		else {
			/**
			 * Session id is not ok - inform client that smth went wrong - dc client
			 */
			con.close(new SM_LOGIN_FAIL(AionAuthResponse.SYSTEM_ERROR), false);
		}
	}
}
