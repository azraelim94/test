/*
 * This file is part of aion-lightning <aion-lightning.org>.
 * 
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.Collection;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author Source & xTz
 */
public class SM_SERIAL_KILLER extends AionServerPacket {

	private int type;
	private int debuffLvl;
	private Player player;
	private Collection<Player> players;

	public SM_SERIAL_KILLER(int type, int debuffLvl) {
		this.type = type;
		this.debuffLvl = debuffLvl;
	}
	
	public SM_SERIAL_KILLER(int type, Player player) {
		this.type = type;
		this.player = player;
	}

	public SM_SERIAL_KILLER(Collection<Player> players) {
		this.type = 5;
		this.players = players;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeD(type);
		writeD(0x01);
		writeD(0x01);
		switch (type) {
			case 0: //без титула
			case 1: //захватчик
			case 7: //защитник
				writeH(0x01);
				writeD(debuffLvl);
				writeD(0x00);
				break;
			case 5:
				writeH(players.size());
				for (Player player : players) {
					writeD(player.getSKInfo().getRank());
					writeD(player.getObjectId());
					writeD(0x01); // unk
					writeD(player.getAbyssRank().getRank().getId());
					writeH(player.getLevel());
					writeF(player.getX());
					writeF(player.getY());
					writeS(player.getName(), 118);
					writeD(1941); // unk
					writeD(1942); // unk
					writeD(1943); // unk
					writeD(1944); // unk
					writeH(7); // unk
				}
				break;
			case 6:
			case 9:
				writeH(0x01);// unk
				writeD(player.getSKInfo().getRank());
				writeD(player.getObjectId());
				break;
		}
	}

}