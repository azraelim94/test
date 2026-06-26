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
package org.lightning.digital.game.services.custom;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;

/**
 * @author cheatkiller
 *
 */
public class ForItSelfModeService {
	
	private static List<Integer> hermits = new ArrayList<>();
	
	
	public static boolean isHermit(Player player) {
		return hermits.contains(player.getObjectId());
	}
	
	public static void setHermit(Player player) {
		if (!isHermit(player)) {
			hermits.add(player.getObjectId());
		}
	}
	
	public static void removeHermit(Player player) {
		if (isHermit(player)) {
			if (player.getController().hasTask(TaskId.EVENT_BANDIT)) {
				player.getController().cancelTask(TaskId.EVENT_BANDIT);
			}
			hermits.remove(player.getObjectId());
		}
	}
}
