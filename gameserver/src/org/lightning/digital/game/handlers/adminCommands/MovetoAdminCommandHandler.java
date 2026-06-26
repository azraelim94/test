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
package org.lightning.digital.game.handlers.adminCommands;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.models.WorldMapType;

/**
 * @author WeRn
 *
 */
@AdminCommandName("moveto")
public class MovetoAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params == null || params.length < 4) {
			PacketSendUtility.sendMessage(player, "syntax //moveto worldId X Y Z");
			return;
		}

		int worldId;
		float x, y, z;

		try {
			worldId = Integer.parseInt(params[0]);
			x = Float.parseFloat(params[1]);
			y = Float.parseFloat(params[2]);
			z = Float.parseFloat(params[3]);
		}
		catch (NumberFormatException e) {
			PacketSendUtility.sendMessage(player, "All the parameters should be numbers");
			return;
		}

		if (WorldMapType.getWorld(worldId) == null) {
			PacketSendUtility.sendMessage(player, "Illegal WorldId %d " + worldId);
		}
		else {
			TeleportService2.teleportTo(player, worldId, x, y, z);
			PacketSendUtility.sendMessage(player, "Teleported to " + x + " " + y + " " + z + " [" + worldId + "]");
		}
	}

}
