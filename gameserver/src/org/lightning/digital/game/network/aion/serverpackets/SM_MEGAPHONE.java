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

import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author Artur
 */
public class SM_MEGAPHONE extends AionServerPacket {

	private String senderName;
	private String message;
	private int itemId;

	public SM_MEGAPHONE(String senderName, String message, int itemId) {
		this.senderName = senderName;
		this.message = message; 
		this.itemId = itemId;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeS(senderName);
		writeS(message);
		writeD(itemId);
	}
}
