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
package org.lightning.digital.game.handlers.ai.instances.katalamBattlefields;


import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.portals.PortalAI2;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.portal.PortalPath;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.teleport.PortalService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Luzien
 */
@AIName("kamar_teleport")
public class KamarTeleportAI2 extends PortalAI2 {

	protected int remainingUses;


	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		remainingUses = 25;
	}

	@Override
	protected void handleUseItemFinish(Player player) {
		if (portalUse != null) {
			PortalPath portalPath = portalUse.getPortalPath(player.getRace());
			if (portalPath != null && checkUsageCount(player)) {
				PortalService.port(portalPath, player, getObjectId());
			}
		}
	}

   private boolean checkUsageCount(Player player) {
	  if (remainingUses <= 0) {
		 PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1500906));
		 return false;
	  }
	  if (--remainingUses == 0)
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1500906));
	  else
		PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1500905, remainingUses));
	  return true;
   }
}