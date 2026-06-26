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
package com.lightning.digital.login.network.game.clientpackets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.GameServerTable;
import com.lightning.digital.login.network.game.GsAuthResponse;
import com.lightning.digital.login.network.game.GsClientPacket;
import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.serverpackets.SM_GS_AUTH_RESPONSE;
import com.lightning.digital.login.network.game.serverpackets.SM_HDD_BAN_LIST;
import com.lightning.digital.login.network.game.serverpackets.SM_MAC_BAN_LIST;
import com.lightning.digital.login.utils.ThreadPoolManager;
import com.lightning.digital.sdk.models.ConnectionState;

/**
 * This is authentication packet that gs will send to login server for registration.
 * 
 * @author -Nemesiss-
 */
public class CM_GS_AUTH extends GsClientPacket {

	private final Logger log = LoggerFactory.getLogger(CM_GS_AUTH.class);
	private String password;
	private byte gameServerId;
	private int maxPlayers;
	private int port;
	private byte[] defaultAddress;

	@Override
	protected void readImpl() {
		gameServerId = (byte) readC();

		byte len1 = (byte) readC();
		defaultAddress = readB(len1);

		port = readH();
		maxPlayers = readD();
		password = readS();
	}
	
	@Override
	protected void runImpl() {
		final GsConnection client = this.getConnection();

		GsAuthResponse resp = GameServerTable.registerGameServer(client, gameServerId, defaultAddress, port, maxPlayers, password);
		switch (resp) {
			case AUTHED:
				log.info("Gameserver #" + gameServerId + " is now online.");
				client.setState(ConnectionState.AUTHED);
				client.sendPacket(new SM_GS_AUTH_RESPONSE(resp));;
				sendBannedLists(client);
				break;

			default:
				client.close(new SM_GS_AUTH_RESPONSE(resp), false);
		}
	}
	
	private void sendBannedLists(GsConnection client) {
		ThreadPoolManager.getInstance().schedule(() -> {
			client.sendPacket(new SM_MAC_BAN_LIST());
			client.sendPacket(new SM_HDD_BAN_LIST());
		}, 3 * 1000);
	}
}
