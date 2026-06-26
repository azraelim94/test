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
package org.lightning.digital.game.model.team2.alliance.events;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceMember;
import org.lightning.digital.game.model.team2.common.events.AlwaysTrueTeamEvent;
import org.lightning.digital.game.model.team2.common.legacy.PlayerAllianceEvent;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_ALLIANCE_MEMBER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_INSTANCE_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SHOW_BRAND;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.google.common.base.Predicate;

/**
 * @author ATracer
 */
public class PlayerConnectedEvent extends AlwaysTrueTeamEvent implements Predicate<PlayerAllianceMember> {

	private final PlayerAlliance alliance;
	private final Player connected;
	private PlayerAllianceMember connectedMember;

	public PlayerConnectedEvent(PlayerAlliance alliance, Player player) {
		this.alliance = alliance;
		this.connected = player;
	}

	@Override
	public void handleEvent() {
		alliance.removeMember(connected.getObjectId());
		connectedMember = new PlayerAllianceMember(connected);
		alliance.addMember(connectedMember);

		PacketSendUtility.sendPacket(connected, new SM_ALLIANCE_INFO(alliance));
		PacketSendUtility
			.sendPacket(connected, new SM_ALLIANCE_MEMBER_INFO(connectedMember, PlayerAllianceEvent.RECONNECT));
		PacketSendUtility.sendPacket(connected, new SM_SHOW_BRAND(0, 0));

		alliance.apply(this);
	}

	@Override
	public boolean apply(PlayerAllianceMember member) {
		Player player = member.getObject();
		if (!connected.getObjectId().equals(player.getObjectId())) {
			PacketSendUtility.sendPacket(player, new SM_ALLIANCE_MEMBER_INFO(connectedMember, PlayerAllianceEvent.RECONNECT));
			PacketSendUtility.sendPacket(player, new SM_INSTANCE_INFO(connected, false, alliance));

			PacketSendUtility.sendPacket(connected, new SM_ALLIANCE_MEMBER_INFO(member, PlayerAllianceEvent.RECONNECT));
		}
		return true;
	}

}
