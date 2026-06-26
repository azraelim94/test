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
package org.lightning.digital.game.network.aion.iteminfo;

import java.nio.ByteBuffer;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.items.ItemSlot;
import org.lightning.digital.game.network.aion.iteminfo.ItemInfoBlob.ItemBlobType;

/**
 * @author Rolandas
 */
public class PlumeInfoBlobEntry extends ItemBlobEntry {

	PlumeInfoBlobEntry() {
		super(ItemBlobType.PLUME_INFO);
	}

	@Override
	public void writeThisBlob(ByteBuffer buf) {
		Item item = ownerItem;

		writeQ(buf, ItemSlot.getSlotFor(item.getItemTemplate().getItemSlot()).getSlotIdMask());
		writeQ(buf, 0x100000); // secondary slot ?
		writeD(buf, 0); // unks
		writeD(buf, 0);
		writeD(buf, 0);
		writeD(buf, 0);
	}

	public int getSize() {
		return 32;
	}

}
