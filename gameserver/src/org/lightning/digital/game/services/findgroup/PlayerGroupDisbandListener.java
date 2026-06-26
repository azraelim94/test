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
package org.lightning.digital.game.services.findgroup;

import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.group.callback.PlayerGroupDisbandCallback;

/**
 * @author Rolandas
 */
public class PlayerGroupDisbandListener extends PlayerGroupDisbandCallback {

	@Override
	public void onBeforeGroupDisband(PlayerGroup group) {
		FindGroupService.getInstance().removeFindGroup(group.getRace(), 0, group.getTeamId());
	}

	@Override
	public void onAfterGroupDisband(PlayerGroup group) {
	}
}
