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
package org.lightning.digital.game.tasks;

import org.lightning.digital.game.configs.main.GroupConfig;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.group.PlayerGroupMember;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.model.team2.group.events.PlayerGroupLeavedEvent;
import org.lightning.digital.game.utils.TimeUtil;

import com.google.common.base.Predicate;

/**
 * @author WeRn
 *
 */
public class OfflinePlayerCheckerTask implements Runnable, Predicate<PlayerGroupMember> {

	private PlayerGroup currentGroup;

	@Override
	public void run() {
		for (PlayerGroup group : PlayerGroupService.getGroups().values()) {
			currentGroup = group;
			group.apply(this);
		}
		currentGroup = null;
	}

	@Override
	public boolean apply(PlayerGroupMember member) {
		if (!member.isOnline() && TimeUtil.isExpired(member.getLastOnlineTime() + GroupConfig.GROUP_REMOVE_TIME * 1000)) {
			// TODO LEAVE_TIMEOUT type
			currentGroup.onEvent(new PlayerGroupLeavedEvent(currentGroup, member.getObject()));
		}
		return true;
	}
}
