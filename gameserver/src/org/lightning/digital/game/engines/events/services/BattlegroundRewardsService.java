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
package org.lightning.digital.game.engines.events.services;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.achievements.services.AchievementService;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.templates.battlegroundRewards.BattlegroundReward;
import org.lightning.digital.game.engines.events.templates.battlegroundRewards.BattlegroundRewards;
import org.lightning.digital.game.engines.events.templates.battlegroundRewards.BattlegroundRewardsItem;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemId;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;

/**
 * @author WeRn
 *
 */
public class BattlegroundRewardsService {

	public BattlegroundRewardsService() {
		LoggerManager.info("[BattlegroundRewardsService]: Load service.", LoggerType.EVENT_SYSTEM);
	}
	
	public void onReward(Player player, int rewardId, ObjectStatus status) {
		if(player == null)
			return;
		
		BattlegroundRewards br = DataManager.BATTLEGROUND_REWARDS_DATA.getBattlegroundReward(rewardId);
		if (br != null) {
			BattlegroundReward reward = br.getReward(status);
			if (reward != null) {
				if (reward.getAbyssPoints() > 0)
					AbyssPointsService.getInstance().increase(player, getCountForPremium(player, br, reward.getAbyssPoints()));
				if (reward.getGloryPoints() > 0)
					GloryPointsService.getInstance().increase(player, getCountForPremium(player, br, reward.getGloryPoints()));
				if (reward.getToll() > 0)
					LoggerManager.info("TODO", LoggerType.EVENT_SYSTEM);
				if (reward.getKinah() > 0)
					ItemService.addItem(player, ItemId.KINAH.value(), getCountForPremium(player, br, (int) reward.getKinah()));
				if (reward.getScore() > 0)
					AchievementService.getInstance().addPlayerScore(player.getObjectId(), getCountForPremium(player, br, reward.getScore()));
				if (reward.getItems().size() > 0) {
					for (BattlegroundRewardsItem item : reward.getItems()) {
						if (item.getCount() > 0)
							ItemService.addItem(player, item.getId(), getCountForPremium(player, br, item.getCount()));
					}
				}
			}
			else
				LoggerManager.error("No battleground reward for rewardID: " + rewardId + " and ObjectStatus: " + status + " .", LoggerType.EVENT_SYSTEM);
		}
		else
			LoggerManager.error("No battleground reward for rewardID: " + rewardId + ".", LoggerType.EVENT_SYSTEM);
	}
	
	private int getCountForPremium(Player player, BattlegroundRewards rewards, int base) {
		if (player.isPremium() && rewards.isEnabledPremium())
			return Math.round(base * rewards.getPremiumRate());
		else
			return base;
	}
	
	public static final BattlegroundRewardsService getInstance() {
		return SingletonHolder.instance;
	}

	private static class SingletonHolder {

		protected static final BattlegroundRewardsService instance = new BattlegroundRewardsService();
	}
}
