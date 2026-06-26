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
package org.lightning.digital.game.network.logger;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.ConnectionState;


/**
 * @author WeRn
 */
public class LoggerPacketHandler {

	private static final Logger log = LoggerFactory.getLogger(LoggerPacketHandler.class);
	private Map<ConnectionState, Map<Integer, LoggerClientPacket>> packetPrototypes = new HashMap<>();
 
	/**
	 * Reads one packet from given ByteBuffer
	 */
	public LoggerClientPacket handle(ByteBuffer data, LoggerServerConnection client) {
		ConnectionState state = client.getState();
		int id = data.get() & 0xff;

		return getPacket(state, id, data, client);
	}

	public void addPacketPrototype(LoggerClientPacket packetPrototype, ConnectionState... states) {
		for (ConnectionState state : states) {
			Map<Integer, LoggerClientPacket> pm = packetPrototypes.get(state);
			if (pm == null) {
				pm = new HashMap<Integer, LoggerClientPacket>();
				packetPrototypes.put(state, pm);
			}
			pm.put(packetPrototype.getOpcode(), packetPrototype);
		}
	}

	private LoggerClientPacket getPacket(ConnectionState state, int id, ByteBuffer buf, LoggerServerConnection con) {
		LoggerClientPacket prototype = null;

		Map<Integer, LoggerClientPacket> pm = packetPrototypes.get(state);
		if (pm != null) {
			prototype = pm.get(id);
		}

		if (prototype == null) {
			unknownPacket(state, id);
			return null;
		}

		LoggerClientPacket res = prototype.clonePacket();
		res.setBuffer(buf);
		res.setConnection(con);

		return res;
	}

	private void unknownPacket(ConnectionState state, int id) {
		log.warn(String.format("Unknown packet recived from Logger Server: 0x%02X state=%s", id, state.toString()));
	}
}
