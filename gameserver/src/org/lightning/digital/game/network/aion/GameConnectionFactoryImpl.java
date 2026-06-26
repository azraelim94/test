/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion;

import java.io.IOException;
import java.nio.channels.SocketChannel;

import org.lightning.digital.game.configs.network.FloodConfig;
import org.lightning.digital.game.managers.FloodManager;
import org.lightning.digital.game.model.security.FloodFilter;
import org.lightning.digital.game.model.security.FloodResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.network.AConnection;
import com.aionemu.commons.network.ConnectionFactory;
import com.aionemu.commons.network.Dispatcher;

/**
 * ConnectionFactory implementation that will be creating AionConnections
 * 
 * @author WeRn
 */
public class GameConnectionFactoryImpl implements ConnectionFactory {

	private final Logger log = LoggerFactory.getLogger(GameConnectionFactoryImpl.class);
	private FloodManager floodAcceptor;

	public GameConnectionFactoryImpl() {
		if(FloodConfig.ENABLE_FLOOD_CONNECTIONS) {
			FloodFilter shortFilter = new FloodFilter(FloodConfig.FLOOD_SWARN, FloodConfig.FLOOD_SREJECT, FloodConfig.FLOOD_STICK);
			FloodFilter longFilter = new FloodFilter(FloodConfig.FLOOD_LWARN, FloodConfig.FLOOD_LREJECT, FloodConfig.FLOOD_LTICK);
			floodAcceptor = new FloodManager(FloodConfig.FLOOD_TICK, shortFilter, longFilter);
		}
	}

	@Override
	public AConnection create(SocketChannel socket, Dispatcher dispatcher) throws IOException {
		if(FloodConfig.ENABLE_FLOOD_CONNECTIONS) {
			String host = socket.socket().getInetAddress().getHostAddress();
			final FloodResult isFlooding = floodAcceptor.isFlooding(host, true);
			switch (isFlooding) {
				case REJECTED: {
					log.warn("Rejected connection from " + host);
					socket.close();
					return null;
				}
				case WARNED: {
					log.warn("Connection over warn limit from " + host);
					break;
				}
			}
		}
		return new AionConnection(socket, dispatcher);
	}
}
