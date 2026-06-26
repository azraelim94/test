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

import javax.xml.bind.annotation.XmlAttribute;

import org.lightning.digital.game.controllers.observer.ItemUseObserver;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATUPDATE_EXP;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Rolandas
 */
public class ExpExtractAction extends AbstractItemAction {

	@XmlAttribute
	protected int cost;
	@XmlAttribute(name = "percent")
	protected boolean isPercent;
	@XmlAttribute(name = "item_id")
	protected int itemId;

	@Override
	public boolean canAct(Player player, Item parentItem, Item targetItem) {
		if (player.getCommonData().getExp() == 0) {
			return false;
		}
		if (player.getInventory().isFull()) {
			return false;
		}
		return true;
	}

	@Override
	public void act(final Player player, final Item parentItem, Item targetItem) {
		PacketSendUtility.sendPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId().intValue(), parentItem.getObjectId().intValue(), parentItem.getItemTemplate().getTemplateId(), 5000, 0, 0));
		player.getController().cancelTask(TaskId.ITEM_USE);
		final ItemUseObserver observer = new ItemUseObserver() {
			public void abort() {
				player.getController().cancelTask(TaskId.ITEM_USE);
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_DECOMPOSE_ITEM_CANCELED(parentItem.getNameId()));
				PacketSendUtility.sendPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId().intValue(), parentItem.getObjectId().intValue(), parentItem.getItemTemplate().getTemplateId(), 0, 2, 0));
				player.getObserveController().removeObserver(this);
			}
		};
		player.getObserveController().attach(observer);
		player.getController().addTask(TaskId.ITEM_USE, ThreadPoolManager.getInstance().schedule(() -> {
			player.getObserveController().removeObserver(observer);
			int toDecrease = 0;
			if (isPercent) {
				toDecrease = (int) (player.getCommonData().getExpNeed() / 100) * cost;
			} else {
				toDecrease = cost;
			}
			player.getCommonData().setExp(player.getCommonData().getExp() - toDecrease);
			ItemService.addItem(player, itemId, 1);
			player.getInventory().decreaseByItemId(parentItem.getItemId(), 1);
			PacketSendUtility.sendPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId().intValue(), parentItem.getObjectId().intValue(), parentItem.getItemTemplate().getTemplateId(), 0, 1, 0));
		}, 5000));
		PacketSendUtility.sendPacket(player, new SM_STATUPDATE_EXP(player.getCommonData().getExpShown(), player.getCommonData().getExpRecoverable(), player.getCommonData().getExpNeed(), player.getCommonData().getCurrentReposteEnergy(), player.getCommonData().getMaxReposteEnergy()));

	}

}
