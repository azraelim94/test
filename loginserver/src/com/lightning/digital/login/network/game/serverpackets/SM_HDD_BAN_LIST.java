/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.lightning.digital.login.network.game.serverpackets;

import java.sql.Timestamp;
import java.util.Map;
import java.util.Map.Entry;

import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.GsServerPacket;
import com.lightning.digital.login.services.HddBanService;


/**
 * @author WeRn
 *
 */
public class SM_HDD_BAN_LIST extends GsServerPacket {

	private Map<String, Timestamp> bannedList;
	
	public SM_HDD_BAN_LIST() {
		this.bannedList = HddBanService.getInstance().getMap();
	}
	
	@Override
	protected void writeImpl(GsConnection con) {
		writeC(15);
		writeD(bannedList.size());
		
		for(Entry<String, Timestamp> e : bannedList.entrySet()) {
			writeS(e.getKey());
			writeQ(e.getValue().getTime());
		}
	}

}
