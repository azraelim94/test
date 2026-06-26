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
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("ring")
public class RingAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		double direction = Math.toRadians(player.getHeading()) - 0.5f;
		if (direction < 0) {
			direction += 2f;
		}
		float x1 = (float) (Math.cos(Math.PI * direction) * 6);
		float y1 = (float) (Math.sin(Math.PI * direction) * 6);
		PacketSendUtility.sendMessage(player, "center:" + player.getX() + " " + player.getY() + " " + player.getZ());
		PacketSendUtility.sendMessage(player, "p1:" + player.getX() + " " + player.getY() + " " + (player.getZ() + 6f));
		PacketSendUtility.sendMessage(player, "p2:" + (player.getX() + x1) + " " + (player.getY() + y1) + " " + player.getZ());
	}

}
