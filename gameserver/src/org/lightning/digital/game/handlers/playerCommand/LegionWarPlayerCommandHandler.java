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
package org.lightning.digital.game.handlers.playerCommand;

import org.lightning.digital.game.engines.commands.player.GeneralPlayerCommandHandler;
import org.lightning.digital.game.engines.commands.player.PlayerCommandName;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.custom.legionwars.LegionWarsService;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("legionwar")
public class LegionWarPlayerCommandHandler extends GeneralPlayerCommandHandler {
	
	private static final String SYNTAX = "Syntax:\n .legionwar start <legion_name>\n.legionwar end <legion_name>";

	@Override
	public void execute(Player player, String... params) {
		if(!player.isLegionMember()) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Команда доступна только для легатов легионов.", "The command is only available to legates of legions.");
			return;
		}
		Legion legion = player.getLegion();
		if(LegionService.getInstance().getLegionBGeneral(legion.getLegionId()) != player.getObjectId()) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Команда доступна только для легатов легионов.", "The command is only available to legates of legions.");
			return;
		}
		if(params.length < 2) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, SYNTAX);
			return;
		}
		String command = params[0];
		if(command.equalsIgnoreCase("start")) {
			String enemyLegionName = params[1];
			Legion enemyLegion = LegionService.getInstance().getLegion(enemyLegionName);
			if(enemyLegion == null) {
				TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Легион с именем " + enemyLegionName + " не найден.", "A Legion named " + enemyLegionName + " was not found.");
				return;
			}
			if(enemyLegion.getLegionName().equals(legion.getLegionName())) {
				TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Вы не можете объявить войну своему легиону.", "You can't declare war on your Legion.");
				return;
			}
			if(legion.isInWar(enemyLegion.getLegionId())) {
				TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Вы уже воюете с легионом "+enemyLegionName+".", "You are already at war with the Legion" + enemyLegionName + ".");
				return;
			}
			LegionWarsService.getInstance().declareWar(player, legion, enemyLegion);
		}
		else if(command.equalsIgnoreCase("end")) {
			String enemyLegionName = params[1];
			Legion enemyLegion = LegionService.getInstance().getLegion(enemyLegionName);
			if(enemyLegion == null) {
				TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Легион с именем " + enemyLegionName + " не найден.", "A Legion named " + enemyLegionName + " was not found.");
				return;
			}
			if(enemyLegion.getLegionName().equals(legion.getLegionName())) {
				TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Хорошо подумал?", "Good thinking?");
				return;
			}
			if(!legion.isInWar(enemyLegion.getLegionId())) {
				TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "You are not at war with the Legion" + enemyLegionName + ".", "You are not at war with the Legion" + enemyLegionName + ".");
				return;
			}
			LegionWarsService.getInstance().finishWar(legion, enemyLegion);
		}	
	}

}
