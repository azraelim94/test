/**
 * This file is part of aion-unique <aion-unique.smfnew.com>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.services.ArcadeUpgradeService;

/**
 * @author ginho1
 */
public class CM_UPGRADE_ARCADE extends AionClientPacket {

	private int action;
	@SuppressWarnings("unused")
	private int sessionId;

	public CM_UPGRADE_ARCADE(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		action = readC();
		sessionId = readD();
	}

	@Override
	protected void runImpl() {
		Player player = getConnection().getActivePlayer();

		switch(action) {
			case 0://get start upgrade arcade info
				ArcadeUpgradeService.getInstance().startArcadeUpgrade(player);
			break;
			case 1://open upgrade arcade
				ArcadeUpgradeService.getInstance().openArcadeUpgrade(player);
			break;
			case 2://try upgrade arcade
				ArcadeUpgradeService.getInstance().tryArcadeUpgrade(player);
			break;
			case 3://get reward
				ArcadeUpgradeService.getInstance().getReward(player);
			break;
			case 5://get reward list
				ArcadeUpgradeService.getInstance().showRewardList(player);
			break;
		}
	}
}
