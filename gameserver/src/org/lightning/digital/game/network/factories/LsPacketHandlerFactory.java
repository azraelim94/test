/*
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
package org.lightning.digital.game.network.factories;

import org.lightning.digital.game.network.login.LsClientPacket;
import org.lightning.digital.game.network.login.LsPacketHandler;
import org.lightning.digital.game.network.login.LoginServerConnection.State;
import org.lightning.digital.game.network.login.clientpackets.CM_ACCOUNT_RECONNECT_KEY;
import org.lightning.digital.game.network.login.clientpackets.CM_ACOUNT_AUTH_RESPONSE;
import org.lightning.digital.game.network.login.clientpackets.CM_BAN_LIST;
import org.lightning.digital.game.network.login.clientpackets.CM_GS_AUTH_RESPONSE;
import org.lightning.digital.game.network.login.clientpackets.CM_GS_CHARACTER_RESPONSE;
import org.lightning.digital.game.network.login.clientpackets.CM_HDD_BAN_LIST;
import org.lightning.digital.game.network.login.clientpackets.CM_IP_BAN_LIST;
import org.lightning.digital.game.network.login.clientpackets.CM_LS_CONTROL_RESPONSE;
import org.lightning.digital.game.network.login.clientpackets.CM_LS_PING;
import org.lightning.digital.game.network.login.clientpackets.CM_MAC_BAN_LIST;
import org.lightning.digital.game.network.login.clientpackets.CM_PREMIUM_DISABLED;
import org.lightning.digital.game.network.login.clientpackets.CM_REQUEST_KICK_ACCOUNT;

/**
 * @author Luno
 */
public class LsPacketHandlerFactory {

	private LsPacketHandler handler = new LsPacketHandler();

	public static final LsPacketHandlerFactory getInstance() {
		return SingletonHolder.instance;
	}

	/**
	 * @param loginServer
	 */
	private LsPacketHandlerFactory() {
		addPacket(new CM_ACCOUNT_RECONNECT_KEY(0x03), State.AUTHED);
		addPacket(new CM_ACOUNT_AUTH_RESPONSE(0x01), State.AUTHED);
		addPacket(new CM_GS_AUTH_RESPONSE(0x00), State.CONNECTED);
		addPacket(new CM_REQUEST_KICK_ACCOUNT(0x02), State.AUTHED);
		addPacket(new CM_LS_CONTROL_RESPONSE(0x04), State.AUTHED);
		addPacket(new CM_GS_CHARACTER_RESPONSE(0x08), State.AUTHED);
		addPacket(new CM_PREMIUM_DISABLED(9), State.AUTHED);
		addPacket(new CM_LS_PING(11), State.AUTHED);
		
		addPacket(new CM_BAN_LIST(14), State.AUTHED);
		addPacket(new CM_HDD_BAN_LIST(15), State.AUTHED);
		addPacket(new CM_MAC_BAN_LIST(16), State.AUTHED);
		addPacket(new CM_IP_BAN_LIST(17), State.AUTHED);
	}

	private void addPacket(LsClientPacket prototype, State... states) {
		handler.addPacketPrototype(prototype, states);
	}

	public LsPacketHandler getPacketHandler() {
		return handler;
	}

	private static class SingletonHolder {

		protected static final LsPacketHandlerFactory instance = new LsPacketHandlerFactory();
	}
}
