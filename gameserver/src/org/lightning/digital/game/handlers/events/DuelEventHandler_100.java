/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.events;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.PrivilegesService;

/**
 * @author WeRn
 *
 */
@EventID(100)
public class DuelEventHandler_100 extends GeneralEventHandler {
	
	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		super.removePremiumBuff(player);
	}
	
	@Override
	public void onLeaveEvent(Player player) {
		super.onLeaveEvent(player);
		instance.getRegister().remove(player.getObjectId());
		super.returnPremiumBuff(player);
	}
	
	@Override
	public boolean isSpeakingBetweenFactionsEnabled() {
		return true;
	}
}
