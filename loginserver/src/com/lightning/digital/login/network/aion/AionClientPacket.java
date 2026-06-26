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
package com.lightning.digital.login.network.aion;

import java.nio.ByteBuffer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.model.Account;
import com.lightning.digital.sdk.network.packet.BaseClientPacket;

/**
 * Base class for every Aion -> LS Client Packet
 * 
 * @author -Nemesiss-
 */
public abstract class AionClientPacket extends BaseClientPacket<LoginConnection> {

	private static final Logger log = LoggerFactory.getLogger(AionClientPacket.class);

	protected AionClientPacket(ByteBuffer buf, LoginConnection client, int opcode) {
		super(buf, opcode);
		setConnection(client);
	}

	@Override
	public final void run() {
		try {
			runImpl();
		}
		catch (Throwable e) {
			String name;
			Account account = getConnection().getAccount();
			if (account != null) {
				name = account.getName();
			}
			else {
				name = getConnection().getIP();
			}

			log.error("error handling client (" + name + ") message " + this, e);
		}
	}

	protected void sendPacket(AionServerPacket msg) {
		getConnection().sendPacket(msg);
	}
}
