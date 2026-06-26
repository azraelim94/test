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

import java.sql.Timestamp;
import java.util.Map;
import java.util.Map.Entry;

import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.GsServerPacket;
import com.lightning.digital.login.services.AccountBanService;

/**
 * 
 * @author WeRn
 */
public class SM_BAN_LIST extends GsServerPacket {

	private Map<Integer, Timestamp> bannedList;
	
	public SM_BAN_LIST() {
		this.bannedList = AccountBanService.getInstance().getMap();
	}
	
	@Override
	protected void writeImpl(GsConnection con) {
		writeC(14);
		writeD(bannedList.size());
		
		for(Entry<Integer, Timestamp> e : bannedList.entrySet()) {
			writeD(e.getKey());
			writeQ(e.getValue().getTime());
		}
	}
}
