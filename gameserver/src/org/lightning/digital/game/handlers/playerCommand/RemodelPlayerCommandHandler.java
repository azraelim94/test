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
package org.lightning.digital.game.handlers.playerCommand;

import org.lightning.digital.game.engines.commands.player.GeneralPlayerCommandHandler;
import org.lightning.digital.game.engines.commands.player.PlayerCommandName;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.Gender;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemPacketService;
import org.lightning.digital.game.services.trade.PricesService;
import org.lightning.digital.game.utils.ChatUtil;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("remodel")
public class RemodelPlayerCommandHandler extends GeneralPlayerCommandHandler {
	
	private static final String SYNTAX = "Syntax: .remodel <target_item_id> <skin_item_id>";

	@Override
	public void execute(Player player, String... params) {
		try {
			/*if(player.isInInstance()) {
				TranslationService.sendMessage(player, "Нельзя использовать здесь", "Can't use here");
				return;
			}*/
			int keepItemId = 0;
			int skinItemId = 0;
			if(params[0].contains("item")) {
				keepItemId = ChatUtil.getItemId(params[0]);
				skinItemId = ChatUtil.getItemId(params[1]);
			}
			else {
				keepItemId = Integer.parseInt(params[0]);
				skinItemId = Integer.parseInt(params[1]);
			}
			
			Item keepItem = player.getInventory().getFirstItemByItemId(keepItemId);
			Item skinItem = player.getInventory().getFirstItemByItemId(skinItemId);
			if(keepItem == null) {
				TranslationService.getInstance().sendMessage(player, ChatUtil.item(keepItemId)+" не найден в инвентаре",
					ChatUtil.item(keepItemId)+" not found in inventory");
				return;
			}
			if(skinItem == null) {
				TranslationService.getInstance().sendMessage(player, ChatUtil.item(skinItemId)+" не найден в инвентаре",
					ChatUtil.item(skinItemId)+" not found in inventory");
				return;
			}
			
			// temporary added items
			if(skinItem.getItemTemplate().getExpireTime() == 0 && skinItem.getExpireTimeRemaining() != 0) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CHANGE_ITEM_SKIN_NOT_COMPATIBLE(new DescriptionId(keepItem
						  .getItemTemplate().getNameId()), new DescriptionId(skinItem.getItemSkinTemplate().getNameId())));
				return;
			}
			
			long remodelCost = PricesService.getPriceForService(1000, player.getRace());

			// Check Player Level
			if (player.getLevel() < 10) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CHANGE_ITEM_SKIN_PC_LEVEL_LIMIT);
				return;
			}
			
			if(keepItem.getItemTemplate().getUseLimits() != null && skinItem.getItemTemplate().getUseLimits() != null) {
				Gender keepItemGender = keepItem.getItemTemplate().getUseLimits().getGenderPermitted();
				Gender extractItemGender = skinItem.getItemTemplate().getUseLimits().getGenderPermitted();
				if(keepItemGender != null && extractItemGender != null) {
					if(keepItemGender != extractItemGender) {
						DescriptionId item1 = new DescriptionId(keepItem.getItemTemplate().getNameId());
						DescriptionId item2 = new DescriptionId(skinItem.getItemTemplate().getNameId());
						PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_CANT_CHANGE_SKIN_OPPOSITE_REQUIREMENT(item1, item2));
						return;
					}
				}
			}

			// Check Kinah
			if (player.getInventory().getKinah() < remodelCost) {
				PacketSendUtility.sendPacket(player,
					SM_SYSTEM_MESSAGE.STR_CHANGE_ITEM_SKIN_NOT_ENOUGH_GOLD(new DescriptionId(keepItem.getItemTemplate().getNameId())));
				return;
			}
			
			//FIXME: need to check this condition
			/*if(keepItem.getItemTemplate().getItemGroup() != skinItem.getItemSkinTemplate().getItemGroup()) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CHANGE_ITEM_SKIN_NOT_COMPATIBLE(new DescriptionId(keepItem
					.getItemTemplate().getNameId()), new DescriptionId(skinItem.getItemSkinTemplate().getNameId())));
				return;
			}*/
			
			/*ItemCategory keepCategory = keepItem.getItemTemplate().getCategory();
			ItemCategory skinCategory = skinItem.getItemSkinTemplate().getCategory();
			if(keepCategory != skinCategory && skinItem.getItemTemplate().getArmorType() != ArmorType.CLOTHES) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CHANGE_ITEM_SKIN_NOT_COMPATIBLE(new DescriptionId(keepItem
					.getItemTemplate().getNameId()), new DescriptionId(skinItem.getItemSkinTemplate().getNameId())));
				return;
			}*/
			
			if(keepItem.getItemTemplate().getItemSlot() != skinItem.getItemTemplate().getItemSlot()) {
				PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_CHANGE_ITEM_SKIN_NOT_COMPATIBLE(new DescriptionId(keepItem
					.getItemTemplate().getNameId()), new DescriptionId(skinItem.getItemSkinTemplate().getNameId())));
				return;
			}

			ItemTemplate skin = skinItem.getItemSkinTemplate();
			ItemActions actions = skin.getActions();
			if (skinItem.isSkinnedItem() && actions != null && actions.getRemodelAction() != null
				&& actions.getRemodelAction().getExtractType() == 2) {
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300482, new DescriptionId(skinItem.getItemTemplate().getNameId())));
				return;
			}
//			
//			if(CustomConfig.CMD_REMODEL_TOLL_PRICE != 0) {
//				sendConfirmWindow(player, keepItem, skinItem, skin, remodelCost);
//			}
//			else {
				// -- SUCCESS --
				// Remove Money
				player.getInventory().decreaseKinah(remodelCost);
				// Remove Item
				player.getInventory().decreaseItemCount(skinItem, 1);
				// REMODEL ITEM
				keepItem.setItemSkinTemplate(skin);
				// Transfer Dye
				keepItem.setItemColor(skinItem.getItemColor());
				// Notify Player
				ItemPacketService.updateItemAfterInfoChange(player, keepItem);
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300483, new DescriptionId(keepItem.getItemTemplate().getNameId())));
//			}
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, SYNTAX);
		}
	}
	
//	private void sendConfirmWindow(final Player player, final Item keepItem, final Item extractItem, final ItemTemplate skin, final long remodelCost) {
//		final int price = CustomConfig.CMD_REMODEL_TOLL_PRICE; 
//		String messageRU = "За изменение внешнего вида с вас будет списано "+price+" fun points. Продолжить?";
//		String messageEN = "Remodel costs "+price+" fun points. Continue?";
//		RequestResponseHandler responseHandler = new RequestResponseHandler(player) {
//			public void acceptRequest(Creature requester, Player responder) {
//				MoneyController.sendRequest(new RemodelItemRequest(player, price, keepItem, extractItem, skin, remodelCost));
//			}
//			public void denyRequest(Creature requester, Player responder) {
//				return;
//			}
//		};
//		boolean requested = player.getResponseRequester().putRequest(902247, responseHandler);
//		if (requested) {
//			if(player.getLanguage() == Language.RUSSIAN)
//				PacketSendUtility.sendPacket(player, new SM_QUESTION_WINDOW(902247, 0, 0, messageRU));
//			else
//				PacketSendUtility.sendPacket(player, new SM_QUESTION_WINDOW(902247, 0, 0, messageEN));
//			return;
//		}
//	}

}
