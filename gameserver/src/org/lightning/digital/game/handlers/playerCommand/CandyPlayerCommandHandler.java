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
import org.lightning.digital.game.services.custom.TranslationService;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("candy")
public class CandyPlayerCommandHandler extends GeneralPlayerCommandHandler {

	private static final String SYNTAX = "Syntax: .candy";
	private static final int COOLDOWN = 3 * 1000;
	private static final String COOLDOWN_VAR = "cm_cd";

	@Override
	public void execute(Player player, String... params) {
		try {
			if (player.isInInstance()) {
				TranslationService.getInstance().sendMessage(player, "Вы не можете использовать эту команду в инстансах.", "You can't use this command in the instances.");
				return;
			}
			if (hasCooldown(player)) {
				TranslationService.getInstance().sendMessage(player, 
						"Команду можно использовать не чаще чем 1 раз в " + (COOLDOWN / 1000) + " сек.",
						"The command can be used no more than 1 time per day" + (COOLDOWN / 1000) + " seconds.");
				return;
			}
			setCooldown(player);
			player.getTransformModel().apply(0);
			TranslationService.getInstance().sendMessage(player, "Морф успешно отменен", "Morph successfully cancelled.");
		} 
		catch (Exception e) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, SYNTAX);
		}
	}
	
	private boolean hasCooldown(Player player) {
		if(player.getVarLong(COOLDOWN_VAR) > System.currentTimeMillis())
			return true;
		return false;
	}
	
	private void setCooldown(Player player) {
		player.setVar(COOLDOWN_VAR, System.currentTimeMillis() + COOLDOWN, false);
	}
}
