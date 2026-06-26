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
package org.lightning.digital.game.handlers.events.deathmatch;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.handlers.events.DeathmatchBaseEventHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;

/**
 * @author WeRn
 *
 */
@EventID(10420)
public class Deathmatch8EventHandler extends DeathmatchBaseEventHandler {

	@Override
	public void rewardWinner(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 10, ObjectStatus.WINNER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLooser(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 10, ObjectStatus.LOOSER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLeaver(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 10, ObjectStatus.LEAVER);
		super.endEvent(player);
	}

	@Override
	public void rewardDraw(Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 10, ObjectStatus.DRAW);
		super.endEvent(player);
	}
}
