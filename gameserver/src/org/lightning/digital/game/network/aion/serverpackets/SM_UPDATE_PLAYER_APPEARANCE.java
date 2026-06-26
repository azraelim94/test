/*
 * This file is part of aion-unique <www.aion-unique.com>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.List;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.items.GodStone;
import org.lightning.digital.game.model.items.ItemSlot;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.item.enums.ItemGroup;
import org.lightning.digital.game.model.templates.item.enums.ItemSubType;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author Avol modified by ATracer
 */
public class SM_UPDATE_PLAYER_APPEARANCE extends AionServerPacket {
	/**
	 * First case, normal usage
	 */
	public int playerId;
	public int size;
	public List<Item> items;
	/**
	 * Second case, .preview itemId
	 */
	private ItemTemplate previewItemTemplate;
	/**
	 * Third case, .preview itemId itemGroup
	 */
	private int itemId;
	private String previewItemGroup;

	public SM_UPDATE_PLAYER_APPEARANCE(int playerId, List<Item> items) {
		this.playerId = playerId;
		this.items = items;
		this.size = items.size();
	}
	
	public SM_UPDATE_PLAYER_APPEARANCE(int playerId, ItemTemplate preview) {
		this.playerId = playerId;
		this.previewItemTemplate = preview;
	}
	
	public SM_UPDATE_PLAYER_APPEARANCE(int playerId, int itemId, String itemGroup) {
		this.playerId = playerId;
		this.itemId = itemId;
		this.previewItemGroup = itemGroup;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeD(playerId);

		if(this.items != null) {
			int mask = 0;
			for (Item item : items) {
				if (item.getItemTemplate().isTwoHandWeapon()) {
					ItemSlot[] slots = ItemSlot.getSlotsFor(item.getEquipmentSlot());
					if (slots.length > 0) {
						mask |= slots[0].getSlotIdMask();
					}
				}
				else {
					mask |= item.getEquipmentSlot();
				}
			}

			writeD(mask); // Wrong !!! It's item count, but doesn't work

			for (Item item : items) {
				writeD(item.getItemSkinTemplate().getTemplateId());
				GodStone godStone = item.getGodStone();
				writeD(godStone != null ? godStone.getItemId() : 0);
				writeD(item.getItemColor());
				writeH(item.getItemEnchantParam());
				writeH(0); // 4.7
			}
		}
		else if(this.previewItemTemplate != null) {
			int mask = 0;
			if (previewItemTemplate.isTwoHandWeapon()) {
				ItemSlot[] slots = ItemSlot.getSlotsFor(previewItemTemplate
						.getItemSlot());
				if (slots.length > 0) {
					mask |= slots[0].getSlotIdMask();
				}
			} else {
				mask |= previewItemTemplate.getItemSlot();
			}

			writeD(mask); // Wrong !!! It's item count, but doesn't work
			writeD(previewItemTemplate.getTemplateId());
			writeD(0);
			writeD(0);
			writeH(0);
			writeH(0); // 4.7
		}
		else if(this.previewItemGroup != null) {
			int mask = 0;
			ItemGroup group = ItemGroup.valueOf(previewItemGroup);
			if (group.getItemSubType() == ItemSubType.TWO_HAND) {
				ItemSlot[] slots = ItemSlot.getSlotsFor(group.getSlots());
				if (slots.length > 0) {
					mask |= slots[0].getSlotIdMask();
				}
			} else {
				mask |= group.getSlots();
			}

			writeD(mask); // Wrong !!! It's item count, but doesn't work
			writeD(itemId);
			writeD(0);
			writeD(0);
			writeH(0);
			writeH(0); // 4.7
		}
	}
}
