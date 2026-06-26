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
package org.lightning.digital.game.handlers.ai;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DELETE;
import org.lightning.digital.game.network.aion.serverpackets.SM_NPC_INFO;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.knownlist.KnownList.DeleteType;


/**
 * @author Cheatkiller
 *
 */
@AIName("flag")
public class FlagNpcAI2 extends NpcAI2 {
	
	@Override
    protected void handleSpawned() {
		super.handleSpawned();
		getOwner().getPosition().getWorldMapInstance().doOnAllPlayers((p) -> PacketSendUtility.sendPacket(p, new SM_NPC_INFO(getOwner(), p)));
		
    }
	
	@Override
    protected void handleDespawned() {
		super.handleDespawned();
		getOwner().getPosition().getWorldMapInstance().doOnAllPlayers((p) -> PacketSendUtility.sendPacket(p, new SM_DELETE(getOwner(), DeleteType.FLAG)));
		
    }
	
	@Override
	protected void handleCreatureSee(Creature creature) {
		super.handleCreatureSee(creature);
		if(creature instanceof Player) {
			Player player = (Player) creature;
			PacketSendUtility.sendPacket(player, new SM_NPC_INFO(getOwner(), player));
		}
	}
	
	@Override
	public int modifyDamage(Creature creature, int damage) {
		return 1;
	}

}
