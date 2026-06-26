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
package org.lightning.digital.game.model.items;

import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.controllers.observer.ObserverType;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.ItemStoneListDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.item.bonuses.StatBonusType;
import org.lightning.digital.game.network.aion.serverpackets.SM_INVENTORY_UPDATE_ITEM;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 *
 * @author xTz
 */
public class IdianStone extends ItemStone {

	private ActionObserver actionListener;
	private int polishCharge;
	private final int polishSetId;
	private final int polishNumber;
	private final Item item;
	private final ItemTemplate template;
	private final int burnDefend;
	private final int burnAttack;
	private final RandomBonusEffect rndBonusEffect;

	public IdianStone(int itemId, PersistentState persistentState, Item item, int polishNumber, int polishCharge) {
		super(item.getObjectId(), itemId, 0, persistentState);
		this.item = item;
		burnDefend = item.getItemTemplate().getIdianAction().getBurnDefend();
		burnAttack = item.getItemTemplate().getIdianAction().getBurnAttack();
		this.polishCharge = polishCharge;
		this.template = DataManager.ITEM_DATA.getItemTemplate(itemId);
		this.polishNumber = polishNumber;
		polishSetId = template.getActions().getPolishAction().getPolishSetId();
		rndBonusEffect = new RandomBonusEffect(StatBonusType.POLISH, polishSetId, polishNumber);
	}

	public void onEquip(final Player player, long slot) {
		if (polishCharge > 0) {
			actionListener = new ActionObserver(ObserverType.ALL) {
				@Override
				public void attacked(Creature creature) {
					decreasePolishCharge(player, true);
				}

				@Override
				public void attack(Creature creature) {
					decreasePolishCharge(player, false);
				}

			};
			player.getObserveController().addObserver(actionListener);
			if ((slot & ItemSlot.MAIN_HAND.getSlotIdMask()) != 0)
				rndBonusEffect.applyEffect(player);
		}
	}
	
	private synchronized void decreasePolishCharge(Player player, boolean isAttacked) {
		decreasePolishCharge(player, isAttacked, 0);
	}
	
	public synchronized void decreasePolishCharge(Player player, int skillValue) {
		decreasePolishCharge(player, false, skillValue);
	}

	private synchronized void decreasePolishCharge(Player player, boolean isAttacked, int skillValue) {
		int result = 0;
		if (polishCharge <= 0) {
			return;
		}
		if (skillValue == 0)
		result = isAttacked ? burnDefend : burnAttack;
		else
			result = skillValue;
		if (polishCharge - result < 0) {
			polishCharge = 0;
		}
		else {
			polishCharge -= result;
		}
		if (polishCharge == 0) {
			onUnEquip(player);
			PacketSendUtility.sendPacket(player, new SM_INVENTORY_UPDATE_ITEM(player, item));
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1401652, new DescriptionId(item.getNameId())));
			item.setIdianStone(null);
			setPersistentState(PersistentState.DELETED);
			MySQLDataBaseLoader.get(ItemStoneListDAO.class).storeIdianStones(this);
		}
	}

	public int getPolishNumber() {
		return polishNumber;
	}

	public int getPolishSetId() {
		return polishSetId;
	}

	public int getPolishCharge() {
		return polishCharge;
	}

	public void onUnEquip(Player player) {
		if (actionListener != null) {
			rndBonusEffect.endEffect(player);
			player.getObserveController().removeObserver(actionListener);
			actionListener = null;
		}
	}

}
