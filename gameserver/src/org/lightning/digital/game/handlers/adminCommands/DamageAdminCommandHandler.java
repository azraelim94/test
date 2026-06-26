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

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("damage")
public class DamageAdminCommandHandler extends GeneralAdminCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		if (params.length > 2)
			onFail(player, null);

		VisibleObject target = player.getTarget();
		if (target == null)
			PacketSendUtility.sendMessage(player, "No target selected");
		else if (target instanceof Creature) {
			Creature creature = (Creature) target;
			int dmg;
			String damageType = "hp";
			boolean isPercent = false;
			if (params[0].equalsIgnoreCase("mp")) {
				damageType = "mp";
			} else if (params[0].equalsIgnoreCase("fp")) {
				damageType = "fp";
			} else if (params[0].equalsIgnoreCase("dp")) {
				damageType = "dp";
			}
			
			if (damageType.equalsIgnoreCase("fp") || damageType.equalsIgnoreCase("dp")) {
				if (!(creature instanceof Player)) {
					onFail(player, null);
					return;
				}
			}
			
			if (!damageType.equalsIgnoreCase("hp") && params.length != 2) {
				onFail(player, null);
				return;
			}
			
			try {
				String percent = params[0];
				if (!damageType.equalsIgnoreCase("hp"))
					percent = params[1];
				Pattern damage = Pattern.compile("([^%]+)%");
				Matcher result = damage.matcher(percent);

				if (result.find()) {
					dmg = Integer.parseInt(result.group(1));
					isPercent = true;
				} else if (damageType.equalsIgnoreCase("hp"))
					dmg = Integer.parseInt(params[0]);
				else
					dmg = Integer.parseInt(params[1]);
				
				if (dmg <= 100)
					isPercent = true;
				
				switch (damageType) {
					case "hp":
						if (isPercent)
							dmg = (int)(dmg / 100f * creature.getLifeStats().getMaxHp());
						creature.getController().onAttack(creature, dmg, true);
						break;
					case "mp":
						if (isPercent)
							dmg = (int)(dmg / 100f * creature.getLifeStats().getMaxMp());
						creature.getLifeStats().reduceMp(dmg);
						break;
					case "fp":
						if (isPercent)
							dmg = (int)(dmg / 100f * creature.getLifeStats().getMaxFp());
						((Player)creature).getLifeStats().reduceFp(dmg);
						break;
					case "dp":
						if (isPercent)
							dmg = (int)(dmg / 100f * 4000f);
						if (dmg > ((Player)creature).getCommonData().getDp())
							dmg = ((Player)creature).getCommonData().getDp();
						((Player)creature).getCommonData().setDp(((Player)creature).getCommonData().getDp() - dmg);
						break;
				}
			}
			catch (Exception ex) {
				onFail(player, null);
			}
		}
	}
	
	private void onFail(Player player, String message) {
		PacketSendUtility.sendMessage(player, "syntax //damage (mp/fp/dp) <dmg | dmg%>"
				+ "\n<dmg> must be a number."
				+ "\n(mp/fp/dp) is optional, leave out to use HP damage"
				+ "\nin case of fp/dp, target must be player!");
	}

}
