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
package com.lightning.digital.login.network;

import com.lightning.digital.login.configs.NetworkConfig;
import com.lightning.digital.login.network.aion.AionConnectionFactoryImpl;
import com.lightning.digital.login.network.game.GsConnectionFactoryImpl;
import com.lightning.digital.sdk.network.NioServer;
import com.lightning.digital.sdk.network.ServerCfg;

/**
 * 
 * @author KID
 *
 */
public class NetConnector {
	
	private final static NioServer instance;

	static {
		ServerCfg aion = new ServerCfg(NetworkConfig.LOGIN_BIND_ADDRESS, NetworkConfig.LOGIN_PORT, "Aion Connections", new AionConnectionFactoryImpl());
		ServerCfg gs = new ServerCfg(NetworkConfig.GAME_BIND_ADDRESS, NetworkConfig.GAME_PORT, "Gs Connections", new GsConnectionFactoryImpl());
		instance = new NioServer(NetworkConfig.NIO_READ_THREADS, gs, aion);
	}

	public static NioServer getInstance() {
		return instance;
	}
}