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
package org.lightning.digital.game.network.login.serverpackets;

import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.configs.network.ServersConfig;
import org.lightning.digital.game.network.login.LoginServerConnection;
import org.lightning.digital.game.network.login.LsServerPacket;

/**
 * This is authentication packet that gs will send to login server for registration.
 * 
 * @author -Nemesiss-
 */
public class SM_GS_AUTH extends LsServerPacket {
	
	public SM_GS_AUTH() {
		super(0x00);
	}
	
	@Override
	protected void writeImpl(LoginServerConnection con) {
	    writeC(NetworkConfig.GAMESERVER_ID);
	    writeC(NetworkConfig.CONNECTIONS_IP_ADDRESS.getAddress().length);
	    writeB(NetworkConfig.CONNECTIONS_IP_ADDRESS.getAddress());
	    writeH(NetworkConfig.GAME_PORT);
	    writeD(NetworkConfig.MAX_ONLINE_PLAYERS);
	    writeS(ServersConfig.LOGIN_PASSWORD);
	}
}
