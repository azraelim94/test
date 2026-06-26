/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.logger.clientPackets;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.network.logger.LoggerClientPacket;
import org.lightning.digital.game.network.logger.LoggerServer;
import org.lightning.digital.game.network.logger.serverPackets.SM_LOGGER_SERVER_AUTH;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.news.ConnectionState;
import com.aionemu.commons.utils.ExitCode;

/**
 * @author WeRn
 */
public class CM_LOGGER_SERVER_AUTH_RESPONSE extends LoggerClientPacket {

	private static final Logger log = LoggerFactory.getLogger(CM_LOGGER_SERVER_AUTH_RESPONSE.class);

	private int response;

	public CM_LOGGER_SERVER_AUTH_RESPONSE(int opcode) {
		super(opcode);
	}

	@Override
	protected void readImpl() {
		response = readC();
	}

	@Override
	protected void runImpl() {
		switch (response) {
			case 0: // Authed
				getConnection().setState(ConnectionState.AUTHED);
				LoggerServer.getInstance().setRunning(true);
				break;
			case 1: // NotAuthed
				log.error("GameServer is not authenticated at Logger Server side.");
				System.exit(ExitCode.CODE_ERROR);
				break;
			case 2: // AlreadyRegistered
				log.info("GameServer is already registered at Logger Server side! trying again...");
				ThreadPoolManager.getInstance().schedule(() -> { CM_LOGGER_SERVER_AUTH_RESPONSE.this.getConnection().sendPacket(new SM_LOGGER_SERVER_AUTH()); }, 10000);
				break;
		}
	}
}
