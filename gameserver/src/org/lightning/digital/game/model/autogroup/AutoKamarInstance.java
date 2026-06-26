/*
 * This file is part of aion-lightning <aion-lightning.org>.
 * 
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.autogroup;

import java.util.List;
import java.util.stream.Collectors;

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.instancereward.KamarReward;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAY_MOVIE;
import org.lightning.digital.game.services.instance.periodic.KamarBattlefieldService;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 *
 * @author xTz
 */
public class AutoKamarInstance extends AutoInstance {

	@Override
	public AGQuestion addPlayer(Player player, SearchInstance searchInstance) {
		super.writeLock();
		try {
			if (!satisfyTime(searchInstance) || (players.size() >= agt.getPlayerSize())) {
				return AGQuestion.FAILED;
			}
			EntryRequestType ert = searchInstance.getEntryRequestType();
			List<AGPlayer> playersByRace = getAGPlayersByRace(player.getRace());
			if (ert.isGroupEntry()) {
				if (searchInstance.getMembers().size() + playersByRace.size() > 12) {
					return AGQuestion.FAILED;
				}
				for (Player member : player.getPlayerAlliance2().getOnlineMembers()) {
					if (searchInstance.getMembers().contains(member.getObjectId())) {
						players.put(member.getObjectId(), new AGPlayer(player));
					}
				}
			}
			else {
				if (playersByRace.size() >= 12) {
					return AGQuestion.FAILED;
				}
				players.put(player.getObjectId(), new AGPlayer(player));
			}
			return instance != null ? AGQuestion.ADDED : (players.size() == agt.getPlayerSize() ? AGQuestion.READY : AGQuestion.ADDED);
		}
		finally {
			super.writeUnlock();
		}
	}

	@Override
	public void onEnterInstance(Player player) {
		super.onEnterInstance(player);
		List<Player> playersByRace = getPlayersByRace(player.getRace());
		playersByRace.remove(player);

		if (playersByRace.size() == 1 && !playersByRace.get(0).isInAlliance2()) {
			PlayerAlliance alliance = PlayerAllianceService.createAlliance(playersByRace.get(0), player, TeamType.AUTO_ALLIANCE);
			int allianceId = alliance.getObjectId();
			if (!instance.isRegistered(allianceId)) {
				instance.register(allianceId);
			}
		}
		else if (!playersByRace.isEmpty() && playersByRace.get(0).isInAlliance2()) {
			PlayerAllianceService.addPlayer(playersByRace.get(0).getPlayerAlliance2(), player);
		}
		Integer object = player.getObjectId();
		if (!instance.isRegistered(object)) {
			instance.register(object);
		}
		PacketSendUtility.sendPacket(player, new SM_PLAY_MOVIE((byte) 1, 27));
	}

	@Override
	public void onPressEnter(Player player) {
		super.onPressEnter(player);
		KamarBattlefieldService.getInstance().addCooldown(player);
		((KamarReward) instance.getInstanceHandler().getInstanceReward()).portToPosition(player);
	}

	@Override
	public void onLeaveInstance(Player player) {
		super.unregister(player);
		PlayerAllianceService.removePlayer(player);
	}

	private List<AGPlayer> getAGPlayersByRace(Race race) {
		return players.values().stream().filter(pl -> pl.getRace() == race).collect(Collectors.toList());
	}

	private List<Player> getPlayersByRace(Race race) {
		return instance.getPlayersInside().stream().filter(pl -> pl.getRace() == race).collect(Collectors.toList());
	}
}
