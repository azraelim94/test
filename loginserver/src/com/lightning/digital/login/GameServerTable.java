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
package com.lightning.digital.login;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.database.DatabaseLoader;
import com.lightning.digital.login.database.dao.GameServersDAO;
import com.lightning.digital.login.model.Account;
import com.lightning.digital.login.model.GameServerInfo;
import com.lightning.digital.login.network.game.GsAuthResponse;
import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.serverpackets.SM_REQUEST_KICK_ACCOUNT;
import com.lightning.digital.sdk.utils.NetworkUtils;

/**
 * GameServerTable contains list of GameServers registered on this LoginServer. GameServer may by online or down.
 * 
 * @author -Nemesiss-
 */
public class GameServerTable {

	private static final Logger log = LoggerFactory.getLogger(GameServerTable.class);
	private static Map<Byte, GameServerInfo> gameservers;

	public static Collection<GameServerInfo> getGameServers() {
		return Collections.unmodifiableCollection(gameservers.values());
	}

	public static void load() {
		gameservers = getDAO().getAllGameServers();
		log.info("GameServerTable loaded " + gameservers.size() + " registered GameServers.");
	}

	public static GsAuthResponse registerGameServer(GsConnection gsConnection, byte requestedId, byte[] defaultAddress, int port, int maxPlayers, String password) {
		GameServerInfo gsi = gameservers.get(requestedId);

		/**
		 * This id is not Registered at LoginServer.
		 */
		if (gsi == null) {
			log.info(gsConnection + " requestedID=" + requestedId + " not aviable!");
			return GsAuthResponse.NOT_AUTHED;
		}

		/**
		 * Check if this GameServer is not already registered.
		 */
		if (gsi.getConnection() != null)
			return GsAuthResponse.ALREADY_REGISTERED;

		/**
		 * Check if password and ip are ok.
		 */
		if (!gsi.getPassword().equals(password) || !NetworkUtils.checkIPMatching(gsi.getIp(), gsConnection.getIP())) {
			
			log.info(gsi.getPassword() + " "+password);
			log.info(gsConnection + " wrong ip or password!");
			return GsAuthResponse.NOT_AUTHED;
		}

		gsi.setDefaultAddress(defaultAddress);
		gsi.setPort(port);
		gsi.setMaxPlayers(maxPlayers);
		gsi.setConnection(gsConnection);

		gsConnection.setGameServerInfo(gsi);
		return GsAuthResponse.AUTHED;
	}

	public static GameServerInfo getGameServerInfo(byte gameServerId) {
		return gameservers.get(gameServerId);
	}

	public static boolean isAccountOnAnyGameServer(Account acc) {
		for (GameServerInfo gsi : getGameServers()) {
			if (gsi.isAccountOnGameServer(acc.getId())) {
				return true;
			}
		}
		return false;
	}

	public static void kickAccountFromGameServer(Account account) {
		for (GameServerInfo gsi : getGameServers()) {
			if (gsi.isAccountOnGameServer(account.getId())) {
				gsi.getConnection().sendPacket(new SM_REQUEST_KICK_ACCOUNT(account.getId()));
				break;
			}
		}
	}

	private static GameServersDAO getDAO() {
		return DatabaseLoader.get(GameServersDAO.class);
	}
	
	public static void pong(byte serverId, int pid) {
		for (GameServerInfo gsi : getGameServers()) {
			if (gsi.getId() == serverId) {
				gsi.getConnection().pong(pid);
				break;
			}
		}
	}
}
