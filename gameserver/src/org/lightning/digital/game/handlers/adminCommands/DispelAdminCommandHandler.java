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
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("dispel")
public class DispelAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		Player target = null;
		VisibleObject creature = player.getTarget();

		if (creature == null) {
			PacketSendUtility.sendMessage(player, "You should select a target first!");
			return;
		}

		if (creature instanceof Player) {
			target = (Player) creature;
			target.getEffectController().removeAllEffects();
			PacketSendUtility.sendMessage(player, creature.getName() + " had all buff effects dispelled !");
		}
	}

}
