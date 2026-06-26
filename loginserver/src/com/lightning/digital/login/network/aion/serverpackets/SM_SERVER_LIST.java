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
package com.lightning.digital.login.network.aion.serverpackets;

import java.util.Collection;
import java.util.Map;

import com.lightning.digital.login.GameServerTable;
import com.lightning.digital.login.controller.AccountController;
import com.lightning.digital.login.model.GameServerInfo;
import com.lightning.digital.login.network.aion.AionServerPacket;
import com.lightning.digital.login.network.aion.LoginConnection;

/**
 * @author -Nemesiss-
 */
public class SM_SERVER_LIST extends AionServerPacket {

	public SM_SERVER_LIST() {
		super(0x04);
	}

	@Override
	protected void writeImpl(LoginConnection con) {
		Collection<GameServerInfo> servers = GameServerTable.getGameServers();
		Map<Integer, Integer> charactersCountOnServer = null;

		int accountId = con.getAccount().getId();
		int maxId = 0;

		charactersCountOnServer = AccountController.getInstance().getGSCharacterCountsFor(accountId);

		writeC(servers.size());// servers
		writeC(con.getAccount().getLastServer());// last server
		for (GameServerInfo gsi : servers) {
			if (gsi.getId() > maxId)
				maxId = gsi.getId();

			writeC(gsi.getId());// server id
			writeB(gsi.getIPAddressForPlayer(con.getIP())); // server IP
			writeD(gsi.getPort());// port
			writeC(0x00); // age limit
			writeC(0x01);// pvp=1
			writeH(gsi.getCurrentPlayers());// currentPlayers
			writeH(gsi.getMaxPlayers());// maxPlayers
			writeC(gsi.isOnline() ? 1 : 0);// ServerStatus, up=1
			writeC(1);// bits);
			writeD(0);// server.brackets ? 0x01 : 0x00);
		}
		writeH(++maxId);
		writeC(0x01);

		for (int i = 1; i < maxId; i++) {
			if (charactersCountOnServer.containsKey(i))
				writeC(charactersCountOnServer.get(i));
			else
				writeC(0);
		}
		writeB(new byte[14]);
	}

}
