/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.templates.item.actions;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.world.models.InstanceType;

/**
 * @author WeRn
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CustomEventAction")
public class CustomEventAction extends AbstractItemAction {
	
	@XmlAttribute(name = "event_id")
	private int eventId;

	@Override
	public boolean canAct(Player player, Item parentItem, Item targetItem) {
		if (InstanceType.isInEventInstance(player)) {
			return WorldActionService.getInstance().canActionItems(player, parentItem, eventId);
		}
		return false;
	}

	@Override
	public void act(Player player, Item item, Item targetItem) {
		WorldActionService.getInstance().actionItems(player, item, eventId);
	}
}
