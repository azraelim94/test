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

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.ArrayDeque;
import java.util.Deque;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.network.logger.serverPackets.SM_LOGGER_SERVER_AUTH;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.network.AConnection;
import com.aionemu.commons.network.Dispatcher;
import com.aionemu.commons.news.ConnectionState;

/**
 * @author WeRn
 */
public class LoggerServerConnection extends AConnection {

	private static final Logger log = LoggerFactory.getLogger(LoggerServerConnection.class);
	private final Deque<LoggerServerPacket> sendMsgQueue = new ArrayDeque<LoggerServerPacket>();
	private ConnectionState state;
	private LoggerServer loggerServer;
	private LoggerPacketHandler LoggerServerPacketHandler;

	public LoggerServerConnection(SocketChannel sc, Dispatcher d, LoggerPacketHandler LoggerServerPacketHandler) throws IOException {
		super(sc, d, 8192 * 2, 8192 * 2);
		this.loggerServer = LoggerServer.getInstance();
		this.LoggerServerPacketHandler = LoggerServerPacketHandler;
		this.state = ConnectionState.CONNECTED;
		log.info("Connected to Logger Server!");
	}

	@Override
	protected void initialized() {
		this.sendPacket(new SM_LOGGER_SERVER_AUTH());
	}

	@Override
	public boolean processData(ByteBuffer data) {
		LoggerClientPacket pck = LoggerServerPacketHandler.handle(data, this);
		if (pck != null && pck.read())
			ThreadPoolManager.getInstance().executePacket(pck);
		return true;
	}

	@Override
	protected final boolean writeData(ByteBuffer data) {
		synchronized (guard) {
			LoggerServerPacket packet = sendMsgQueue.pollFirst();
			if (packet == null)
				return false;

			packet.write(this, data);
			return true;
		}
	}

	@Override
	protected final long getDisconnectionDelay() {
		return 0;
	}

	@Override
	protected final void onDisconnect() {
		loggerServer.LoggerServerDown();
	}

	@Override
	protected final void onServerClose() {
		close(true);
	}

	public final void sendPacket(LoggerServerPacket bp) {
		synchronized (guard) {
			if (isWriteDisabled())
				return;

			sendMsgQueue.addLast(bp);
			enableWriteInterest();
		}
	}
	public final void close(LoggerServerPacket closePacket, boolean forced) {
		synchronized (guard) {
			if (isWriteDisabled())
				return;

			log.info("sending packet: " + closePacket + " and closing connection after that.");

			pendingClose = true;
			isForcedClosing = forced;
			sendMsgQueue.clear();
			sendMsgQueue.addLast(closePacket);
			enableWriteInterest();
		}
	}

	public ConnectionState getState() {
		return state;
	}

	public void setState(ConnectionState state) {
		this.state = state;
	}

	@Override
	public String toString() {
		return "Logger Server: " + getIP();
	}
}
