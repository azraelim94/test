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
package org.lightning.digital.game.services;

import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.model.gameobjects.player.QuestStateList;
import org.lightning.digital.game.model.gameobjects.player.RequestResponseHandler;
import org.lightning.digital.game.model.items.storage.StorageType;
import org.lightning.digital.game.model.templates.WarehouseExpandTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUESTION_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.network.aion.serverpackets.SM_WAREHOUSE_INFO;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Simple
 * @rework Luzien
 */
public class WarehouseService {

   private static final Logger log = LoggerFactory.getLogger(WarehouseService.class);
   private static final int MIN_EXPAND = 0;
   private static final int MAX_EXPAND = 11;

   /**
    * Shows Question window and expands on positive response
    *
    * @param player
    * @param npc
    */
   public static void expandWarehouse(final Player player, Npc npc) {
	  final WarehouseExpandTemplate expandTemplate = DataManager.WAREHOUSEEXPANDER_DATA
			  .getWarehouseExpandListTemplate(npc.getNpcId());

	  if (expandTemplate == null) {
		 log.error("Warehouse Expand Template could not be found for Npc ID: " + npc.getObjectTemplate().getTemplateId());
		 return;
	  }

	  if (npcCanExpandLevel(expandTemplate, player.getWhNpcExpands() + 1)
			  && canExpand(player)) {
		 /**
		  * Check if our player can pay the warehouse expand price
		  */
		 final int price = getPriceByLevel(expandTemplate, player.getWhNpcExpands() + 1);
		 RequestResponseHandler responseHandler = new RequestResponseHandler(npc) {
			@Override
			public void acceptRequest(Creature requester, Player responder) {
			   if (player.getInventory().getKinah() < price) {
				  PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300831));
				  return;
			   }
			   player.getInventory().decreaseKinah(price);
			   expand(responder, true);
			}

			@Override
			public void denyRequest(Creature requester, Player responder) {
			   // nothing to do
			}
		 };

		 boolean result = player.getResponseRequester().putRequest(SM_QUESTION_WINDOW.STR_WAREHOUSE_EXPAND_WARNING, responseHandler);
		 if (result) {
			PacketSendUtility.sendPacket(player, new SM_QUESTION_WINDOW(SM_QUESTION_WINDOW.STR_WAREHOUSE_EXPAND_WARNING, 0, 0, String.valueOf(price)));
		 }
	  }
	  else
		 PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300432));
   }

   /**
    * @param player
    */
   public static void expand(Player player, boolean isNpcExpand) {
	  if (!canExpand(player))
		 return;
	  PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300433, "8")); // 8 Slots added
	  PlayerCommonData pcd = player.getCommonData();
	  if (isNpcExpand) {
		 pcd.setWhNpcExpands(pcd.getWhNpcExpands() + 1);
	  }
	  else {
		 pcd.setWhBonusExpands(pcd.getWhBonusExpands() + 1);
	  }
	  player.setWarehouseLimit();

	  sendWarehouseInfo(player, false);
   }

   /**
    * Checks if new player cube is not max
    *
    * @param level
    * @return true or false
    */
   private static boolean validateNewSize(int level) {
	  // check min and max level
	  if (level < MIN_EXPAND || level > MAX_EXPAND)
		 return false;
	  return true;
   }

   /**
    * @param player
    * @return
    */
   public static boolean canExpand(Player player) {
	  return validateNewSize(player.getWarehouseSize() + 1);
   }

   public static boolean canExpandByTicket(Player player, int ticketLevel) {
	  if (!canExpand(player))
		 return false;
	  int ticketExpands = player.getWhBonusExpands() - getCompletedWhQuests(player);

	  return ticketExpands < ticketLevel;
   }

   /**
    * Checks if npc can expand level
    *
    * @param clist
    * @param level
    * @return true or false
    */
   private static boolean npcCanExpandLevel(WarehouseExpandTemplate clist, int level) {
	  // check if level exists in template
	  if (!clist.contains(level))
		 return false;
	  return true;
   }

   /**
    * The guy who created cube template should blame himself :) One day I will rewrite them
    *
    * @param template
    * @param level
    * @return
    */
   private static int getPriceByLevel(WarehouseExpandTemplate clist, int level) {
	  return clist.get(level).getPrice();
   }

   private static int getCompletedWhQuests(Player player) {
	  int result = 0;
	  QuestStateList qs = player.getQuestStateList();
	  int[] questIds = {1987, 2985};
	  for (int q : questIds) {
		 if (qs.getQuestState(q) != null && qs.getQuestState(q).getStatus().equals(QuestStatus.COMPLETE))
			result++;
	  }
	  return result;
   }

   /**
    * Sends correctly warehouse packets
    *
    * @param player
    */
   public static void sendWarehouseInfo(Player player, boolean sendAccountWh) {
	  List<Item> items = player.getStorage(StorageType.REGULAR_WAREHOUSE.getId()).getItems();

	  int whSize = player.getWarehouseSize();
	  int itemsSize = items.size();

	  /**
	   * Regular warehouse
	   */
	  boolean firstPacket = true;
	  if (itemsSize != 0) {
		 int index = 0;

		 while (index + 10 < itemsSize) {
			PacketSendUtility.sendPacket(player, new SM_WAREHOUSE_INFO(items.subList(index, index + 10),
					StorageType.REGULAR_WAREHOUSE.getId(), whSize, firstPacket, player));
			index += 10;
			firstPacket = false;
		 }
		 PacketSendUtility.sendPacket(player, new SM_WAREHOUSE_INFO(items.subList(index, itemsSize),
				 StorageType.REGULAR_WAREHOUSE.getId(), whSize, firstPacket, player));
	  }

	  PacketSendUtility.sendPacket(player, new SM_WAREHOUSE_INFO(null, StorageType.REGULAR_WAREHOUSE.getId(), whSize,
			  false, player));

	  if (sendAccountWh) {
		 /**
		  * Account warehouse
		  */
		 PacketSendUtility.sendPacket(player,
				 new SM_WAREHOUSE_INFO(player.getStorage(StorageType.ACCOUNT_WAREHOUSE.getId()).getItemsWithKinah(),
				 StorageType.ACCOUNT_WAREHOUSE.getId(), 0, true, player));
	  }

	  PacketSendUtility.sendPacket(player, new SM_WAREHOUSE_INFO(null, StorageType.ACCOUNT_WAREHOUSE.getId(), 0, false,
			  player));
   }
}
