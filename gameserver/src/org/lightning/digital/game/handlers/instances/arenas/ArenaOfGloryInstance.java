/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.instances.arenas;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.playerreward.InstancePlayerReward;
import org.lightning.digital.game.model.instance.playerreward.PvPArenaPlayerReward;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 *
 * @author xTz
 */
@InstanceID(300550000)
public class ArenaOfGloryInstance extends PvPArenaInstance {

	@Override
	public void onInstanceCreate(WorldMapInstance instance) {
		killBonus = 1000;
		deathFine = -200;
		super.onInstanceCreate(instance);
	}

	@Override
	protected void reward() {
		int totalPoints = instanceReward.getTotalPoints();
		int size = instanceReward.getInstanceRewards().size();
		// 100 * (rate * size) * (playerScore / playersScore)
		float totalScoreAP = (59.952f * size) * 100;
		// to do other formula
		float rankingRate = 0;
		if (size > 1) {
			rankingRate = (0.077f * (4 - size));
		}
		float totalRankingAP = 30800 - 30800 * rankingRate;
		for (InstancePlayerReward playerReward : instanceReward.getInstanceRewards()) {
			PvPArenaPlayerReward reward = (PvPArenaPlayerReward) playerReward;
			if (!reward.isRewarded()) {
				float playerRate = 1;
				Player player = instance.getPlayer(playerReward.getOwner());
				if (player != null) {
					playerRate = player.getRates().getGloryRewardRate();
				}
				int score = reward.getScorePoints();
				float scoreRate = ((float) score / (float) totalPoints);
				int rank = instanceReward.getRank(score);
				float percent = reward.getParticipation();
				float generalRate = 0.167f + rank * 0.227f;
				int basicAP = 0;
				float rankingAP = totalRankingAP;
				if (rank > 0) {
					rankingAP = rankingAP - rankingAP * generalRate;
				}
				int scoreAP = (int) (totalScoreAP * scoreRate);
				basicAP *= percent;
				rankingAP *= percent;
				rankingAP *= playerRate;
				reward.setBasicAP(basicAP);
				reward.setRankingAP((int) rankingAP);
				reward.setScoreAP(scoreAP);
				switch (rank) {
					case 0:
						reward.setGloriousInsignia(1);
						reward.setMithrilMedal(5);
						AbyssPointsService.getInstance().increase(player, 1000000);
						ItemService.addItem(player, 186000147, 50); //mythril
						ItemService.addItem(player, 186000096, 30); //platinum
						AchievementEngine.getInstance().onCustomAchievNotify(new AchievementEnv(player, player, 4400), 4400);
						break;
					case 1:
						reward.setGloriousInsignia(1);
						reward.setPlatinumMedal(3);
						AbyssPointsService.getInstance().increase(player, 600000);
						ItemService.addItem(player, 186000147, 24); //mythril
						ItemService.addItem(player, 186000096, 18); //platinum
						break;
					case 2:
						reward.setPlatinumMedal(3);
						AbyssPointsService.getInstance().increase(player, 350000);
						ItemService.addItem(player, 186000147, 14); //mythril
						ItemService.addItem(player, 186000096, 10); //platinum
						break;
					case 3:
						reward.setLifeSerum(1);
						AbyssPointsService.getInstance().increase(player, 100000);
						ItemService.addItem(player, 186000147, 10); //mythril
						ItemService.addItem(player, 186000096, 5); //platinum
						break;
				}
			}
		}
		super.reward();
	}

}
