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
package org.lightning.digital.game.utils;

import org.lightning.digital.game.configs.main.PvpServerConfig;

/**
 * @author Alexey
 *
 */
public final class MMRUtil {

	public static int calculateReward(int playerMmr, float playerWinRate, int enemyMmr, BattleResult result)
	{
		int rewardMmr = 1 / (1 + (enemyMmr - playerMmr) / PvpServerConfig.MMR_GAIN_RATIO) ^ 10;
		rewardMmr = (int) (PvpServerConfig.MMR_MAX_POINTS_WIN * (result.getRatio() - rewardMmr));
		return (int) (rewardMmr > 0 ? rewardMmr / playerWinRate : rewardMmr * playerWinRate);
	}
	
	public static enum BattleResult
	{
		WIN(PvpServerConfig.MMR_WIN_RATIO),
		DRAW(PvpServerConfig.MMR_WIN_RATIO),
		DEFEAT(PvpServerConfig.MMR_WIN_RATIO);
		
		float mmrRatio;
		
		private BattleResult(float ratio) {
			this.mmrRatio = ratio;
		}
		
		public float getRatio() {
			return mmrRatio;
		}
	}
}
