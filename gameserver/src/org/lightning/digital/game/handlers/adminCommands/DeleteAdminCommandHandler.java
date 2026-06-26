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

import java.io.IOException;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.Gatherable;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.model.templates.spawns.siegespawns.SiegeSpawnTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("delete")
public class DeleteAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		Npc npc = null;
		Gatherable gather = null;
		SpawnTemplate spawn = null;

		if (player.getTarget() != null && player.getTarget() instanceof Npc)
			npc = (Npc) player.getTarget();

		if (player.getTarget() != null && player.getTarget() instanceof Gatherable)
			gather = (Gatherable) player.getTarget();

		if (npc == null && gather == null) {
			PacketSendUtility.sendMessage(player, "you need to target an Npc or Gatherable type.");
			return;
		}

		if (npc != null)
			spawn = npc.getSpawn();
		else
			spawn = gather.getSpawn();

		if (spawn.hasPool()) {
			PacketSendUtility.sendMessage(player, "Can't delete pooled spawn template");
			return;
		}
		if (spawn instanceof SiegeSpawnTemplate) {
			PacketSendUtility.sendMessage(player, "Can't delete siege spawn template");
			return;
		}

		if (npc != null)
			npc.getController().onDelete();
		else
			gather.getController().onDelete();
		
		try {
			DataManager.SPAWNS_DATA2.saveSpawn(player, (npc != null ? npc : gather), true);
		}
		catch (IOException e) {
			e.printStackTrace();
			PacketSendUtility.sendMessage(player, "Could not remove spawn");
			return;
		}
		PacketSendUtility.sendMessage(player, "Spawn removed");
	}

}
