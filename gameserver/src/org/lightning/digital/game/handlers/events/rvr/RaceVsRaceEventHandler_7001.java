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
package org.lightning.digital.game.handlers.events.rvr;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;

/**
 * @author WeRn
 *
 */
@EventID(7001)
public class RaceVsRaceEventHandler_7001 extends RaceVsRaceEventHandler_7000 {
	
	protected void startEvent() {
		ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : instance.getPlayersInside()) {
				TranslationService.getInstance().sendTranslationMessage(player, 100020);
			}
			super.spawnEventObject(257004, 188.57457f, 523.3612f, 196.69093f, (byte) 14, 0, 0);
			super.spawnEventObject(257005, 197.5373f, 532.06067f, 196.68738f, (byte) 74, 0, 0);
		}, 5 * 60 * 1000);
	}
}
