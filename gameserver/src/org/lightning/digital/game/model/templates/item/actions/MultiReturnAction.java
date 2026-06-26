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

import org.lightning.digital.game.controllers.observer.ItemUseObserver;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ReturnLocList;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ginho1
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MultiReturnAction")
public class MultiReturnAction extends AbstractItemAction {
	@XmlAttribute(name = "id")
	protected int id;

	@Override
	public boolean canAct(Player player, Item item, Item targetItem) {
	       return true;
	}

	@Override
	public void act(final Player player, final Item item, final Item targetItem) {
	
		final ItemUseObserver observer = new ItemUseObserver() {
			@Override
			public void abort() {
			       player.getController().cancelTask(TaskId.ITEM_USE);
			       player.removeItemCoolDown(item.getItemTemplate().getUseLimits().getDelayId());
			       PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402147, new DescriptionId(item.getNameId())));
			       player.getObserveController().removeObserver(this);
			}
		};
		player.getObserveController().attach(observer);
		player.getController().addTask(TaskId.ITEM_USE, ThreadPoolManager.getInstance().schedule(() -> {
			 player.getObserveController().removeObserver(observer);

			 ReturnLocList loc = DataManager.MULTIRETURN_DATA.getReturnLocListById(id).get(item.getIndexReturn());
			 if(loc != null){
				    if(loc.getAlias() != null && loc.getWorldid() > 0){
					    TeleportService2.useTeleportScroll(player, loc.getAlias().toUpperCase(), loc.getWorldid(), item.getItemId());
					    PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_USE_ITEM(new DescriptionId(item.getNameId())));
					    //player.getInventory().decreaseByObjectId(item.getObjectId(), 1);
				    }
			 }
		}, 5000));
	}
}