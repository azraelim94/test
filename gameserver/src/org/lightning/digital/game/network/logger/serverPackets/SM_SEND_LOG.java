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
package org.lightning.digital.game.network.logger.serverPackets;

import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.network.logger.LoggerServerConnection;
import org.lightning.digital.game.network.logger.LoggerServerPacket;

/**
 * @author WeRn
 */
public class SM_SEND_LOG extends LoggerServerPacket {
	
	private String text;
	private LoggerType type;
	private int log;

	public SM_SEND_LOG(String text, LoggerType type, int log) {
		super(0x01);
		this.text = text;
		this.type = type;
		this.log = log;
	}

	@Override
	protected void writeImpl(LoggerServerConnection con) {
		writeC(NetworkConfig.GAMESERVER_ID);
		writeC(type.getId());
		writeC(log);
		writeS(text);
	}
}
