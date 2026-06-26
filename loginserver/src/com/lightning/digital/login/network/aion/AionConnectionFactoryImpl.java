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

import java.io.IOException;
import java.nio.channels.SocketChannel;

import com.lightning.digital.sdk.config.FloodProtectorConfig;
import com.lightning.digital.sdk.network.AConnection;
import com.lightning.digital.sdk.network.ConnectionFactory;
import com.lightning.digital.sdk.network.Dispatcher;
import com.lightning.digital.sdk.services.FloodProtectorService;

/**
 * ConnectionFactory implementation that will be creating AionConnections
 * 
 * @author -Nemesiss-
 */
public class AionConnectionFactoryImpl implements ConnectionFactory {

	@Override
	public AConnection create(SocketChannel socket, Dispatcher dispatcher) throws IOException {
		if(FloodProtectorConfig.ENABLE_FLOOD_PROTECTION)
			if (FloodProtectorService.getInstance().tooFast(socket.socket().getInetAddress().getHostAddress()))
				return null;
		
		return new LoginConnection(socket, dispatcher);
	}
}
