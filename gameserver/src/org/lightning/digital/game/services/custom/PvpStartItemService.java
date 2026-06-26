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
package org.lightning.digital.game.services.custom;

import java.sql.Timestamp;

import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.item.ItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author cheatkiller
 *
 */
public class PvpStartItemService {
	
	private static final Logger log = LoggerFactory.getLogger(PvpStartItemService.class);
	
	public static void addItem(Player player) {
		addVersionChangeItem4_8(player);
		
		int count = 1;
		Item moveSpeedScroll = player.getInventory().getFirstItemByItemId(164000076);
		Item mSpeedScroll = player.getInventory().getFirstItemByItemId(164000134);
		Item pCritScroll = player.getInventory().getFirstItemByItemId(164000118);
		Item mCritScroll = player.getInventory().getFirstItemByItemId(164000122);
		Item aSpeedScroll = player.getInventory().getFirstItemByItemId(164000073);
		Item fSpeedScroll = player.getInventory().getFirstItemByItemId(164000079);
		Item removeNegativeEffects = player.getInventory().getFirstItemByItemId(162000023);
		Item coktail = player.getInventory().getFirstItemByItemId(160001316);
		//Item food = player.getInventory().getFirstItemByItemId(160010100);
		
		Item fineRecoverySerum = player.getInventory().getFirstItemByItemId(162000124);
		
		if (moveSpeedScroll == null)
			ItemService.addItem(player, 164000076, count);
		if (mSpeedScroll == null)
			ItemService.addItem(player, 164000134, count);
		if (aSpeedScroll == null)
			ItemService.addItem(player, 164000073, count);
		if (pCritScroll == null)
			ItemService.addItem(player, 164000118, count);
		if (mCritScroll == null)
			ItemService.addItem(player, 164000122, count);
		if (fSpeedScroll == null)
			ItemService.addItem(player, 164000079, count);
		if (removeNegativeEffects == null)
			ItemService.addItem(player, 162000023, count);
		if (coktail == null)
			ItemService.addItem(player, 160001316, count);
		//if (food == null)
		//	ItemService.addItem(player, 160010100, count);
		
		if (fineRecoverySerum == null)
			ItemService.addItem(player, 162000124, count);
	}
	
	public static void addArenaTicket(Player player) {
		ItemService.addItem(player, 186000135, 1);
		ItemService.addItem(player, 186000184, 1);
		ItemService.addItem(player, 186000185, 1);
	}
	
	private static void addVersionChangeItem4_8(Player player) {
		try {
			if(player.getPlayerClass().isStartingClass())
				return;
			if(player.getPlayerAccount().getPlayerAccountData(player.getObjectId()) == null)
				return ;
			if(player.getPlayerAccount().getPlayerAccountData(player.getObjectId()).getCreationDate() == null)
				return;
			Timestamp creationDate = player.getPlayerAccount().getPlayerAccountData(player.getObjectId()).getCreationDate();
			Timestamp versionChangeDate = Timestamp.valueOf("2018-01-05 00:00:00");
			if(creationDate.after(versionChangeDate))
				return;
			if(player.getVarInt("oldie_3.5_reward") != 0)
				return;
			
			player.setVar("oldie_3.5_reward", 1, true);
			ItemService.addItem(player, 188051675, 1);
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "С возвращением, даэв! Вам выдан мешок [item: 188051675] со стартовой экипировкой. Загляните в свой куб");
		}
		catch(Exception e) {
			log.info("Error in PvpStartItemService.addVersionChangeItem4_8!", e);
		}
		
	}
}
