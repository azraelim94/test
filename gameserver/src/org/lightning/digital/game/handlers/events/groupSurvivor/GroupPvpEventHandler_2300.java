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
package org.lightning.digital.game.handlers.events.groupSurvivor;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.handlers.events.GroupSurvivorBaseEventHandler;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.skillengine.model.SkillTemplate;


/**
 * @author WeRn
 *
 */
@EventID(2300)
public class GroupPvpEventHandler_2300 extends GroupSurvivorBaseEventHandler {
	
	@Override
	public float getSkillUseCooldownRate(Player player, SkillTemplate template) {
		switch(template.getSkillId()) {
			case 2975:
			case 2976:
			case 2977:
			case 2978:
			case 2979:
			case 2980:
				return 2.5f; //bodyguard
			case 3589:
				return 2.0f; //fear
		}
		return 1f;
	}
}
