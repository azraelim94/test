/**
 * This file is part of Aion-Lightning <aion-lightning.org>.
 *
 *  Aion-Lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 2 of the License, or
 *  (at your option) any later version.
 *
 *  Aion-Lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details. *
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Aion-Lightning.
 *  If not, see <http://www.gnu.org/licenses/>.
 *
 *
 * Credits goes to all Open Source Core Developer Groups listed below
 * Please do not change here something, ragarding the developer credits, except the "developed by XXXX".
 * Even if you edit a lot of files in this source, you still have no rights to call it as "your Core".
 * Everybody knows that this Emulator Core was developed by Aion Lightning 
 * @-Aion-Unique-
 * @-Aion-Lightning
 * @Aion-Engine
 * @Aion-Extreme
 * @Aion-NextGen
 * @Aion-Core Dev.
 */
package org.lightning.digital.game.services.item;

import java.util.Map;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ManaStone;
import org.lightning.digital.game.model.items.RandomStats;
import org.lightning.digital.game.model.templates.item.purification.ItemPurificationTemplate;
import org.lightning.digital.game.model.templates.item.purification.PurificationResultItem;
import org.lightning.digital.game.model.templates.item.purification.SubMaterialItem;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Ranastic
 */
public class ItemPurificationService {

    private static final Logger log = LoggerFactory.getLogger(ItemPurificationService.class);

    public static boolean checkItemUpgrade(Player player, Item baseItem, int resultItemId) {
        ItemPurificationTemplate itemPurificationTemplate = DataManager.ITEM_PURIFICATION_DATA.getItemPurificationTemplate(baseItem.getItemId());
        if (itemPurificationTemplate == null) {
            log.warn(resultItemId + " item's purification template is null");
            return false;
        }

        Map<Integer, PurificationResultItem> resultItemMap = DataManager.ITEM_PURIFICATION_DATA.getResultItemMap(baseItem.getItemId());

        if (!resultItemMap.containsKey(resultItemId)) {
            AuditLogger.info(player, resultItemId + " item's baseItem and resultItem is not matched (possible client modify)");
            return false;
        }

        PurificationResultItem resultItem = resultItemMap.get(resultItemId);

        if (baseItem.getEnchantLevel() < resultItem.getCheck_enchant_count()) {
            PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REGISTER_ITEM_MSG_UPGRADE_CANNOT(new DescriptionId(baseItem.getNameId())));
            return false;
        }

        for (SubMaterialItem sub : resultItem.getUpgrade_materials().getSubMaterialItem()) {
            if (player.getInventory().getItemCountByItemId(sub.getId()) < sub.getCount()) {
                // sub Metarial is not enough
                return false;
            }
        }

        if (resultItem.getNeed_abyss_point() != null) {
            if (player.getAbyssRank().getAp() < resultItem.getNeed_abyss_point().getCount()) {
                PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REGISTER_ITEM_MSG_UPGRADE_CANNOT_NEED_AP);
                return false;
            }
        }

        if (resultItem.getNeed_kinah() != null) {
            if (player.getInventory().getKinah() < resultItem.getNeed_kinah().getCount()) {
                PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REGISTER_ITEM_MSG_UPGRADE_CANNOT_NEED_QINA);
                return false;
            }
        }
		int nameId = DataManager.ITEM_DATA.getItemTemplate(resultItemId).getNameId();
        PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_ITEM_UPGRADE_MSG_UPGRADE_SUCCESS(new DescriptionId(baseItem.getNameId()), new DescriptionId(nameId)));
        return true;
    }

    public static boolean decreaseMaterial(Player player, Item baseItem, int resultItemId) {
        Map<Integer, PurificationResultItem> resultItemMap = DataManager.ITEM_PURIFICATION_DATA.getResultItemMap(baseItem.getItemId());

        PurificationResultItem resultItem = resultItemMap.get(resultItemId);

        for (SubMaterialItem item : resultItem.getUpgrade_materials().getSubMaterialItem()) {
            if (!player.getInventory().decreaseByItemId(item.getId(), item.getCount())) {
                AuditLogger.info(player, "try item upgrade without sub material");
                return false;
            }
        }

        if (resultItem.getNeed_abyss_point() != null) {
        	AbyssPointsService.getInstance().decrease(player, resultItem.getNeed_abyss_point().getCount());
        }

        if (resultItem.getNeed_kinah() != null) {
            player.getInventory().decreaseKinah(-resultItem.getNeed_kinah().getCount());
        }

        player.getInventory().decreaseByObjectId(baseItem.getObjectId(), 1);

        return true;
    }
    
  	public static void upgradeItem(Player player, Item sourceItem, int targetItemId) {
	    Item newItem = ItemFactory.newItem(targetItemId, 1);
  		newItem.setOptionalSocket(sourceItem.getOptionalSocket());
  		newItem.setItemCreator(sourceItem.getItemCreator());
  		newItem.setEnchantLevel(sourceItem.getEnchantLevel() - 5);
  		newItem.setEnchantBonus(sourceItem.getEnchantBonus());
  		if (sourceItem.isAmplified()) {
			if (newItem.getEnchantLevel() < newItem.getMaxEnchantLevel()) {
			   newItem.setAmplified(false);
			}
			else {
			   newItem.setAmplified(true);
			   if (newItem.getEnchantLevel() < 20) {
				  newItem.setBuffSkill(0);
			   }
			   else {
				  newItem.setBuffSkill(sourceItem.getBuffSkill());
			   }
			}
  		}
		if (sourceItem.hasFusionedItem()) {
			newItem.setFusionedItem(sourceItem.getFusionedItemTemplate());
			newItem.setOptionalFusionSocket(sourceItem.getOptionalFusionSocket());
		}
  		if (sourceItem.hasManaStones()) {
  			for (ManaStone manaStone : sourceItem.getItemStones()) {
  				ItemSocketService.addManaStone(newItem, manaStone.getItemId());
  			}
  		}
  		if (sourceItem.hasFusionStones()) {
  			for (ManaStone manaStone : sourceItem.getFusionStones()) {
  				ItemSocketService.addFusionStone(newItem, manaStone.getItemId());
  			}
  		}
  		if (sourceItem.getGodStone() != null) {
  			newItem.addGodStone(sourceItem.getGodStone().getItemId(), sourceItem.getGodStone().getActivatedCount());
  		}
  		if(sourceItem.getTempering() > 0) {
  			newItem.setTempering(sourceItem.getTempering());
  		}		
  		if (sourceItem.isSoulBound()) {
  			newItem.setSoulBound(true);
  		}
		if (sourceItem.getItemTemplate().getRandomBonusId() != 0 && newItem.getItemTemplate().getRandomBonusId() != 0) {
			newItem.setBonusNumber(sourceItem.getBonusNumber());
			newItem.setRandomStats(new RandomStats(newItem.getItemTemplate().getRandomBonusId(), newItem.getBonusNumber()));
			newItem.setRandomCount(1);
		}
  		newItem.setIdianStone(null);
  		newItem.setItemColor(sourceItem.getItemColor());
  		newItem.setItemSkinTemplate(null);
		
		player.getInventory().add(newItem);
  	}

}
