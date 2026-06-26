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

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.engines.commands.admin.AdminCommandName;
import org.lightning.digital.game.engines.commands.admin.GeneralAdminCommandHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.StatOwner;
import org.lightning.digital.game.model.stats.calc.functions.IStatFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatAddFunction;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.services.MotionLoggingService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@AdminCommandName("motion")
public class MotionAdminCommandHandler extends GeneralAdminCommandHandler implements StatOwner {

	@Override
	public void execute(Player player, String... params) {
		if (params.length == 0) {
			PacketSendUtility.sendMessage(player, "syntax: //motion <HELP|analyze|savetosql|advanced|as>");
			return;
		}
		if (params[0].equalsIgnoreCase("help")) {
			PacketSendUtility.sendMessage(player, "syntax: //motion <HELP|analyze|savetosql|advanced|as>");;
			PacketSendUtility.sendMessage(player, "//motion start - starts MotionLoggingService, plus loads data from db");
			PacketSendUtility.sendMessage(player, "//motion advanced - turns on/of advanced logging info");
			PacketSendUtility.sendMessage(player, "//motion as (value) - adds attack speed");
			PacketSendUtility.sendMessage(player, "//motion analyze - creats .txt files in SERVER_DIR/motions with detailed info about motions");
			PacketSendUtility.sendMessage(player, "//motion savetosql - saves content of MotionLoggingService to database");
			PacketSendUtility.sendMessage(player, "//motion createxml - create new_motion_times.xml in static_data/skills");
		}	
		else if (params[0].equalsIgnoreCase("start")) {
			MotionLoggingService.getInstance().start();
			PacketSendUtility.sendMessage(player, "MotionLogginService was started!\nData loaded from DB.");
		}	
		else if (params[0].equalsIgnoreCase("analyze")) {
			MotionLoggingService.getInstance().createAnalyzeFiles();
			PacketSendUtility.sendMessage(player, "Created testing files!");
		}	
		else if (params[0].equalsIgnoreCase("createxml")) {
			MotionLoggingService.getInstance().createFinalFile();
			PacketSendUtility.sendMessage(player, "Created new_motion_times.xml in data/static_data/skills!");
		}
		else if (params[0].equalsIgnoreCase("savetosql")) {
			MotionLoggingService.getInstance().saveToSql();
			PacketSendUtility.sendMessage(player, "MotionLog data saved to sql!");
		}
		else if (params[0].equalsIgnoreCase("advanced")) {
			MotionLoggingService.getInstance().setAdvancedLog((!MotionLoggingService.getInstance().getAdvancedLog()));
			PacketSendUtility.sendMessage(player, "AdvancedLog set to: "+MotionLoggingService.getInstance().getAdvancedLog());
		} 
		else if (params[0].equalsIgnoreCase("as")) {
			int parameter = 10000;
			if (params.length == 2) {
				try {
					parameter = Integer.parseInt(params[1]);
				}
				catch (NumberFormatException e) {
					PacketSendUtility.sendMessage(player, "Parameter should number");
					return;
				}
			}
			this.addAttackSpeed(player, -parameter);
			PacketSendUtility.sendMessage(player, "Attack Speed updated");
		}
		else
			PacketSendUtility.sendMessage(player, "syntax: //motion <HELP|analyze|savetosql|advanced|as>");
	}
	
	private void addAttackSpeed(Player player, int i) {
		if (i == 0) {
			player.getGameStats().endEffect(this);
		}	else {
			List<IStatFunction> modifiers = new ArrayList<IStatFunction>();
			modifiers.add(new StatAddFunction(StatEnum.ATTACK_SPEED, i, true));
			player.getGameStats().endEffect(this);
			player.getGameStats().addEffect(this, modifiers);
		}
	}
}
