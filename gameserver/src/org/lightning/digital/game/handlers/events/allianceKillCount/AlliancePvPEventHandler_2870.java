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
package org.lightning.digital.game.handlers.events.allianceKillCount;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.handlers.events.AllianceKillCountBaseEventHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author WeRn
 *
 */
@EventID(2870)
public class AlliancePvPEventHandler_2870 extends AllianceKillCountBaseEventHandler {

	protected final int FINISH_KILL_COUNT = 48;
	
	@Override
	public void rewardWinner(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 4, ObjectStatus.WINNER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLooser(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 4, ObjectStatus.LOOSER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLeaver(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 4, ObjectStatus.LEAVER);
		super.endEvent(player);
	}

	@Override
	public void rewardDraw(Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 4, ObjectStatus.DRAW);
		super.endEvent(player);
	}
}
