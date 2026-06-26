/*
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.configs.main.AntiHackConfig;
import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.ResultedItem;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.serverpackets.SM_ITEM_USAGE_ANIMATION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SECONDARY_SHOW_DECOMPOSABLE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 *
 * @author xTz
 */
public class CM_SELECT_DECOMPOSABLE extends AionClientPacket {

    @SuppressWarnings("unused")
	private int objectId, unk, index;

    public CM_SELECT_DECOMPOSABLE(int opcode, AionConnection.State state, AionConnection.State... restStates) {
        super(opcode, state, restStates);
    }

    @Override
    protected void readImpl() {
        objectId = readD();
        unk = readD();
        index = readC();
    }

    @Override
    protected void runImpl() {
        Player player = getConnection().getActivePlayer();
        if (player != null) {
        	
      		if(player.getPlayerAccount().isHacked() && !AntiHackConfig.HDD_SERIAL_HACKED_ACCOUNTS_ALLOW_SELECT_DECOMPOSABLES) {
      			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_L2AUTH_S_KICKED_DOUBLE_LOGIN);
      			PacketSendUtility.sendMessage(player, "Account hacking attempt detected. You can't use this function. Please, contact your server support.");
      			return;
      		}
      		
            Item item = player.getInventory().getItemByObjId(objectId);
            if (item != null) {
                List<ResultedItem> selectableItems = DataManager.DECOMPOSABLE_ITEMS_DATA.getSelectableItems(item.getItemId());
                if (selectableItems == null) {
                    return;
                }
                // filter By Class
                Iterator<ResultedItem> iter = selectableItems.iterator();
                while (iter.hasNext()) {
                    ResultedItem i = iter.next();
                    if (!i.getPlayerClass().equals(PlayerClass.ALL)) {
                        if (!i.getPlayerClass().equals(player.getPlayerClass())) {
                            iter.remove();
                            continue;
                        }
                    }
                    if (!i.getRace().equals(Race.PC_ALL)) {
                        if (!i.getRace().equals(player.getRace()) && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE) {
                            iter.remove();
                        }
                    }
                }
                if (index + 1 > selectableItems.size()) {
                    return;
                }
                if (player.getInventory().isFull()) {
                    PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_DECOMPRESS_INVENTORY_IS_FULL);
                    return;
                }
                PacketSendUtility.broadcastPacketAndReceive(player, new SM_ITEM_USAGE_ANIMATION(player.getObjectId(), objectId, item.getItemId()));
                PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_USE_ITEM(new DescriptionId(item.getNameId())));
                PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_UNCOMPRESS_COMPRESSED_ITEM_SUCCEEDED(new DescriptionId(item.getNameId())));
                player.getInventory().decreaseByObjectId(objectId, 1);
                PacketSendUtility.sendPacket(player, new SM_SECONDARY_SHOW_DECOMPOSABLE(objectId, Collections.emptyList())); // to do
                ResultedItem selectedItem = selectableItems.get(index);
                ItemService.addItem(player, selectedItem.getItemId(), selectedItem.getResultCount());
            }
        }
    }

}
