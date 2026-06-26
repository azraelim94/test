/*
 * This file is part of aion-unique <aion-unique.org>.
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
package org.lightning.digital.game.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.GoodsListData;
import org.lightning.digital.game.dataholders.TradeListData;
import org.lightning.digital.game.engines.events.restrictions.RestrictionEventManager;
import org.lightning.digital.game.engines.events.restrictions.models.EventRestrictionType;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.model.limiteditems.LimitedItem;
import org.lightning.digital.game.model.templates.goods.GoodsList;
import org.lightning.digital.game.model.templates.item.Acquisition;
import org.lightning.digital.game.model.templates.item.AcquisitionType;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.item.TradeinItem;
import org.lightning.digital.game.model.templates.tradelist.TradeListTemplate;
import org.lightning.digital.game.model.templates.tradelist.TradeNpcType;
import org.lightning.digital.game.model.templates.tradelist.TradeListTemplate.TradeTab;
import org.lightning.digital.game.model.trade.TradeItem;
import org.lightning.digital.game.model.trade.TradeList;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.restrictions.RestrictionsManager;
import org.lightning.digital.game.services.custom.customStorage.PlayerStorageService;
import org.lightning.digital.game.services.item.ItemFactory;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.player.PlayerLimitService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.trade.PricesService;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.OverfowException;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.SafeMath;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer, Rama, Wakizashi, xTz
 */
public class TradeService {

   private static final Logger log = LoggerFactory.getLogger(TradeService.class);
   private static final TradeListData tradeListData = DataManager.TRADE_LIST_DATA;
   private static final GoodsListData goodsListData = DataManager.GOODSLIST_DATA;

   private static boolean canBuyLimitItem(Npc npc, Player player, TradeItem tradeItem) {
	  // check if soldOutItem
	  LimitedItem item = null;
	  item = LimitedItemTradeService.getInstance().getLimitedItem(tradeItem.getItemId(), npc.getNpcId());
	  if (item != null) {
		 if (item.getBuyLimit() == 0 && item.getDefaultSellLimit() != 0) { // type A
			item.getBuyCount().putIfAbsent(player.getObjectId(), 0);
			if (item.getSellLimit() - tradeItem.getCount() < 0)
			   return false;
			item.setSellLimit(item.getSellLimit() - (int) tradeItem.getCount());
		 }
		 else if (item.getBuyLimit() != 0 && item.getDefaultSellLimit() == 0) { // type B
			item.getBuyCount().putIfAbsent(player.getObjectId(), 0);
			if (item.getBuyLimit() - tradeItem.getCount() < 0)
			   return false;
			if (item.getBuyCount().containsKey(player.getObjectId())) {
			   if (item.getBuyCount().get(player.getObjectId()) < item.getBuyLimit()) {
				  item.getBuyCount().put(player.getObjectId(), item.getBuyCount().get(player.getObjectId()) + (int) tradeItem.getCount());
			   }
			   else
				  return false;
			}
		 }
		 else if (item.getBuyLimit() != 0 && item.getDefaultSellLimit() != 0) { // type C
			item.getBuyCount().putIfAbsent(player.getObjectId(), 0);
			if (item.getBuyLimit() - tradeItem.getCount() < 0 || item.getSellLimit() - tradeItem.getCount() < 0)
			   return false;

			if (item.getBuyCount().containsKey(player.getObjectId())) {
			   if (item.getBuyCount().get(player.getObjectId()) < item.getBuyLimit()) {
				  item.getBuyCount().put(player.getObjectId(), item.getBuyCount().get(player.getObjectId()) + (int) tradeItem.getCount());
			   }
			   else
				  return false;
			}
			item.setSellLimit(item.getSellLimit() - (int) tradeItem.getCount());
		 }
	  }
	  return true;
   }

   /**
	* Delegate Trade to correct method.
	* 
	*/
   public static boolean performBuyFromShop(Npc npc, Player player, TradeList tradeList) {
	  TradeNpcType npcType = tradeListData.getTradeListTemplate(npc.getNpcId()).getTradeNpcType();
	  switch (npcType) {
		 case NORMAL:
		 case ABYSS_KINAH:
			return performBuyTransaction(npc, player, tradeList, true);//trade including kinah
		 case ABYSS:
		 case REWARD:
			return performBuyTransaction(npc, player, tradeList, false); //trade without kinah
		 default:
			log.warn("Unhandled TradeNpcType:" + npcType.name());
	  }
	  return false;
   }

