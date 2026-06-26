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

package com.lightning.digital.login.network.game.serverpackets;

import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.GsServerPacket;

/**
 * In this packet LoginServer is answering on GameServer request about valid premium disabled.
 * 
 * @author WeRn
 */
public class SM_PREMIUM_DISABLED extends GsServerPacket {

	private int accountId;
	private int currentPlayerId;

	public SM_PREMIUM_DISABLED(int accountId, int currentPlayerId) {
		this.accountId = accountId;
		this.currentPlayerId = currentPlayerId;
	}

	@Override
	protected void writeImpl(GsConnection con) {
		writeC(9);
		writeD(accountId);
		writeD(currentPlayerId);
	}
}
