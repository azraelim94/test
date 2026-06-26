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

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.CustomSpawnsService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("custom_spawn")
public class CustomSpawnAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if ((params.length < 0) || (params.length < 1)) {
			onFail(player, null);
			return;
		}
		try {
			int spawnId = Integer.parseInt(params[0]);
			org.lightning.digital.game.model.templates.custom_npcs.CustomSpawn spawn = DataManager.CUSTOM_SPAWNS_DATA.getCustomSpawn(spawnId);
			if(spawn == null) {
				PacketSendUtility.sendMessage(player, "There is no custom spawn with id "+spawnId);
				return;
			}
			CustomSpawnsService.getInstance().spawn(spawnId);
			PacketSendUtility.sendMessage(player, "Custom Spawn was spawned successfull!");
		}
		catch(NumberFormatException e) {
			onFail(player, "");
		}
	}

	private void onFail(Player player, String message) {
		PacketSendUtility.sendMessage(player, "syntax //custom_spawn <spawn_id>");
	}
}
