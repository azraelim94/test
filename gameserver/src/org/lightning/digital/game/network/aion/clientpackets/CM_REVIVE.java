/*
 * This file is part of aion-unique <aion-unique.com>.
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
import org.lightning.digital.game.model.gameobjects.player.ReviveType;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.services.player.PlayerReviveService;

/**
 * @author WeRn
 */
public class CM_REVIVE extends AionClientPacket {

	private int reviveId;

	public CM_REVIVE(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		reviveId = readC();
	}

	protected void runImpl() {
		Player activePlayer = getConnection().getActivePlayer();

		if (!activePlayer.getLifeStats().isAlreadyDead())
			return;

		ReviveType reviveType = ReviveType.getReviveTypeById(reviveId);
		
		switch (reviveType) {
			case BIND_REVIVE:
			case OBELISK_REVIVE:
				if (WorldActionService.getInstance().onRevive(activePlayer, 0))
					return;
				PlayerReviveService.bindRevive(activePlayer);
				break;
			case REBIRTH_REVIVE:
//				if (WorldActionService.getInstance().onReviveRebirth(activePlayer))
//					return;
				PlayerReviveService.rebirthRevive(activePlayer);
				break;
			case ITEM_SELF_REVIVE:
//				if (WorldActionService.getInstance().onReviveItem(activePlayer))
//					return;
				PlayerReviveService.itemSelfRevive(activePlayer);
				break;
			case SKILL_REVIVE:
//				if (WorldActionService.getInstance().onReviveSkills(activePlayer))
//					return;
				PlayerReviveService.skillRevive(activePlayer);
				break;
			case KISK_REVIVE:
//				if (WorldActionService.getInstance().onRevive(activePlayer)) //TODO kisk???
//					return;
				PlayerReviveService.kiskRevive(activePlayer);
				break;
			case INSTANCE_REVIVE:
				if (WorldActionService.getInstance().onRevive(activePlayer, 0))
					return;
				PlayerReviveService.instanceRevive(activePlayer);
				break;
			default:
				break;
		}

	}
}
