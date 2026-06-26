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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.network.packet.BaseClientPacket;

/**
 * @author WeRn 
 */
public abstract class LoggerClientPacket extends BaseClientPacket<LoggerServerConnection> implements Cloneable {

	private static final Logger log = LoggerFactory.getLogger(LoggerClientPacket.class);

	protected LoggerClientPacket(int opcode) {
		super(opcode);
	}

	@Override
	public final void run() {
		try {
			runImpl();
		}
		catch (Throwable e) {
			log.warn("error handling logger server (" + getConnection().getIP() + ") message " + this, e);
		}
	}

	/**
	 * Send new LsServerPacket to connection that is owner of this packet. This method is equivalent to:
	 * getConnection().sendPacket(msg);
	 */
	protected void sendPacket(LoggerServerPacket msg) {
		getConnection().sendPacket(msg);
	}

	public LoggerClientPacket clonePacket() {
		try {
			return (LoggerClientPacket) super.clone();
		}
		catch (CloneNotSupportedException e) {
			return null;
		}
	}
}
