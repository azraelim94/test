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
import org.lightning.digital.game.model.templates.item.Stigma;
import org.lightning.digital.game.network.aion.iteminfo.ItemInfoBlob.ItemBlobType;

/**
 * This blob contains stigma info.
 * 
 * @author -Nemesiss-
 * @modified Rolandas
 */
public class StigmaInfoBlobEntry extends ItemBlobEntry {

	StigmaInfoBlobEntry() {
		super(ItemBlobType.STIGMA_INFO);
	}

	@Override
	public void writeThisBlob(ByteBuffer buf) {
		Item item = ownerItem;
		Stigma stigma = item.getItemTemplate().getStigma();

		writeD(buf, stigma.getSkills(item.getEnchantLevel()).get(0).getSkillId());		// skill id 1
		if (stigma.getSkills(item.getEnchantLevel()).size() >= 2)
			writeD(buf, stigma.getSkills(item.getEnchantLevel()).get(1).getSkillId());	// skill id 2
		else
			writeD(buf, 0);

		writeD(buf, 0); // Shard count in 4.7

		skip(buf, 192);
		writeH(buf, 0x1);	// unk
		writeH(buf, 0);
		skip(buf, 96);
		writeH(buf, 0);		// unk
	}

	@Override
	public int getSize() {
		return 8 + 4 + 192 + 4 + 96 + 2;
	}
}
