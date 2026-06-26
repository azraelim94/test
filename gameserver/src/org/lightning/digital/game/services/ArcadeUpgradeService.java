/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services;


import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.configs.main.EventsConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.model.templates.arcadeupgrade.ArcadeTab;
import org.lightning.digital.game.model.templates.arcadeupgrade.ArcadeTabItemList;
import org.lightning.digital.game.network.aion.serverpackets.SM_UPGRADE_ARCADE;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.aionemu.commons.utils.Rnd;

/**
 * @author ginho1
 */
public class ArcadeUpgradeService {

	public static final ArcadeUpgradeService getInstance() {
		return SingletonHolder.instance;
	}
	
	private int[] tabReward = new int[4];

	public ArcadeUpgradeService() {
		tabReward[0] = 0;
		tabReward[1] = 4;
		tabReward[2] = 6;
		tabReward[3] = 8;
	}

	public int getRewardTabForLevel(int level) {
		int tab = 1;

		for (int i = tabReward.length; i > 0; i--) {
			if (level >= tabReward[(i - 1)]) {
				tab = i;
				break;
			}
		}
		if (tab > tabReward.length)
			return tabReward.length;
		return tab;
	}

	public void startArcadeUpgrade(Player player) {
		PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE());
	}
	
	public void openArcadeUpgrade(Player player) {
		PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE(2));
	}

	public void showRewardList(Player player) {
		PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE(10));
	}

	public List<ArcadeTab> getTabs() {
		return DataManager.ARCADE_UPGRADE_DATA.getArcadeTabs();
	}
	
	public void tryArcadeUpgrade(Player player) {
		if(!EventsConfig.ENABLE_EVENT_ARCADE)
			return;
		
		if(player.getArcadeUpgradeLevel() >= 8)
			return;

		if(player.getArcadeUpgradeLevel() == 1){
			Storage inventory = player.getInventory();

			if(!inventory.decreaseByItemId(186000389, 1))
				return;

			if(!player.getArcadeUpgradeIsFrenzy()){
				player.setArcadeUpgradeFrenzy(player.getArcadeUpgradeFrenzy() + 8);

				if(player.getArcadeUpgradeFrenzy() >= 100){
					PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE(7, 90));
					player.setArcadeUpgradeIsFrenzy(true);
					player.setArcadeUpgradeFrenzy(8);

					ThreadPoolManager.getInstance().schedule(() -> {
						PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE(7, 0));
						player.setArcadeUpgradeIsFrenzy(false);
					}, 90000);
				}
			}
		}

		if (Rnd.get(1, 100) <= EventsConfig.EVENT_ARCADE_CHANCE) {
			PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE(3, true, player.getArcadeUpgradeFrenzy()));
			player.setArcadeUpgradeLevel(player.getArcadeUpgradeLevel() + 1);
			PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE(4, player.getArcadeUpgradeLevel()));
		}else{
			PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE(3, false, player.getArcadeUpgradeFrenzy()));
			PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE(5));
			player.setArcadeUpgradeLevel(1);
		}
	}

	public void getReward(Player player) {
		if(!EventsConfig.ENABLE_EVENT_ARCADE)
			return;

		int rewardTab = getRewardTabForLevel(player.getArcadeUpgradeLevel());

		List<ArcadeTabItemList> rewardList = new ArrayList<ArcadeTabItemList>();

		for (ArcadeTab arcadetab : getTabs()){
			if(rewardTab == arcadetab.getId()){
				for (ArcadeTabItemList arcadetabitem : arcadetab.getArcadeTabItems()){
					if(player.getArcadeUpgradeIsFrenzy()){
						if(arcadetabitem.getFrenzyCount() > 0){
							rewardList.add(arcadetabitem);
						}
					}else{
						if(arcadetabitem.getNormalCount() > 0){
							rewardList.add(arcadetabitem);
						}
					}
				}
			}
		}

		if(rewardList.size() > 0){
			int index = Rnd.get(0, rewardList.size() - 1);
			ArcadeTabItemList item = rewardList.get(index);
			ItemService.addItem(player, item.getItemId(), player.getArcadeUpgradeIsFrenzy() ? item.getFrenzyCount(): item.getNormalCount());
			PacketSendUtility.sendPacket(player, new SM_UPGRADE_ARCADE(6, item));
			player.setArcadeUpgradeLevel(1);
		}
	}

	private static class SingletonHolder {
		protected static final ArcadeUpgradeService instance = new ArcadeUpgradeService();
	}
}