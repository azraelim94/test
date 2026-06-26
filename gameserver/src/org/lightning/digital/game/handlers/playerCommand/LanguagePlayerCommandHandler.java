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
@PlayerCommandName("lang")
public class LanguagePlayerCommandHandler extends GeneralPlayerCommandHandler {

	@Override
	public void execute(Player player, String... params) {
		try {
			TranslationService.getInstance().sendChooseLanguageDialog(player);
			TranslationService.getInstance().sendMessage(player,
				"В появившемся окне опроса можно выбрать предпочитаемый игровой язык.",
				"In the survey window that appears, you can select your preferred game language.",
				"在出现的调查窗口中，您可以选择您喜欢的游戏语言。");
		}
		catch(Exception e) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR,
				"Что-то пошло не так, попробуйте еще раз позже.",
				"Something went wrong, try again later.",
				"出了问题，稍后再试。");
		}
	}

}
