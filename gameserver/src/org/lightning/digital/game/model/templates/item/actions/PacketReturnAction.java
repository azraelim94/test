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
package org.lightning.digital.game.model.templates.item.actions;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemBoostPacketType;
import org.lightning.digital.game.services.ItemBoostPacketService;

/**
 * @author WeRn
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PacketReturnAction")
public class PacketReturnAction extends AbstractItemAction {
	
	@XmlAttribute(name = "packet_type")
	protected ItemBoostPacketType type;
	
	@XmlAttribute(name = "day")
	protected int day = 1;

	@Override
	public boolean canAct(Player player, Item item, Item targetItem) {
		switch(type) {
			case PREMIUM:
				ItemBoostPacketService.getInstance().canUsagePremiumPack(player, item, day);
				break;
		}
		return true;
	}

	@Override
	public void act(final Player player, final Item item, final Item targetItem) {
		switch(type) {
			case PREMIUM:
				if (player.getInventory().decreaseByItemId(item.getItemId(), 1)) {
					ItemBoostPacketService.getInstance().usagePremiumPack(player, item, day);
				}
				break;
		}
	}
	
	public ItemBoostPacketType getBoostPacketType() {
		return type;
	}
	
	public int getDayCount() {
		return day;
	}
}