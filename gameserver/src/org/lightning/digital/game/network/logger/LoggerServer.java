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

import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;

import org.lightning.digital.game.configs.network.ServersConfig;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.network.factories.LoggerPacketHandlerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.network.Dispatcher;
import com.aionemu.commons.network.NioServer;

/** 
 * @author WeRn
 */
public class LoggerServer {

	private static final Logger log = LoggerFactory.getLogger(LoggerServer.class);
	private LoggerServerConnection loggerServer;
	private NioServer nioServer;
	private boolean serverShutdown = false;
	private boolean isRunning = false;

	public static final LoggerServer getInstance() {
		return SingletonHolder.instance;
	}

	public void setNioServer(NioServer nioServer) {
		this.nioServer = nioServer;
	}

	public LoggerServerConnection connect() {
		SocketChannel sc;
		for (;;) {
			loggerServer = null;
			log.info("Connecting to LoggerServer: " + ServersConfig.LOGGER_ADDRESS);
			try {
				sc = SocketChannel.open(ServersConfig.LOGGER_ADDRESS);
				sc.configureBlocking(false);
				Dispatcher d = nioServer.getReadWriteDispatcher();
				LoggerPacketHandlerFactory LoggerPacketHandlerFactory = new LoggerPacketHandlerFactory();
				loggerServer = new LoggerServerConnection(sc, d, LoggerPacketHandlerFactory.getPacketHandler());

				// register
				d.register(sc, SelectionKey.OP_READ, loggerServer);

				// initialized
				loggerServer.initialized();

				return loggerServer;
			}
			catch (Exception e) { }
			
			try {
				Thread.sleep(10 * 1000);
			}
			catch (Exception e) {
			}
		}
	}

	/**
	 * This method is called when we lost connection to ChatServer.
	 */
	public void LoggerServerDown() {
		log.warn("Connection with Logger Server lost...");

		loggerServer = null;

		if (!serverShutdown) {
			ThreadPoolManager.getInstance().schedule(() -> { connect(); }, 5000);
		}
	}
	
	public void sendPacket(LoggerServerPacket lsp) {
		if (loggerServer != null)
			System.out.println("SEND YES");
			loggerServer.sendPacket(lsp);
	}

	public boolean isRunning() {
		return isRunning;
	}

	public void setRunning(boolean isRunning) {
		this.isRunning = isRunning;
	}

	private static class SingletonHolder {

		protected static final LoggerServer instance = new LoggerServer();
	}
}
