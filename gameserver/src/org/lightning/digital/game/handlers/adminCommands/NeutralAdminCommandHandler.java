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
import org.lightning.digital.game.network.aion.serverpackets.SM_MOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("neutral")
public class NeutralAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		String help = "Syntax: //neutral < players | npcs | all | cancel >\n"
				+ "Players - You're neutral to Players of both factions.\n"
				+ "Npcs - You're neutral to all Npcs and Monsters.\n"
				+ "All - You're neutral to Players of both factions and all Npcs.\n"
				+ "Cancel - Cancel all. Players and Npcs have default enmity to you.";

		if (params.length != 1) {
			onFail(player, null);
			return;
		}

		String output = "You now appear neutral to " + params[0] + ".";

		int enemyType = player.getAdminEnmity();

		if (params[0].equals("all")) {
			player.setAdminNeutral(3);
			player.setAdminEnmity(0);
		}

		else if (params[0].equals("players")) {
			player.setAdminNeutral(2);
			if (enemyType > 1)
				player.setAdminEnmity(0);
		}

		else if (params[0].equals("npcs")) {
			player.setAdminNeutral(1);
			if (enemyType == 1 || enemyType == 3)
				player.setAdminEnmity(0);
		}

		else if (params[0].equals("cancel")) {
			player.setAdminNeutral(0);
			output = "You appear regular to both Players and Npcs.";
		}

		else if (params[0].equals("help")) {
			PacketSendUtility.sendMessage(player, help);
			return;
		}

		else {
			onFail(player, null);
			return;
		}

		PacketSendUtility.sendMessage(player, output);

		player.clearKnownlist();
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		PacketSendUtility.sendPacket(player, new SM_MOTION(player.getObjectId(), player.getMotions().getActiveMotions()));
		player.updateKnownlist();
	}

	public void onFail(Player player, String message) {
		String syntax = "Syntax: //neutral < players | npcs | all | cancel >\n"
				+ "If you're unsure about what you want to do, type //neutral help";
		PacketSendUtility.sendMessage(player, syntax);
	}

}
