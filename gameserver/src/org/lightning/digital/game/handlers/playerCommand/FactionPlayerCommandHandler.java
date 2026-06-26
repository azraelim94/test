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

import org.apache.commons.lang3.StringUtils;
import org.lightning.digital.game.configs.main.LoggingConfig;
import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.engines.commands.player.GeneralPlayerCommandHandler;
import org.lightning.digital.game.engines.commands.player.PlayerCommandName;
import org.lightning.digital.game.model.ChatType;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerChatService;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("faction")
public class FactionPlayerCommandHandler extends GeneralPlayerCommandHandler {
	
	private static final String SYNTAX = "Syntax: .faction <message>";

	@Override
	public void execute(Player player, String... params) {
		if (params == null || params.length < 1) {
			TranslationService.getInstance().sendMessage(player, SYNTAX);
			return;
		}

		if (player.getWorldId() == 510010000 || player.getWorldId() == 520010000) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Невозможно использовать в тюрьме.", "You can't talk in Prison.");
			return;
		}
		else if (player.isGagged()) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, "Невозможно использовать при блокировке чата.", "You are gaged, you can't talk.");
			return;
		}

		if (PlayerChatService.isFlooding(player)) {
			return;
		}

		String message = StringUtils.join(params, " ");
		
		if (PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE) {
			World.getInstance().doOnAllPlayers((Player) -> {
				TranslationService.getInstance().sendFactionMessage(player, message);
			});
		}
		else {
			switch(player.getRace()) {
				case ELYOS:
					for (Player i : World.getInstance().getElyosPlayerInside()) {
						if (i.getAccessLevel() > 0) {
							TranslationService.getInstance().sendMessage(i, TranslationService.getInstance().sendRaceAdminMessage(player, message));
						}
						else {
							TranslationService.getInstance().sendMessage(i, TranslationService.getInstance().sendRaceMessage(player, message));
						}
					}
					break;
				case ASMODIANS:
					for (Player i : World.getInstance().getAsmodiansPlayerInside()) {					
						if (i.getAccessLevel() > 0) {
							TranslationService.getInstance().sendMessage(i, TranslationService.getInstance().sendRaceAdminMessage(player, message));
						}
						else {
							TranslationService.getInstance().sendMessage(i, TranslationService.getInstance().sendRaceMessage(player, message));
						}
					}
					break;
			default:
				break;
			}
		}

		if (LoggingConfig.LOG_FACTION) {
			PlayerChatService.chatLogging(player, ChatType.NORMAL, "[Faction Msg] " + message);
		}
	}

}
