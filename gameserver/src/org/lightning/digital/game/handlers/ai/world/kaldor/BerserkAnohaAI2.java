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
package org.lightning.digital.game.handlers.ai.world.kaldor;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author Ritsu
 *
 */
@AIName("berserk_anoha")
public class BerserkAnohaAI2 extends AggressiveNpcAI2 {
	private static final int ELYOS_COMMANDER_ID = 804595;
	private static final int ASMOS_COMMANDER_ID = 804594;
	private static final long COMMANDER_DESPAWN_DELAY = 5 * 60 * 1000;
	private Npc commander;

	@Override
	protected void handleDied() {
		for (final Player player : getOwner().getKnownList().getKnownPlayers().values()) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402504)); // Msg Anoha has been vanquished
		}
		World.getInstance().doOnAllPlayers((Player) -> {
			PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(1402505)); // Msg Anoha died
		});

		switch (getOwner().getAggroList().getMostPlayerDamage().getRace()) {
		case ELYOS:
			this.commander = (Npc) spawn(ELYOS_COMMANDER_ID, getOwner().getX(), getOwner().getY(), getOwner().getZ(),
					(byte) 0); // spawn for elyos
			break;
		case ASMODIANS:
			this.commander = (Npc) spawn(ASMOS_COMMANDER_ID, getOwner().getX(), getOwner().getY(), getOwner().getZ(),
					(byte) 0); // spawn for asmo
			break;
		}
		scheduleDespawnCommander();
		super.handleDied();
	}

	private void scheduleDespawnCommander() {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (commander != null && !commander.getLifeStats().isAlreadyDead()) {
				commander.getController().onDelete();
			}
		}, COMMANDER_DESPAWN_DELAY);
	}
}
