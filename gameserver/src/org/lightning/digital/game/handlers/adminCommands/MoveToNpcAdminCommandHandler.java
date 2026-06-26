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
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("movetonpc")
public class MoveToNpcAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		int npcId = 0;
		String message = "";
		try {
			npcId = Integer.valueOf(params[0]);
		}
		catch (ArrayIndexOutOfBoundsException e) {
			PacketSendUtility.sendMessage(player, "syntax //movetonpc <npc_id|npc name>");
		}
		catch (NumberFormatException e) {
			String npcName = "";

			for (int i = 0; i < params.length; i++)
				npcName += params[i] + " ";
			npcName = npcName.substring(0, npcName.length() - 1);

			for (NpcTemplate template : DataManager.NPC_DATA.getNpcData().values()) {
				if (template.getName().equalsIgnoreCase(npcName)) {
					if (npcId == 0) {
						for (Npc npc : player.getPosition().getWorld().getNpcs()) {
							if (npc.getNpcId() == template.getTemplateId()) {
								npcId = template.getTemplateId();
								break;
							}
						}
					}
					else {
						if (message.equals(""))
							message += "Found others (" + npcName + "): \n";
						message += "Id: " + template.getTemplateId() + "\n";
					}
				}
			}
			if (npcId == 0) {
				PacketSendUtility.sendMessage(player, "NPC " + npcName + " cannot be found");
			}
		}

		if (npcId > 0) {
			if (!message.equals(""))
				message = "Teleporting to Npc: " + npcId + "\n" + message;
			else
				message = "Teleporting to Npc: " + npcId;
			PacketSendUtility.sendMessage(player, message);
			TeleportService2.teleportToNpc(player, npcId);
		}
	}

}
