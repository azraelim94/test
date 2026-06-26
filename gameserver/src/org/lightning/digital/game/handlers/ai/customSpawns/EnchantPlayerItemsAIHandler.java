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
package org.lightning.digital.game.handlers.ai.customSpawns;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.html.HTMLEngine;
import org.lightning.digital.game.engines.html.handler.HTMLHandler;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;

/**
 * @author WeRn
 *
 */
@AIName("enchant_player_item")
public class EnchantPlayerItemsAIHandler extends NpcAI2 {

	private static final int SPEAK_COOLDOWN_SECONDS = 3;
	private Map<Integer, Long> visitedPlayersCD = new HashMap<Integer, Long>();

	@Override
	protected void handleDialogStart(Player player) {
		if (!canUse(player)) {
			return;
		} else {
			this.visitedPlayersCD.put(player.getObjectId(), System.currentTimeMillis() + SPEAK_COOLDOWN_SECONDS * 1000);
			HTMLHandler handler = HTMLEngine.getInstance().getNotCachedHTMLHandler("player_enchant_novice_items",
					player);
			HTMLEngine.getInstance().sendHandler(player, handler);
			TranslationService.getInstance().sendColorMessage(player, Color.SUCCESFULL,
					"У Вас появилось новое окно действия.", "You have a new action window.", "你有一个新的操作窗口。");
		}
	}

	private boolean canUse(Player player) {
		if (!this.visitedPlayersCD.containsKey(player.getObjectId()))
			return true;
		Long expireTime = this.visitedPlayersCD.get(player.getObjectId());
		if (System.currentTimeMillis() >= expireTime)
			return true;
		else
			return false;
	}
}
