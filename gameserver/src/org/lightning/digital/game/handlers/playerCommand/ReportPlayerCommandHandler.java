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
import org.lightning.digital.game.engines.html.HTMLEngine;
import org.lightning.digital.game.engines.html.handler.HTMLHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.custom.report.ReportService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
@PlayerCommandName("report")
public class ReportPlayerCommandHandler extends GeneralPlayerCommandHandler {

	private static final String HANDLER = "report";
	private static final String SYNTAX = ".report <target|name>";
	
	@Override
	public void execute(Player player, String... params) {
		try {
			if(!player.isGM() && ReportService.hasCooldown(player)) {
				TranslationService.getInstance().sendMessage(player, ".report можно использовать один раз в 5 минут",
					".report could be used one time per 5 minutes");
				return;
			}
			if(player.getTarget() != null && (player.getTarget() instanceof Player)) {
				Player target = (Player) player.getTarget();
				String targetName = target.getName();
				sendReport(player, targetName);
			}
			else {
				String targetName = params[0];
				sendReport(player, targetName);
			}
		}
		catch(Exception e) {
			PacketSendUtility.sendMessage(player, SYNTAX);
		}
	}
	
	private void sendReport(Player player, String targetName) {
		if(targetName.equals(player.getName())) {
			TranslationService.getInstance().sendMessage(player, "Нельзя отправить репорт на себя", "Can't report yourself");
			return;
		}
		if(HTMLEngine.getInstance().hasHandler(player.getObjectId(), HANDLER)) {
			TranslationService.getInstance().sendMessage(player, "Перед отправкой нового репорта необходимо ответить на предыдущий","You need to answer previous report before sending new one");
			return;
		}
		HTMLHandler handler = HTMLEngine.getInstance().getNotCachedHTMLHandler(HANDLER, targetName);
		HTMLEngine.getInstance().sendHandler(player, handler);
		TranslationService.getInstance().sendMessage(player, "Запрос на репорт отправлен в новом окне голосования", 
			"Report request sent in a new poll window");
	}
}
