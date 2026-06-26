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
package org.lightning.digital.game.model.team2.alliance;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.events.restrictions.RestrictionEventManager;
import org.lightning.digital.game.engines.events.restrictions.models.EventRestrictionType;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.alliance.callback.AddPlayerToAllianceCallback;
import org.lightning.digital.game.model.team2.alliance.callback.PlayerAllianceCreateCallback;
import org.lightning.digital.game.model.team2.alliance.callback.PlayerAllianceDisbandCallback;
import org.lightning.digital.game.model.team2.alliance.events.AllianceDisbandEvent;
import org.lightning.digital.game.model.team2.alliance.events.AssignViceCaptainEvent;
import org.lightning.digital.game.model.team2.alliance.events.AssignViceCaptainEvent.AssignType;
import org.lightning.digital.game.model.team2.alliance.events.ChangeAllianceLeaderEvent;
import org.lightning.digital.game.model.team2.alliance.events.ChangeAllianceLootRulesEvent;
import org.lightning.digital.game.model.team2.alliance.events.ChangeMemberGroupEvent;
import org.lightning.digital.game.model.team2.alliance.events.CheckAllianceReadyEvent;
import org.lightning.digital.game.model.team2.alliance.events.PlayerAllianceInvite;
import org.lightning.digital.game.model.team2.alliance.events.PlayerAllianceLeavedEvent;
import org.lightning.digital.game.model.team2.alliance.events.PlayerAllianceUpdateEvent;
import org.lightning.digital.game.model.team2.alliance.events.PlayerConnectedEvent;
import org.lightning.digital.game.model.team2.alliance.events.PlayerDisconnectedEvent;
import org.lightning.digital.game.model.team2.alliance.events.PlayerEnteredEvent;
import org.lightning.digital.game.model.team2.common.events.PlayerLeavedEvent.LeaveReson;
import org.lightning.digital.game.model.team2.common.events.ShowBrandEvent;
import org.lightning.digital.game.model.team2.common.events.TeamCommand;
import org.lightning.digital.game.model.team2.common.events.TeamKinahDistributionEvent;
import org.lightning.digital.game.model.team2.common.legacy.LootGroupRules;
import org.lightning.digital.game.model.team2.common.legacy.PlayerAllianceEvent;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUESTION_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.restrictions.RestrictionsManager;
import org.lightning.digital.game.services.AutoGroupService;
import org.lightning.digital.game.services.VortexService;
import org.lightning.digital.game.tasks.OfflinePlayerAllianceCheckerTask;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Preconditions;

/**
 * @author ATracer
 * @modified WeRn
 */
public class PlayerAllianceService {

	private static final Logger log = LoggerFactory.getLogger(PlayerAllianceService.class);
	private static final Map<Integer, PlayerAlliance> alliances = new ConcurrentHashMap<>();
	private static final AtomicBoolean offlineCheckStarted = new AtomicBoolean();
	
	private static final Set<AddPlayerToAllianceCallback> addPlToAlCallbacks = Collections.synchronizedSet(new HashSet<AddPlayerToAllianceCallback>());
	private static final Set<PlayerAllianceDisbandCallback> playerAlDisbandCallbacks = Collections.synchronizedSet(new HashSet<PlayerAllianceDisbandCallback>());
	private static final Set<PlayerAllianceCreateCallback> playerAlCreateCallbacks = Collections.synchronizedSet(new HashSet	<PlayerAllianceCreateCallback>());

