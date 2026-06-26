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

import org.lightning.digital.game.model.templates.item.ResultedItem;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 *
 * @author xTz
 */
public class SM_SECONDARY_SHOW_DECOMPOSABLE extends AionServerPacket {

	private Collection<ResultedItem> itemsCollections;
	private int objectId;
	public SM_SECONDARY_SHOW_DECOMPOSABLE(int objectId, Collection<ResultedItem> itemsCollections) {
		this.itemsCollections = itemsCollections;
		this.objectId = objectId;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeD(objectId);
		writeD(0);
		writeC(itemsCollections.size());
		int index = 0;
		for (ResultedItem item : itemsCollections) {
			writeC(index);
			writeD(item.getItemId());
			writeD(item.getCount());
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(1);
			index ++;
		}
	}

}
