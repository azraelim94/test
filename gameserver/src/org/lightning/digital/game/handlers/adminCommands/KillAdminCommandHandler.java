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
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("kill")
public class KillAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params.length > 1) {
			PacketSendUtility.sendMessage(player, "syntax //kill <target | all | <range>>");
			return;
		}

		if (params.length == 0) {
			VisibleObject target = player.getTarget();
			if (target == null) {
				PacketSendUtility.sendMessage(player, "No target selected");
				return;
			}
			if (target instanceof Creature) {
				Creature creature = (Creature) target;
				creature.getController().onAttack(player, creature.getLifeStats().getMaxHp() + 1, true);
			}
		}
		else {
			int range = 0;
			if (params[0].equals("all"))
				range = -1;
			else {
				try {
					range = Integer.parseInt(params[0]);
				}
				catch (NumberFormatException ex) {
					PacketSendUtility.sendMessage(player, "<range> must be a number.");
					return;
				}
			}
			for (VisibleObject obj : player.getKnownList().getKnownObjects().values()) {
				if (obj instanceof Creature) {
					Creature creature = (Creature) obj;
					if (range < 0 || MathUtil.isIn3dRange(player, obj, range))
						creature.getController().onAttack(player, creature.getLifeStats().getMaxHp() + 1, true);
				}
			}
		}
	}

}
