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
package com.lightning.digital.login.network.factories;

import java.nio.ByteBuffer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.network.aion.AionClientPacket;
import com.lightning.digital.login.network.aion.LoginConnection;
import com.lightning.digital.login.network.aion.clientpackets.CM_AUTH_GG;
import com.lightning.digital.login.network.aion.clientpackets.CM_LOGIN;
import com.lightning.digital.login.network.aion.clientpackets.CM_PLAY;
import com.lightning.digital.login.network.aion.clientpackets.CM_SERVER_LIST;
import com.lightning.digital.login.network.aion.clientpackets.CM_UPDATE_SESSION;
import com.lightning.digital.sdk.models.ConnectionState;

/**
 * @author -Nemesiss-
 */
public class AionPacketHandlerFactory {

	private static final Logger log = LoggerFactory.getLogger(AionPacketHandlerFactory.class);

	public static AionClientPacket handle(ByteBuffer data, LoginConnection client) {
		AionClientPacket msg = null;
		ConnectionState state = client.getState();
		int id = data.get() & 0xff;

		switch (state) {
			case CONNECTED: {
				switch (id) {
					case 0x07:
						msg = new CM_AUTH_GG(data, client);
						break;
					case 0x08:
						msg = new CM_UPDATE_SESSION(data, client);
						break;
					default:
						unknownPacket(state, id);
				}
				break;
			}
			case AUTHED_GG: {
				switch (id) {
					case 0x00:
						msg = new CM_LOGIN(data, client);
						break;
					default:
						unknownPacket(state, id);
				}
				break;
			}
			case AUTHED_LOGIN: {
				switch (id) {
					case 0x05:
						msg = new CM_SERVER_LIST(data, client);
						break;
					case 0x02:
						msg = new CM_PLAY(data, client);
						break;
					default:
						unknownPacket(state, id);
				}
				break;
			}
		default:
			break;
		}
		
		return msg;
	}

	private static void unknownPacket(ConnectionState state, int id) {
		log.warn(String.format("Unknown packet recived from Aion client: 0x%02X state=%s", id, state.toString()));
	}
}
