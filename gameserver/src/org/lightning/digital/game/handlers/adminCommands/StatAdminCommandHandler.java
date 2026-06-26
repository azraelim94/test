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

import java.util.TreeSet;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.AbsoluteStatOwner;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.StatOwner;
import org.lightning.digital.game.model.stats.calc.functions.IStatFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatFunctionProxy;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author WeRn
 *
 */
@AdminCommandName("stat")
public class StatAdminCommandHandler extends GeneralAdminCommandHandler {
	
	private static final Logger log = LoggerFactory.getLogger(StatAdminCommandHandler.class);

	@Override
	public void execute(Player player, String... params) {
		if (params.length >= 1) {
			VisibleObject target = player.getTarget();
			if (target == null) {
				PacketSendUtility.sendMessage(player, "No target selected");
				return;
			}
			if (target instanceof Creature) {
				Creature creature = (Creature) target;

				if (params.length == 1) {
					TreeSet<IStatFunction> stats = creature.getGameStats()
							.getStatsByStatEnum(StatEnum.valueOf(params[0]));
					for (IStatFunction stat : stats) {
						PacketSendUtility.sendMessage(player, stat.toString());
					}
				} else if (params.length == 2 && "details".equals(params[1])) {
					TreeSet<IStatFunction> stats = creature.getGameStats()
							.getStatsByStatEnum(StatEnum.valueOf(params[0]));
					for (IStatFunction stat : stats) {
						String details = collectDetails(stat);
						PacketSendUtility.sendMessage(player, details);
						log.info(details);
					}
				} else if (params.length > 0 && "abs".equals(params[0])) {
					if (!(target instanceof Player)) {
						PacketSendUtility.sendMessage(player, "Only players can be selected");
						return;
					}
					if (params.length < 2) {
						PacketSendUtility.sendMessage(player, "Syntax: stat abs [templateId|cancel]");
						return;
					}
					AbsoluteStatOwner absStats = ((Player) target).getAbsoluteStats();
					try {
						Integer templateId = Integer.parseInt(params[1]);
						absStats.setTemplate(templateId);
						absStats.apply();
						if (absStats.isActive()) {
							PacketSendUtility.sendMessage(player, "Successfully applied absolute stats");
						} else {
							PacketSendUtility.sendMessage(player, "No such template exists!");
						}
					} catch (NumberFormatException ex) {
						if (!"cancel".equalsIgnoreCase(params[1])) {
							PacketSendUtility.sendMessage(player, "Not a number");
							return;
						}
						if (!absStats.isActive()) {
							PacketSendUtility.sendMessage(player, "Nothing to cancel");
							return;
						}
						absStats.cancel();
						PacketSendUtility.sendMessage(player, "Successfully canceled absolute stats");
						PacketSendUtility.sendPacket((Player) target, new SM_STATS_INFO((Player) target));
					}
				}
			}
		}
	}

	private String collectDetails(IStatFunction stat) {
		StringBuffer sb = new StringBuffer();
		sb.append(stat.toString() + "\n");
		if (stat instanceof StatFunctionProxy) {
			StatFunctionProxy proxy = (StatFunctionProxy) stat;
			sb.append(" -- " + proxy.getProxiedFunction().toString());
		}
		StatOwner owner = stat.getOwner();
		if (owner instanceof Effect) {
			Effect effect = (Effect) owner;
			sb.append("\n -- skillId: " + effect.getSkillId());
			sb.append("\n -- skillName: " + effect.getSkillName());
		}
		return sb.toString();
	}

}
