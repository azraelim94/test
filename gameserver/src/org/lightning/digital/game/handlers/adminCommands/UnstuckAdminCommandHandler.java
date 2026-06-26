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
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("unstuck")
public class UnstuckAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		VisibleObject target = player.getTarget();
		if(target == null || !(target instanceof Player)) {
			PacketSendUtility.sendMessage(player, "You should select a player first");
			TeleportService2.moveToBindLocation(player, true);
			PacketSendUtility.sendMessage(player, player.getName()+" unstucked successfull");
			return;
		}
		Player targetPlayer = (Player) target;
		if (targetPlayer.isInPrison()) {
			PacketSendUtility.sendMessage(player, "You can't use the unstuck command when target are in Prison");
			return;
		}

		TeleportService2.moveToBindLocation(targetPlayer, true);
		PacketSendUtility.sendMessage(player, targetPlayer.getName()+" unstucked successfull");
	}

}
