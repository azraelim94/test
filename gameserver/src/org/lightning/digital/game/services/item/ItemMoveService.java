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
package org.lightning.digital.game.services.item;

import static org.lightning.digital.game.services.item.ItemPacketService.sendItemDeletePacket;
import static org.lightning.digital.game.services.item.ItemPacketService.sendStorageUpdatePacket;

import java.util.List;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.IStorage;
import org.lightning.digital.game.model.items.storage.ItemStorage;
import org.lightning.digital.game.model.items.storage.StorageType;
import org.lightning.digital.game.services.ExchangeService;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.services.item.ItemPacketService.ItemAddType;
import org.lightning.digital.game.services.item.ItemPacketService.ItemDeleteType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer
 */
public class ItemMoveService {

   private static final Logger log = LoggerFactory.getLogger(ItemMoveService.class);

   public static void moveItem(Player player, int itemObjId, byte sourceStorageType, byte destinationStorageType,
		   short slot) {
	  if (ExchangeService.getInstance().isPlayerInExchange(player))
		 return;

	  IStorage sourceStorage = player.getStorage(sourceStorageType);
	  Item item = player.getStorage(sourceStorageType).getItemByObjId(itemObjId);

	  if (item == null)
		 return;
	  
	  IStorage targetStorage = player.getStorage(destinationStorageType);
	  if (targetStorage == null) {
		 log.error("Try moving item to null storage! destinationStorageType:" + destinationStorageType);
		 return;
	  }

	  if (sourceStorageType == destinationStorageType) {
		 if (item.getEquipmentSlot() != slot)
			moveInSameStorage(sourceStorage, item, slot);
		 return;
	  }
	  else if (ItemRestrictionService.isItemRestrictedTo(player, item, destinationStorageType)
			  || ItemRestrictionService.isItemRestrictedFrom(player, item, sourceStorageType)) {
		 sendStorageUpdatePacket(player, StorageType.getStorageTypeById(sourceStorageType), item, ItemAddType.ALL_SLOT);
		 return;
	  }
	  
	  if (sourceStorageType == StorageType.LEGION_WAREHOUSE.getId() || destinationStorageType == StorageType.LEGION_WAREHOUSE.getId()) {
		 LegionService.getInstance().addWHItemHistory(player, item.getItemId(), item.getItemCount(), sourceStorage, targetStorage);
	  }
	  if (slot == -1) {
		 if (item.getItemTemplate().isStackable()) {
			List<Item> sameItems = targetStorage.getItemsByItemId(item.getItemId());
			for (Item sameItem : sameItems) {
			   long itemCount = item.getItemCount();
			   if (itemCount == 0) {
				  break;
			   }
			   // we can merge same stackable items
			   ItemSplitService.mergeStacks(sourceStorage, targetStorage, item, sameItem, itemCount);
			}
		 }
	  }
	  if (!targetStorage.isFull() && item.getItemCount() > 0) {
		 sourceStorage.remove(item);
		 sendItemDeletePacket(player, StorageType.getStorageTypeById(sourceStorageType), item, ItemDeleteType.MOVE);
		 item.setEquipmentSlot(ItemStorage.FIRST_AVAILABLE_SLOT);
		 targetStorage.add(item);
	  }
   }

   /**
    * @param storage
    * @param item
    * @param slot
    */
   private static void moveInSameStorage(IStorage storage, Item item, short slot) {
	  storage.setPersistentState(PersistentState.UPDATE_REQUIRED);
	  item.setEquipmentSlot(slot);
	  item.setPersistentState(PersistentState.UPDATE_REQUIRED);
   }

   public static void switchItemsInStorages(Player player, byte sourceStorageType, int sourceItemObjId,
		   byte replaceStorageType, int replaceItemObjId) {
	  IStorage sourceStorage = player.getStorage(sourceStorageType);
	  IStorage replaceStorage = player.getStorage(replaceStorageType);

	  Item sourceItem = sourceStorage.getItemByObjId(sourceItemObjId);
	  if (sourceItem == null)
		 return;

	  Item replaceItem = replaceStorage.getItemByObjId(replaceItemObjId);
	  if (replaceItem == null)
		 return;

	  // restrictions checks
	  if (ItemRestrictionService.isItemRestrictedFrom(player, sourceItem, sourceStorageType)
			  || ItemRestrictionService.isItemRestrictedFrom(player, replaceItem, replaceStorageType)
			  || ItemRestrictionService.isItemRestrictedTo(player, sourceItem, replaceStorageType)
			  || ItemRestrictionService.isItemRestrictedTo(player, replaceItem, sourceStorageType))
		 return;

	  long sourceSlot = sourceItem.getEquipmentSlot();
	  long replaceSlot = replaceItem.getEquipmentSlot();

	  sourceItem.setEquipmentSlot(replaceSlot);
	  replaceItem.setEquipmentSlot(sourceSlot);

	  sourceStorage.remove(sourceItem);
	  replaceStorage.remove(replaceItem);

	  // correct UI update order is 1)delete items 2) add items
	  sendItemDeletePacket(player, StorageType.getStorageTypeById(sourceStorageType), sourceItem, ItemDeleteType.MOVE);
	  sendItemDeletePacket(player, StorageType.getStorageTypeById(replaceStorageType), replaceItem, ItemDeleteType.MOVE);
	  sourceStorage.add(replaceItem);
	  replaceStorage.add(sourceItem);
   }
}
