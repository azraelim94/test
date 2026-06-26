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
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.controllers.observer.ItemUseObserver;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.item.actions.TuningAction;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_INVENTORY_UPDATE_ITEM;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.aionemu.commons.utils.Rnd;

/**
 *
 * @author xTz
 */
public class CM_TUNE extends AionClientPacket {

	private int itemObjectId, tuningScrollId;
	private Item item;

	public CM_TUNE(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		itemObjectId = readD();
		tuningScrollId = readD();
	}

	@Override
	protected void runImpl() {
		final Player player = getConnection().getActivePlayer();
		if (player == null) {
			return;
		}
		Storage inventory = player.getInventory();
		item = inventory.getItemByObjId(itemObjectId);
		if (item == null) {
			item = player.getEquipment().getEquippedItemByObjId(itemObjectId);
		}
		if (item == null) {
			return;
		}
		if (tuningScrollId != 0) {
			// TODO: scroll should allow to preview the final item, if player decides not to update, random count should be decreased anyway
			// (according to tooltips of scroll 166200011. What does mean "consume" the item? Should it be destroyed?
			final Item tuningItem = inventory.getItemByObjId(tuningScrollId);
			if (tuningItem == null) {
				return;
			}
			TuningAction action = tuningItem.getItemSkinTemplate().getActions().getTuningAction();
			if (action != null && action.canAct(player, tuningItem, item)) {
				action.act(player, tuningItem, item);
			}
			return;
		}

		final int itemId = item.getItemId();
		final ItemTemplate template = item.getItemTemplate();

		if (!template.canTune() || item.getRandomCount() >= 0) {
			return;
		}

		final int nameId = template.getNameId();
		PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(),
				item.getObjectId(),itemId, 5000, 9, 0), true);
		final ItemUseObserver observer = new ItemUseObserver() {
			@Override
			public void abort() {
				player.getController().cancelTask(TaskId.ITEM_USE);
				player.removeItemCoolDown(template.getUseLimits().getDelayId());
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_ITEM_CANCELED(new DescriptionId(nameId)));
				PacketSendUtility.broadcastPacket(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(),
						itemObjectId, itemId, 0, 11, 0), true);
				player.getObserveController().removeObserver(this);
			}

		};
		player.getObserveController().attach(observer);
		player.getController().addTask(TaskId.ITEM_USE, ThreadPoolManager.getInstance().schedule(() -> {
			player.getObserveController().removeObserver(observer);
			PacketSendUtility.broadcastPacket(player,
					new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), itemObjectId, itemId, 0, 10, 0), true);

			item.setOptionalSocket(Rnd.get(0, item.getItemTemplate().getOptionSlotBonus()));
			item.setRndBonus();
			item.setEnchantBonus(Rnd.get(0, item.getItemTemplate().getMaxEnchantBonus()));
			// not tuned have count = -1
			item.setRandomCount(item.getRandomCount() + 1);
			if (item.getRandomCount() == 0 && item.getItemTemplate().getRandomBonusCount() > 0)
				item.setRandomCount(item.getRandomCount() + 1);
			item.setPersistentState(PersistentState.UPDATE_REQUIRED);
			player.getInventory().setPersistentState(PersistentState.UPDATE_REQUIRED);
			PacketSendUtility.sendPacket(player, new SM_INVENTORY_UPDATE_ITEM(player, item));
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401626, new DescriptionId(nameId)));
		}, 5000));

	}

}