   /**
    * General Buy from NPC/Shop method. Handles buy items for AP and/or tokens (coins etc.) and/or kinah
    *
    * @param player
    * @param tradeList
    * @param useKinah shop subtracts kinah value of items or not
    * @return true or false
    */
   private static boolean performBuyTransaction(Npc npc, Player player, TradeList tradeList, boolean useKinah) {
	  if (!RestrictionsManager.canTrade(player)) {
		 return false;
	  }
		if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.TRADE))
			return false;
	  if (!validateBuyItems(npc, tradeList, player)) {
		 PacketSendUtility.sendMessage(player, "Some items are not allowed to be selled from this npc");
		 return false;
	  }

	  Storage inventory = player.getInventory();
	  int freeSlots = inventory.getFreeSlots();

	  //strange new attributes for new trader type
	  TradeListTemplate template = tradeListData.getTradeListTemplate(npc.getNpcId());
	  int sellModifier = template.getTradeNpcType().equals(TradeNpcType.ABYSS_KINAH) ? template.getSellPriceRate2() : template.getSellPriceRate();
	  int apSellModifier = template.getTradeNpcType().equals(TradeNpcType.ABYSS_KINAH) ? template.getApSellPriceRate2() : template.getSellPriceRate();

	  // 1. If useKinah, check for required Kinah
	  if (useKinah && !tradeList.calculateBuyListPrice(player, sellModifier)) {
		 PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_NOT_ENOUGH_MONEY);
		 return false;
	  }

	  // 2. check required AP + select required items
	  if (!tradeList.calculateAbyssAndRewardBuyList(player, apSellModifier)) {
		 // You do not have enough Abyss Points.
		 PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300927));
		 return false;
	  }

	  // 3. check exploit
	  if (tradeList.getRequiredAp() < 0) {
		 AuditLogger.info(player, "Posible client hack. tradeList.getRequiredAp() < 0");
		 // You do not have enough Abyss Points.
		 PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300927));
		 return false;
	  }

	  // 4. check free slots
	  if (freeSlots < tradeList.size()) {
		 // You cannot trade as your inventory is full.
		 PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300762));
		 return false;
	  }

	  //5. check limits
	  for (TradeItem tradeItem : tradeList.getTradeItems()) {
		 if (!canBuyLimitItem(npc, player, tradeItem)) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_LIMITED_BUYING_CANT_SELECT_NO_ITEMS);
			return false;
		 }
	  }

	  // 6. subtract all costs
	  long tradeListPrice = tradeList.getRequiredKinah();
	  if (tradeList.getRequiredAp() > 0)
		  AbyssPointsService.getInstance().decrease(player, tradeList.getRequiredAp());

	  if (useKinah && tradeListPrice > 0)
		 if (!inventory.tryDecreaseKinah(tradeListPrice))
			return false;

	  Map<Integer, Long> requiredItems = tradeList.getRequiredItems();
	  for (Integer itemId : requiredItems.keySet()) {
		 if (!player.getInventory().decreaseByItemId(itemId, requiredItems.get(itemId))) {
			AuditLogger.info(player, "Possible hack. Not removed items on buy in abyss shop.");
			return false;
		 }
	  }

	  //7. finally add items
	  for (TradeItem tradeItem : tradeList.getTradeItems()) {
		 long count = ItemService.addItem(player, tradeItem.getItemTemplate().getTemplateId(), tradeItem.getCount());
		 if (count != 0) {
			log.warn(String.format("CHECKPOINT: itemservice couldnt add all items on buy: %d %d %d %d", player.getObjectId(), tradeItem
					.getItemTemplate().getTemplateId(), tradeItem.getCount(), count));
			return false;
		 }

		 if (tradeItem.getCount() > 1) // You have purchased %1 %0s.
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300785, new DescriptionId(tradeItem.getItemTemplate().getNameId()),
					tradeItem.getCount()));
		 else
			// You have purchased %0.
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300784, new DescriptionId(tradeItem.getItemTemplate().getNameId())));
	  }

	  return true;
   }

   /**
    * @param tradeList
    */
   private static boolean validateBuyItems(Npc npc, TradeList tradeList, Player player) {
	  TradeListTemplate tradeListTemplate = tradeListData.getTradeListTemplate(npc.getObjectTemplate().getTemplateId());

	  Set<Integer> allowedItems = new HashSet<Integer>();
	  for (TradeTab tradeTab : tradeListTemplate.getTradeTablist()) {
		 GoodsList goodsList = goodsListData.getGoodsListById(tradeTab.getId());
		 if (goodsList != null && goodsList.getItemIdList() != null) {
			allowedItems.addAll(goodsList.getItemIdList());
		 }
	  }

	  for (TradeItem tradeItem : tradeList.getTradeItems()) {
		 if (tradeItem.getCount() < 1) {
			AuditLogger.info(player, "BUY packet hack item count < 1!");
			return false;
		 }
		 if (!allowedItems.contains(tradeItem.getItemId()))
			return false;
	  }
	  return true;
   }

   /**
    * @param player
    * @param tradeList
    * @return true or false
    */
   public static boolean performSellToShop(Player player, TradeList tradeList) {
	  Storage inventory = player.getInventory();
	  long kinahReward = 0;
	  List<Item> items = new ArrayList<>();

	  if (!RestrictionsManager.canTrade(player)) {
		 return false;
	  }
		if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.TRADE))
			return false;
	  for (TradeItem tradeItem : tradeList.getTradeItems()) {
		 Item item = inventory.getItemByObjId(tradeItem.getItemId());
		 // 1) don't allow to sell fake items;
		 if (item == null)
			return false;

		  if (PlayerStorageService.getInstance().checkCustomStorageItem(player, item, true)) {
			  return false;
		  }
		 
		 if (!item.isSellable()) { // %0 is not an item that can be sold.
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300344, new DescriptionId(item.getNameId())));
			return false;
		 }

		 Item repurchaseItem = null;
		 long sellReward = PricesService.getKinahForSell(item.getItemTemplate().getPrice(), player.getRace());
		 long realReward = sellReward * tradeItem.getCount();
		 if (!PlayerLimitService.updateSellLimit(player, realReward))
			break;

		 if (item.getItemCount() - tradeItem.getCount() < 0) {
			AuditLogger.info(player, "Trade exploit, sell item count big");
			return false;
		 }
		 else if (item.getItemCount() - tradeItem.getCount() == 0) {
			inventory.delete(item); // need to be here to avoid exploit by sending packet with many
			// items with same unique ids
			repurchaseItem = item;
		 }
		 else if (item.getItemCount() - tradeItem.getCount() > 0) {
			repurchaseItem = ItemFactory.newItem(item.getItemId(), tradeItem.getCount());
			inventory.decreaseItemCount(item, tradeItem.getCount());
		 }
		 else
			return false;

		 kinahReward += realReward;
		 repurchaseItem.setRepurchasePrice(realReward);
		 items.add(repurchaseItem);
	  }
	  RepurchaseService.getInstance().addRepurchaseItems(player, items);
	  inventory.increaseKinah(kinahReward);

	  return true;
   }

   public static boolean performBuyFromTradeInTrade(Player player, int npcObjectId, int itemId, int count, int tradeInListCount, int tradeInItemObjectId1, int tradeInItemObjectId2, int tradeInItemObjectId3) {
	  if (!RestrictionsManager.canTrade(player)) {
		 return false;
	  }
		if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.TRADE))
			return false;
	  if (player.getInventory().isFull()) {
		 PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_FULL_INVENTORY);
		 return false;
	  }
	  VisibleObject visibleObject = player.getKnownList().getObject(npcObjectId);
	  if (visibleObject == null || !(visibleObject instanceof Npc) || MathUtil.getDistance(visibleObject, player) > 10)
		 return false;
	  Npc npc = (Npc) visibleObject;
	  if (!npc.canTradeIn())
		 return false;
	  TradeListTemplate tradeInList = tradeListData.getTradeInListTemplate(npc.getNpcId());
	  boolean valid = false;
	  for (TradeTab tab : tradeInList.getTradeTablist()) {
		 GoodsList goodList = goodsListData.getGoodsInListById(tab.getId());
		 if (goodList.getItemIdList().contains(itemId)) {
			valid = true;
			break;
		 }
	  }
	  if (!valid)
		 return false;

	  ItemTemplate itemTemplate = DataManager.ITEM_DATA.getItemTemplate(itemId);
	  if (itemTemplate.getMaxStackCount() < count)
		 return false;

	  /**
	   * * Start Implementing Anti-Cheat System **
	   */
	  /*
	   *  It has two means:
	   *  
	   *  1. ItemTemplates has not updated yet
	   *  2. Client Packet Hack
	   */
	  if (!(itemTemplate.getTradeinList().getTradeinItem().size() == tradeInListCount)) {
		 AuditLogger.info(player, "Possible Hack. The Tradein list count is difference of Server ItemTemplates.");
		 return false;
	  }
	  Item item1, item2, item3;
	  item1 = player.getInventory().getItemByObjId(tradeInItemObjectId1);
	  item2 = player.getInventory().getItemByObjId(tradeInItemObjectId2);
	  item3 = player.getInventory().getItemByObjId(tradeInItemObjectId3);

	  for (TradeinItem treadInList : itemTemplate.getTradeinList().getTradeinItem()) {
		 switch (tradeInListCount) {
			case 1:
			   if (item1 == null)
				  return false;
			   if (item1.getItemId() != treadInList.getId()) {
				  AuditLogger.info(player, "Packet Hack. The Tradein items which sent by client are not same as Server.");
				  return false;
			   }
			   continue;
			case 2:
			   if (item1 == null || item2 == null)
				  return false;
			   if (item1.getItemId() != treadInList.getId() && item2.getItemId() != treadInList.getId()) {
				  AuditLogger.info(player, "Packet Hack. The Tradein items which sent by client are not same as Server.");
				  return false;
			   }
			   continue;
			case 3:
			   if (item1 == null || item2 == null || item3 == null)
				  return false;
			   if (item1.getItemId() != treadInList.getId() && item2.getItemId() != treadInList.getId() && item3.getItemId() != treadInList.getId()) {
				  AuditLogger.info(player, "Packet Hack. The Tradein items which sent by client are not same as Server.");
				  return false;
			   }
			   continue;
		 }
	  }
	  /**
	   * * End Implementing Anti-Cheat System **
	   */

	  try {
		 for (TradeinItem treadInList : itemTemplate.getTradeinList().getTradeinItem()) {
			if (player.getInventory().getItemCountByItemId(treadInList.getId()) < SafeMath.multSafe(treadInList.getPrice(), count))
			   return false;
		 }

		 Acquisition aquisition = itemTemplate.getAcquisition();
		 if (aquisition != null && (aquisition.getType() == AcquisitionType.ABYSS || aquisition.getType() == AcquisitionType.AP)) {
			int requiredAp = (int) ((aquisition.getRequiredAp() * count * tradeInList.getSellPriceRate() / 100.0D) * PricesService.getVendorBuyModifier()) / 100;
			int diferenceAp = 0;
			for (TradeinItem treadInList : itemTemplate.getTradeinList().getTradeinItem()) {
			   ItemTemplate itemReq = DataManager.ITEM_DATA.getItemTemplate(treadInList.getId());
			   if (itemReq != null) {
				  diferenceAp += (int) ((itemReq.getAcquisition().getRequiredAp() * count * tradeInList.getSellPriceRate() / 100.0D) * PricesService.getVendorBuyModifier()) / 100;
			   }
			}
			if ((requiredAp - diferenceAp) > 0) {
			   if (player.getAbyssRank().getAp() < (requiredAp - diferenceAp)) {
				  // You do not have enough Abyss Points.
				  PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1300927));
				  return false;
			   }
			   AbyssPointsService.getInstance().decrease(player, (requiredAp - diferenceAp));
			}
		 }

		 for (TradeinItem treadInList : itemTemplate.getTradeinList().getTradeinItem()) {
			if (!player.getInventory().decreaseByItemId(treadInList.getId(), SafeMath.multSafe(treadInList.getPrice(), count)))
			   return false;
		 }
	  }
	  catch (OverfowException e) {
		 AuditLogger.info(player, "OverfowException using tradeInTrade " + e.getMessage());
		 return false;
	  }

	  ItemService.addItem(player, itemId, count);
	  return true;
   }

   public static boolean performSellForAPToShop(Player player, TradeList tradeList, TradeListTemplate purchaseTemplate) {
	  if (!CustomConfig.SELLING_APITEMS_ENABLED) {
		 PacketSendUtility.sendMessage(player, "This feature is disabled");
		 return false;
	  }
	  if (!RestrictionsManager.canTrade(player)) {
		 return false;
	  }
		if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.TRADE))
			return false;
	  int tradeModifier = purchaseTemplate.getBuyPriceRate();
	  Storage inventory = player.getInventory();
	  for (TradeItem tradeItem : tradeList.getTradeItems()) {
		 int itemObjectId = tradeItem.getItemId();
		 long count = tradeItem.getCount();
		 Item item = inventory.getItemByObjId(itemObjectId);
		 if (item == null) {
			return false;
		 }
		 int itemId = item.getItemId();

		 boolean valid = false;
		 for (TradeTab tab : purchaseTemplate.getTradeTablist()) {
			GoodsList goodList = goodsListData.getGoodsPurchaseListById(tab.getId());
			if (goodList.getItemIdList().contains(itemId)) {
			   valid = true;
			   break;
			}
		 }
		 if (!valid)
			return false;
		 if (inventory.decreaseByObjectId(itemObjectId, count)) {
			int requiredAp = item.getItemTemplate().getAcquisition().getRequiredAp();
			int apToAdd = Math.round((requiredAp * tradeModifier) / 100F);
			AbyssPointsService.getInstance().increase(player, apToAdd * (int) count);
		 }
	  }
	  return true;
   }

   public static boolean performSellToPurchaseShop(Player player, TradeList tradeList, TradeListTemplate purchaseTemplate) {
	  Storage inventory = player.getInventory();
	  int tradeModifier = purchaseTemplate.getBuyPriceRate();
	  long kinahReward = 0;
	  List<Item> items = new ArrayList<>();

	  if (!RestrictionsManager.canTrade(player)) {
		 return false;
	  }
		if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.TRADE))
			return false;
	  for (TradeItem tradeItem : tradeList.getTradeItems()) {
		 Item item = inventory.getItemByObjId(tradeItem.getItemId());
		 // 1) don't allow to sell fake items;
		 if (item == null)
			return false;
		 
		  if (PlayerStorageService.getInstance().checkCustomStorageItem(player, item, true)) {
			  return false;
		  }

		 int itemId = item.getItemId();
		 boolean valid = false;
		 for (TradeTab tab : purchaseTemplate.getTradeTablist()) {
			GoodsList goodList = goodsListData.getGoodsPurchaseListById(tab.getId());
			if (goodList.getItemIdList().contains(itemId)) {
			   valid = true;
			   break;
			}
		 }
		 if (!valid)
			return false;

		 Item repurchaseItem = null;
		 long sellReward = (long) (item.getItemTemplate().getPrice() * tradeModifier / 100D);
		 long realReward = sellReward * tradeItem.getCount();
		 if (!PlayerLimitService.updateSellLimit(player, realReward))
			break;

		 if (item.getItemCount() - tradeItem.getCount() < 0) {
			AuditLogger.info(player, "Trade exploit, sell item count big");
			return false;
		 }
		 else if (item.getItemCount() - tradeItem.getCount() == 0) {
			inventory.delete(item); // need to be here to avoid exploit by sending packet with many
			// items with same unique ids
			repurchaseItem = item;
		 }
		 else if (item.getItemCount() - tradeItem.getCount() > 0) {
			repurchaseItem = ItemFactory.newItem(item.getItemId(), tradeItem.getCount());
			inventory.decreaseItemCount(item, tradeItem.getCount());
		 }
		 else
			return false;

		 kinahReward += realReward;
		 repurchaseItem.setRepurchasePrice(realReward);
		 items.add(repurchaseItem);
	  }
	  RepurchaseService.getInstance().addRepurchaseItems(player, items);
	  inventory.increaseKinah(kinahReward);

	  return true;
   }

   /**
    * @return the tradeListData
    */
   public static TradeListData getTradeListData() {
	  return tradeListData;
   }

   /**
    * @return the goodsListData
    */
   public static GoodsListData getGoodsListData() {
	  return goodsListData;
   }

}
