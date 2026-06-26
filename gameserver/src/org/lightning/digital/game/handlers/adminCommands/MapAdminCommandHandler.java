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

import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.taskmanager.tasks.MovementNotifyTask;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
@AdminCommandName("map")
public class MapAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		WorldMapInstance instance = player.getPosition().getWorldMapInstance();
		if ("freeze".equalsIgnoreCase(params[0])) {
			for (Npc npc : instance.getNpcs())
				npc.getAi2().onGeneralEvent(AIEventType.FREEZE);
			PacketSendUtility.sendMessage(player, "World map is frozen!");
		}
		else if ("unfreeze".equalsIgnoreCase(params[0])) {
			for (Npc npc : instance.getNpcs())
				npc.getAi2().onGeneralEvent(AIEventType.UNFREEZE);
			PacketSendUtility.sendMessage(player, "World map is unfrozen!");
		}
		else if ("stats".equalsIgnoreCase(params[0])) {
			for (String line : MovementNotifyTask.getInstance().dumpBroadcastStats()) 
				PacketSendUtility.sendMessage(player, line);
		}
	}

}
