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
package com.lightning.digital.login.model;

import java.util.HashMap;
import java.util.Map;

import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.sdk.models.ConnectionState;

/**
 * 
 * @author WeRn
 */
public class GameServerInfo {

	private final byte id;
	private final String ip;
	private final String password;
	private int accessLevel;
	private boolean launcher;
	private byte[] defaultAddress;
	private int port;
	private GsConnection gscHandler;
	private int maxPlayers;
	private final Map<Integer, Account> accountsOnGameServer = new HashMap<Integer, Account>();

	public GameServerInfo(byte id, String ip, String password, int accessLevel, boolean launcher) {
		this.id = id;
		this.ip = ip;
		this.password = password;
		this.accessLevel = accessLevel;
		this.launcher = launcher;
	}

	public byte getId() {
		return id;
	}

	public String getPassword() {
		return password;
	}

	public String getIp() {
		return ip;
	}
	
	public int getAccessLevel() {
		return accessLevel;
	}
	
	public boolean getLauncher() {
		return launcher;
	}

	public int getPort() {
		return port;
	}

	public void setPort(int port) {
		this.port = port;
	}

	public byte[] getDefaultAddress() {
		return defaultAddress;
	}

	public void setDefaultAddress(byte[] defaultAddress) {
		this.defaultAddress = defaultAddress;
	}

	public final GsConnection getConnection() {
		return gscHandler;
	}

	public final void setConnection(GsConnection gscHandler) {
		this.gscHandler = gscHandler;
	}

	public final int getMaxPlayers() {
		return maxPlayers;
	}

	public final void setMaxPlayers(int maxPlayers) {
		this.maxPlayers = maxPlayers;
	}

	public final boolean isOnline() {
		return gscHandler != null && gscHandler.getState() == ConnectionState.AUTHED;
	}

	public final boolean isAccountOnGameServer(int accountId) {
		return accountsOnGameServer.containsKey(accountId);
	}

	public final Account removeAccountFromGameServer(int accountId) {
		return accountsOnGameServer.remove(accountId);
	}

	public final void addAccountToGameServer(Account acc) {
		accountsOnGameServer.put(acc.getId(), acc);
	}

	public final Account getAccountFromGameServer(int accountId) {
		return accountsOnGameServer.get(accountId);
	}

	public void clearAccountsOnGameServer() {
		accountsOnGameServer.clear();
	}

	public int getCurrentPlayers() {
		return accountsOnGameServer.size();
	}

	public boolean isFull() {
		return getCurrentPlayers() >= getMaxPlayers();
	}

	public byte[] getIPAddressForPlayer(String playerIp) {
		if (!isOnline()) {
			return new byte[] { 127, 0, 0, 1 };
		}
		return defaultAddress;
	}
}