	public static final void inviteToAlliance(final Player inviter, Player invited) {
		if (canInvite(inviter, invited)) {
			PlayerGroup playerGroup = invited.getPlayerGroup2();

			if (playerGroup != null) {
				Player leader = playerGroup.getLeaderObject();
				if (!leader.equals(invited)) {
					PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_FORCE_INVITE_PARTY_HIM(invited.getName(), leader.getName()));
					PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_FORCE_INVITE_PARTY(leader.getName(), playerGroup.getMembers().size()));
					invited = leader;
				}
				else {
					PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_PARTY_ALLIANCE_INVITED_HIS_PARTY(invited.getName()));
				}
			}
			else {
				PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_FORCE_INVITED_HIM(invited.getName()));
			}

			PlayerAllianceInvite invite = new PlayerAllianceInvite(inviter, invited);
			if (invited.getResponseRequester().putRequest(SM_QUESTION_WINDOW.STR_PARTY_ALLIANCE_DO_YOU_ACCEPT_HIS_INVITATION, invite)) {
				PacketSendUtility.sendPacket(invited, new SM_QUESTION_WINDOW(SM_QUESTION_WINDOW.STR_PARTY_ALLIANCE_DO_YOU_ACCEPT_HIS_INVITATION, 0, 0, inviter.getName()));
			}
		}
	}

	public static final boolean canInvite(Player inviter, Player invited) {
		if (RestrictionEventManager.getInstance().isRestricted(inviter, invited, EventRestrictionType.INVITE_ALLIANCE)) {
			return false;
		}
		
		if (inviter.isInInstance()) {
			if (AutoGroupService.getInstance().isAutoInstance(inviter.getInstanceId())) {
				PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_CANT_INVITE_PARTY_COMMAND);
				return false;
			}
		}
		if (invited.isInInstance()) {
			if (AutoGroupService.getInstance().isAutoInstance(invited.getInstanceId())) {
				PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_CANT_INVITE_PARTY_COMMAND);
				return false;
			}
		}
		PlayerAlliance alliance = inviter.getPlayerAlliance2();
		if (alliance != null && alliance.getTeamType().isDefence()) {
			if (invited.isInTeam()) {
				for (Player tm : invited.getCurrentTeam().getMembers()) {
					if (tm.isInInstance()) {
						// You cannot invite the player to the force as the group leader of the player is in an Instanced Zone.
						PacketSendUtility.sendPacket(inviter, new SM_SYSTEM_MESSAGE(1400128));
						return false;
					}
					else if (!VortexService.getInstance().isInsideVortexZone(tm)) {
						// TODO: chk on retail
						PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_PARTY_ALLIANCE_CANT_INVITE_WHEN_HE_IS_ASKED_QUESTION(tm.getName()));
						return false;
					}
				}
			}
			else if (!VortexService.getInstance().isInsideVortexZone(invited)) {
				// You cannot invite someone in a different area.
				PacketSendUtility.sendPacket(inviter, new SM_SYSTEM_MESSAGE(1401527));
				return false;
			}
		}
		return RestrictionsManager.canInviteToAlliance(inviter, invited);
	}

	public static final PlayerAlliance createAlliance(Player leader, Player invited, TeamType type) {
		playerAlCreateCallbacks.stream().forEach(cb -> cb.onBeforeAllianceCreate(leader));
		PlayerAlliance newAlliance = new PlayerAlliance(new PlayerAllianceMember(leader), type);
		alliances.put(newAlliance.getTeamId(), newAlliance);
		addPlayer(newAlliance, leader);
		addPlayer(newAlliance, invited);
		if (offlineCheckStarted.compareAndSet(false, true)) {
			initializeOfflineCheck();
		}
		playerAlCreateCallbacks.stream().forEach(cb -> cb.onAfterAllianceCreate(leader));
		return newAlliance;
	}
	
    public static Set<PlayerAllianceCreateCallback> getAllianceCreateCallbacks() {
    	return playerAlCreateCallbacks;
     }

	private static void initializeOfflineCheck() {
		ThreadPoolManager.getInstance().scheduleAtFixedRate(new OfflinePlayerAllianceCheckerTask(), 1000, 30 * 1000);
	}


	public static final void addPlayerToAlliance(PlayerAlliance alliance, Player invited) {
		addPlToAlCallbacks.stream().forEach(cb -> cb.onBeforePlayerAddToAlliance(alliance, invited));
		alliance.addMember(new PlayerAllianceMember(invited));
		addPlToAlCallbacks.stream().forEach(cb -> cb.onAfterPlayerAddToAlliance(alliance, invited));
	}
	
	public static Set<AddPlayerToAllianceCallback> getAddPlayerToAllianceCallbacks() {
		return addPlToAlCallbacks;
	}

	/**
	 * Change alliance's loot rules and notify team members
	 */
	public static final void changeGroupRules(PlayerAlliance alliance, LootGroupRules lootRules) {
		alliance.onEvent(new ChangeAllianceLootRulesEvent(alliance, lootRules));
	}

	/**
	 * Player entered world - search for non expired alliance
	 */
	public static final void onPlayerLogin(Player player) {
		for (PlayerAlliance alliance : alliances.values()) {
			PlayerAllianceMember member = alliance.getMember(player.getObjectId());
			if (member != null) {
				alliance.onEvent(new PlayerConnectedEvent(alliance, player));
			}
		}
	}

	/**
	 * Player leaved world - set last online on member
	 */
	public static final void onPlayerLogout(Player player) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		if (alliance != null) {
			PlayerAllianceMember member = alliance.getMember(player.getObjectId());
			member.updateLastOnlineTime();
			alliance.onEvent(new PlayerDisconnectedEvent(alliance, player));
		}
	}

	/**
	 * Update alliance members to some event of player
	 */
	public static final void updateAlliance(Player player, PlayerAllianceEvent allianceEvent) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		if (alliance != null) {
			alliance.onEvent(new PlayerAllianceUpdateEvent(alliance, player, allianceEvent));
		}
	}

	public static final void updateAllianceEffects(Player player, int slot) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		if (alliance != null) {
			alliance.onEvent(new PlayerAllianceUpdateEvent(alliance, player, PlayerAllianceEvent.UPDATE_EFFECTS, slot));
		}
	}

	/**
	 * Add player to alliance
	 */
	public static final void addPlayer(PlayerAlliance alliance, Player player) {
		Preconditions.checkNotNull(alliance, "Alliance should not be null");
		alliance.onEvent(new PlayerEnteredEvent(alliance, player));
	}

	/**
	 * Remove player from alliance (normal leave, or kick offline player)
	 */
	public static final void removePlayer(Player player) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		if (alliance != null) {
			if (alliance.getTeamType().isDefence()) {
				VortexService.getInstance().removeDefenderPlayer(player);
			}
			alliance.onEvent(new PlayerAllianceLeavedEvent(alliance, player));
		}
	}

	/**
	 * Remove player from alliance (ban)
	 */
	public static final void banPlayer(Player bannedPlayer, Player banGiver) {
		Preconditions.checkNotNull(bannedPlayer, "Banned player should not be null");
		Preconditions.checkNotNull(banGiver, "Bangiver player should not be null");
		PlayerAlliance alliance = banGiver.getPlayerAlliance2();
		if (alliance != null) {
			if (!alliance.isLeader(banGiver)) {
			   PacketSendUtility.sendPacket(banGiver, SM_SYSTEM_MESSAGE.STR_FORCE_ONLY_LEADER_CAN_BANISH);
			   return;
			}
			if (alliance.getTeamType().isDefence()) {
				VortexService.getInstance().removeDefenderPlayer(bannedPlayer);
			}
			PlayerAllianceMember bannedMember = alliance.getMember(bannedPlayer.getObjectId());
			if (bannedMember != null) {
				alliance.onEvent(new PlayerAllianceLeavedEvent(alliance, bannedMember.getObject(), LeaveReson.BAN, banGiver
						.getName()));
			}
			else {
				log.warn("TEAM2: banning player not in alliance {}", alliance.onlineMembers());
			}
		}
	}

	/**
	 * Disband alliance after minimum of members has been reached
	 */
	public static void disband(PlayerAlliance alliance, boolean onBefore) {
		playerAlDisbandCallbacks.stream().forEach(cb -> cb.onBeforeAllianceDisband(alliance, onBefore));
		Preconditions.checkState(alliance.onlineMembers() <= 1, "Can't disband alliance with more than one online member");
		alliance.onEvent(new AllianceDisbandEvent(alliance));
		alliances.remove(alliance.getTeamId());
		playerAlDisbandCallbacks.stream().forEach(cb -> cb.onAfterAllianceDisband(alliance, onBefore));
	}
	
	public static Set<PlayerAllianceDisbandCallback> getAllianceDisbandCallbacks() {
		return playerAlDisbandCallbacks;
	}

	public static void changeLeader(Player player) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		if (alliance != null) {
			alliance.onEvent(new ChangeAllianceLeaderEvent(alliance, player));
		}
	}

	/**
	 * Change vice captain position of player (promote, demote)
	 */
	public static void changeViceCaptain(Player player, AssignType assignType) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		if (alliance != null) {
			alliance.onEvent(new AssignViceCaptainEvent(alliance, player, assignType));
		}
	}

	public static final PlayerAlliance searchAlliance(Integer playerObjId) {
		for (PlayerAlliance alliance : alliances.values()) {
			if (alliance.hasMember(playerObjId)) {
				return alliance;
			}
		}
		return null;
	}

	/**
	 * Move members between alliance groups
	 */
	public static void changeMemberGroup(Player player, int firstPlayer, int secondPlayer, int allianceGroupId) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		Preconditions.checkNotNull(alliance, "Alliance should not be null for group change");
		if (alliance.isLeader(player) || alliance.isViceCaptain(player)) {
			alliance.onEvent(new ChangeMemberGroupEvent(alliance, firstPlayer, secondPlayer, allianceGroupId));
		}
		else {
			PacketSendUtility.sendMessage(player, "You do not have the authority for that.");
		}
	}

	/**
	 * Check that alliance is ready
	 */
	public static void checkReady(Player player, TeamCommand eventCode) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		if (alliance != null) {
			alliance.onEvent(new CheckAllianceReadyEvent(alliance, player, eventCode));
		}
	}

	/**
	 * Share specific amount of kinah between alliance members
	 */
	public static void distributeKinah(Player player, long amount) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		if (alliance != null) {
			alliance.onEvent(new TeamKinahDistributionEvent<PlayerAlliance>(alliance, player, amount));
		}
	}

	public static void distributeKinahInGroup(Player player, long amount) {
		PlayerAllianceGroup allianceGroup = player.getPlayerAllianceGroup2();
		if (allianceGroup != null) {
			allianceGroup.onEvent(new TeamKinahDistributionEvent<PlayerAllianceGroup>(allianceGroup, player, amount));
		}
	}

	/**
	 * Show specific mark on top of player
	 */
	public static void showBrand(Player player, int targetObjId, int brandId) {
		PlayerAlliance alliance = player.getPlayerAlliance2();
		if (alliance != null) {
			alliance.onEvent(new ShowBrandEvent<PlayerAlliance>(alliance, targetObjId, brandId));
		}
	}

	public static final String getServiceStatus() {
		return "Number of alliances: " + alliances.size();
	}
	
	public static Map<Integer, PlayerAlliance> getAlliances(){
		return alliances;
	}
	
}
