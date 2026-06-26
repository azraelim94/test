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

import com.lightning.digital.login.network.game.GsClientPacket;
import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.clientpackets.CM_ACCOUNT_AUTH;
import com.lightning.digital.login.network.game.clientpackets.CM_ACCOUNT_DISCONNECTED;
import com.lightning.digital.login.network.game.clientpackets.CM_ACCOUNT_LIST;
import com.lightning.digital.login.network.game.clientpackets.CM_ACCOUNT_LOGIN_LOG;
import com.lightning.digital.login.network.game.clientpackets.CM_ACCOUNT_RECONNECT_KEY;
import com.lightning.digital.login.network.game.clientpackets.CM_CHANGE_ALLOWED_HDD_SERIAL;
import com.lightning.digital.login.network.game.clientpackets.CM_CHANGE_ALLOWED_IP;
import com.lightning.digital.login.network.game.clientpackets.CM_CHANGE_SESSION_ID;
import com.lightning.digital.login.network.game.clientpackets.CM_GS_AUTH;
import com.lightning.digital.login.network.game.clientpackets.CM_GS_CHARACTER;
import com.lightning.digital.login.network.game.clientpackets.CM_GS_PONG;
import com.lightning.digital.login.network.game.clientpackets.CM_HDD_SERIAL;
import com.lightning.digital.login.network.game.clientpackets.CM_LS_CONTROL;
import com.lightning.digital.login.network.game.clientpackets.CM_MAC;
import com.lightning.digital.login.network.game.clientpackets.CM_MONEY_REQUEST;
import com.lightning.digital.login.network.game.clientpackets.CM_PREMIUM_UPDATE;
import com.lightning.digital.login.network.game.clientpackets.us.CM_BAN;
import com.lightning.digital.login.network.game.clientpackets.us.CM_HDD_BAN;
import com.lightning.digital.login.network.game.clientpackets.us.CM_IP_BAN;
import com.lightning.digital.login.network.game.clientpackets.us.CM_MAC_BAN;
import com.lightning.digital.sdk.models.ConnectionState;

/**
 * @author -Nemesiss-
 */
public class GsPacketHandlerFactory {

	private static final Logger log = LoggerFactory.getLogger(GsPacketHandlerFactory.class);

	public static GsClientPacket handle(ByteBuffer data, GsConnection client) {
		GsClientPacket msg = null;
		ConnectionState state = client.getState();
		int id = data.get() & 0xff;

		switch (state) {
			case CONNECTED: {
				switch (id) {
					case 0:
						msg = new CM_GS_AUTH();
						break;
					case 13:
						msg = new CM_MAC();
						break;
					default:
						unknownPacket(state, id);
				}
				break;
			}
			case AUTHED: {
				switch (id) {
					case 1:
						msg = new CM_ACCOUNT_AUTH();
						break;
					case 2:
						msg = new CM_ACCOUNT_RECONNECT_KEY();
						break;
					case 3:
						msg = new CM_ACCOUNT_DISCONNECTED();
						break;
					case 4:
						msg = new CM_ACCOUNT_LIST();
						break;
					case 5:
						msg = new CM_LS_CONTROL();
						break;
					case 8:
						msg = new CM_GS_CHARACTER();
						break;
					case 12:
						msg = new CM_GS_PONG();
						break;
					case 13:
						msg = new CM_MAC();
						break;
					case 15:
						msg = new CM_HDD_SERIAL();
						break;
					case 17:
						msg = new CM_ACCOUNT_LOGIN_LOG();
						break;
					case 18:
						msg = new CM_CHANGE_ALLOWED_HDD_SERIAL();
						break;
					case 19:
						msg = new CM_CHANGE_ALLOWED_IP();
						break;
					case 20:
						msg = new CM_CHANGE_SESSION_ID();
						break;
					case 21:
						msg = new CM_MONEY_REQUEST();
						break;
					case 43:
						msg = new CM_PREMIUM_UPDATE();
						break;
						
					case 50:
						msg = new CM_BAN();
						break;
					case 51:
						msg = new CM_HDD_BAN();
						break;
					case 52:
						msg = new CM_MAC_BAN();
						break;
					case 53:
						msg = new CM_IP_BAN();
						break;
					default:
						unknownPacket(state, id);
				}
				break;
			}
		default:
			break;
		}
		
		if(msg != null) {
			msg.setConnection(client);
			msg.setBuffer(data);
		}
		
		return msg;
	}

	private static void unknownPacket(ConnectionState state, int id) {
		log.warn(String.format("Unknown packet recived from Game Server: 0x%02X state=%s", id, state.toString()));
	}
}
