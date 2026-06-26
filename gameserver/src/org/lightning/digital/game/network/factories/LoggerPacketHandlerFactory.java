/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.factories;

import org.lightning.digital.game.network.logger.LoggerClientPacket;
import org.lightning.digital.game.network.logger.LoggerPacketHandler;
import org.lightning.digital.game.network.logger.clientPackets.CM_LOGGER_SERVER_AUTH_RESPONSE;

import com.aionemu.commons.news.ConnectionState;

/**
 * @author WeRn
 */
public class LoggerPacketHandlerFactory {

	private LoggerPacketHandler handler = new LoggerPacketHandler();

	public LoggerPacketHandlerFactory() {
		addPacket(new CM_LOGGER_SERVER_AUTH_RESPONSE(0x00), ConnectionState.CONNECTED);
	}

	private void addPacket(LoggerClientPacket prototype, ConnectionState... states) {
		getPacketHandler().addPacketPrototype(prototype, states);
	}

	public LoggerPacketHandler getPacketHandler() {
		return handler;
	}
}
