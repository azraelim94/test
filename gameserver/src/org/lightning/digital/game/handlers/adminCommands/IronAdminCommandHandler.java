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
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.Util;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
@AdminCommandName("iron")
public class IronAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params == null || params.length < 1) {
			PacketSendUtility.sendMessage(player, "syntax //iron <playername>");
			return;
		}

		Player target = World.getInstance().findPlayer(Util.convertName(params[0]));

		if (target == null) {
			PacketSendUtility.sendMessage(player, "Selected player is not online!");
			return;
		}

		TranslationService.getInstance().sendColorMessage(
				player,Color.AIONMIX_GREEN,
				"PLAYER: " + target.getName() + "\n"
				+ "ACCOUNT: " + target.getClientConnection().getAccount().getName() + "\n"
				+ "ACCOUNT ID: " + target.getClientConnection().getAccount().getId() + "\n"
				+ "IP ADRESS: " + target.getClientConnection().getIP()  + "\n"
				+ "HDD SERIAL: " + target.getClientConnection().getHddSerial()  + "\n"
				+ "MAC ADRESS: " + target.getClientConnection().getMacAddress());

		if (params.length < 2)
			return;
		}
	}






