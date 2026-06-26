/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.team2.alliance.events;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamEvent;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceMember;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.common.legacy.PlayerAllianceEvent;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_MEMBER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SHOW_BRAND;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.google.common.base.Preconditions;
import com.google.common.base.Predicate;

/**
 * @author ATracer
 */
public class PlayerDisconnectedEvent implements TeamEvent, Predicate<PlayerAllianceMember> {

	private final PlayerAlliance alliance;
	private final Player disconnected;
	private final PlayerAllianceMember disconnectedMember;

	public PlayerDisconnectedEvent(PlayerAlliance alliance, Player player) {
		this.alliance = alliance;
		this.disconnected = player;
		this.disconnectedMember = alliance.getMember(disconnected.getObjectId());
	}

	/**
	 * Player should be in alliance before disconnection
	 */
	@Override
	public boolean checkCondition() {
		return alliance.hasMember(disconnected.getObjectId());
	}

	@Override
	public void handleEvent() {
		Preconditions.checkNotNull(disconnectedMember, "Disconnected member should not be null");
		Player leader = alliance.getLeaderObject();

		if (disconnected.equals(leader)) {
			alliance.onEvent(new ChangeAllianceLeaderEvent(alliance));
		}

		alliance.apply(this);

		if (alliance.onlineMembers() <= 1) {
			PlayerAllianceService.disband(alliance, false);
		}
		else if (alliance.isInLeague()) {
			alliance.getLeague().broadcast(disconnected);
		}
	}

	@Override
	public boolean apply(PlayerAllianceMember member) {
		Player player = member.getObject();
		if (!disconnected.getObjectId().equals(player.getObjectId())) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_FORCE_HE_BECOME_OFFLINE(disconnected.getName()));
			PacketSendUtility.sendPacket(player, new SM_ALLIANCE_MEMBER_INFO(disconnectedMember, PlayerAllianceEvent.DISCONNECTED));
			PacketSendUtility.sendPacket(player, new SM_ALLIANCE_INFO(alliance));
			PacketSendUtility.sendPacket(player, new SM_SHOW_BRAND(0, 0, alliance.isInLeague()));
		}
		return true;
	}

}