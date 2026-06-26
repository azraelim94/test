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
package org.lightning.digital.game.handlers.ai.portals;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.ActionItemNpcAI2;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.teleport.TeleportService2;


/**
 * @author Ritsu
 *
 */
@AIName("teleportation_device")
public class AbyssalSplinterPortalAI2 extends ActionItemNpcAI2 {

	@Override
	protected void handleUseItemFinish(Player player) {
		Npc npc = getOwner();
		int worldId = npc.getNpcId() == 281905 ? 300220000 : 300600000;
		if(npc.getX() == 302.201f)
			TeleportService2.teleportTo(player, worldId, 294.632f, 732.189f, 215.854f);
		else if(npc.getX() == 334.001f)
			TeleportService2.teleportTo(player, worldId, 338.475f, 701.417f, 215.916f);
		else if(npc.getX() == 362.192f)
			TeleportService2.teleportTo(player, worldId, 373.611f, 739.125f, 215.903f);
	}

}
