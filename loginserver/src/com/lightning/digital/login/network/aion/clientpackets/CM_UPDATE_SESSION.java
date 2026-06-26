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

import com.lightning.digital.login.controller.AccountController;
import com.lightning.digital.login.network.aion.AionClientPacket;
import com.lightning.digital.login.network.aion.LoginConnection;

/**
 * This packet is send when client was connected to game server and now is reconnection to login server.
 * 
 * @author -Nemesiss-
 */
public class CM_UPDATE_SESSION extends AionClientPacket {

	private int accountId;
	private int loginOk;
	private int reconnectKey;

	public CM_UPDATE_SESSION(ByteBuffer buf, LoginConnection client) {
		super(buf, client, 0x08);
	}

	@Override
	protected void readImpl() {
		accountId = readD();
		loginOk = readD();
		reconnectKey = readD();
	}

	@Override
	protected void runImpl() {
		AccountController.getInstance().authReconnectingAccount(accountId, loginOk, reconnectKey, getConnection());
	}
}
