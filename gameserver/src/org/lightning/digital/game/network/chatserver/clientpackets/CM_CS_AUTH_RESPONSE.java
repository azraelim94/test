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
package org.lightning.digital.game.network.chatserver.clientpackets;

import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.network.chatserver.ChatServerConnection.State;
import org.lightning.digital.game.network.chatserver.CsClientPacket;
import org.lightning.digital.game.network.chatserver.serverpackets.SM_CS_AUTH;
import org.lightning.digital.game.services.ChatService;

import com.aionemu.commons.utils.ExitCode;

/**
 * @author WeRn
 */
public class CM_CS_AUTH_RESPONSE extends CsClientPacket {

	private int response;
	private byte[] ip;
	private int port;

	public CM_CS_AUTH_RESPONSE(int opcode) {
		super(opcode);
	}

	@Override
	protected void readImpl() {
		response = readC();
		ip = readB(4);
		port = readH();
	}

	@Override
	protected void runImpl() {
		switch (response) {
			case 0: // Authed
				LoggerManager.info("GameServer authed successfully IP : " + (ip[0] & 0xFF) + "." + (ip[1] & 0xFF) + "." + (ip[2] & 0xFF) + "." + (ip[3] & 0xFF) + " Port: " + port, LoggerType.CLIENT_PACKET);
				getConnection().setState(State.AUTHED);
				ChatService.setIp(ip);
				ChatService.setPort(port);
				break;
			case 1: // NotAuthed
				LoggerManager.error("GameServer is not authenticated at ChatServer side", LoggerType.CLIENT_PACKET);
				System.exit(ExitCode.CODE_ERROR);
				break;
			case 2: // AlreadyRegistered
				LoggerManager.info("GameServer is already registered at ChatServer side! trying again...", LoggerType.CLIENT_PACKET);
				ThreadPoolManager.getInstance().schedule(() -> {
					CM_CS_AUTH_RESPONSE.this.getConnection().sendPacket(new SM_CS_AUTH());
				}, 10000);
				break;
		}
	}
}
