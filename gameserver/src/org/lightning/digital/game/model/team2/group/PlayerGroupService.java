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
package org.lightning.digital.game.model.team2.group;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.events.controller.CustomEventPortalController;
import org.lightning.digital.game.engines.events.restrictions.RestrictionEventManager;
import org.lightning.digital.game.engines.events.restrictions.models.EventRestrictionType;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.common.events.PlayerLeavedEvent.LeaveReson;
import org.lightning.digital.game.model.team2.common.events.ShowBrandEvent;
import org.lightning.digital.game.model.team2.common.events.TeamKinahDistributionEvent;
import org.lightning.digital.game.model.team2.common.legacy.GroupEvent;
import org.lightning.digital.game.model.team2.common.legacy.LootGroupRules;
import org.lightning.digital.game.model.team2.group.callback.AddPlayerToGroupCallback;
import org.lightning.digital.game.model.team2.group.callback.PlayerGroupCreateCallback;
import org.lightning.digital.game.model.team2.group.callback.PlayerGroupDisbandCallback;
import org.lightning.digital.game.model.team2.group.events.ChangeGroupLeaderEvent;
import org.lightning.digital.game.model.team2.group.events.ChangeGroupLootRulesEvent;
import org.lightning.digital.game.model.team2.group.events.GroupDisbandEvent;
import org.lightning.digital.game.model.team2.group.events.PlayerConnectedEvent;
import org.lightning.digital.game.model.team2.group.events.PlayerDisconnectedEvent;
import org.lightning.digital.game.model.team2.group.events.PlayerEnteredEvent;
import org.lightning.digital.game.model.team2.group.events.PlayerGroupInvite;
import org.lightning.digital.game.model.team2.group.events.PlayerGroupLeavedEvent;
import org.lightning.digital.game.model.team2.group.events.PlayerGroupStopMentoringEvent;
import org.lightning.digital.game.model.team2.group.events.PlayerGroupUpdateEvent;
import org.lightning.digital.game.model.team2.group.events.PlayerStartMentoringEvent;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUESTION_WINDOW;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.restrictions.RestrictionsManager;
import org.lightning.digital.game.services.AutoGroupService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.tasks.OfflinePlayerCheckerTask;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.idfactory.IDFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Preconditions;

/**
 * @author ATracer
 */
public class PlayerGroupService {

	private static final Logger log = LoggerFactory.getLogger(PlayerGroupService.class);

	private static final Map<Integer, PlayerGroup> groups = new ConcurrentHashMap<>();
	private static final AtomicBoolean offlineCheckStarted = new AtomicBoolean();
	
	private static final Set<AddPlayerToGroupCallback> addPTGCallbacks = Collections.synchronizedSet(new HashSet<AddPlayerToGroupCallback>());
	private static final Set<PlayerGroupDisbandCallback> playerGrpDisbCallbacks = Collections.synchronizedSet(new HashSet<PlayerGroupDisbandCallback>());
	private static final Set<PlayerGroupCreateCallback> playerGrpCreCallbacks = Collections.synchronizedSet(new HashSet<PlayerGroupCreateCallback>());

	public static final void inviteToGroup(final Player inviter, final Player invited) {
		if (canInvite(inviter, invited)) {
			PlayerGroupInvite invite = new PlayerGroupInvite(inviter, invited);
			if (invited.getResponseRequester().putRequest(SM_QUESTION_WINDOW.STR_PARTY_DO_YOU_ACCEPT_INVITATION, invite)) {
				PacketSendUtility.sendPacket(invited, new SM_QUESTION_WINDOW(SM_QUESTION_WINDOW.STR_PARTY_DO_YOU_ACCEPT_INVITATION, 0, 0,
					inviter.getName()));
			}
		}
	}

	public static final boolean canInvite(Player inviter, Player invited) {
		if (RestrictionEventManager.getInstance().isRestricted(inviter, invited, EventRestrictionType.INVITE_GROUP)) {
			return false;
		}
		if (inviter.isInInstance()) {
			if (AutoGroupService.getInstance().isAutoInstance(inviter.getInstanceId())) {
				PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_CANT_INVITE_PARTY_COMMAND);
				return false;
			}
		}
        if (invited.isNewPlayer()) {
            TranslationService.getInstance().sendTranslationMessage(inviter, 100067);
            return false;
          } 
        
		if (invited.isInInstance()) {
			if (AutoGroupService.getInstance().isAutoInstance(invited.getInstanceId())) {
				PacketSendUtility.sendPacket(inviter, SM_SYSTEM_MESSAGE.STR_MSG_INSTANCE_CANT_INVITE_PARTY_COMMAND);
				return false;
			}
		}
		return RestrictionsManager.canInviteToGroup(inviter, invited);
	}

	public static final PlayerGroup createGroup(Player leader, Player invited, TeamType type, int id) {
		playerGrpCreCallbacks.stream().forEach(cb -> cb.onBeforeGroupCreate(leader));
		if (id == 0) {
			id = IDFactory.getInstance().nextId();
		}
		PlayerGroup newGroup = new PlayerGroup(new PlayerGroupMember(leader), type, id);
		groups.put(newGroup.getTeamId(), newGroup);
		addPlayer(newGroup, leader);
		addPlayer(newGroup, invited);
		if (offlineCheckStarted.compareAndSet(false, true)) {
			initializeOfflineCheck();
		}
		playerGrpCreCallbacks.stream().forEach(cb -> cb.onAfterGroupCreate(leader));
		return newGroup;
	}
	
	public static Set<PlayerGroupCreateCallback> getGroupCreateCallbacks() {
		return playerGrpCreCallbacks;
	}

	private static void initializeOfflineCheck() {
		ThreadPoolManager.getInstance().scheduleAtFixedRate(new OfflinePlayerCheckerTask(), 1000, 30 * 1000);
	}

	public static final void addPlayerToGroup(PlayerGroup group, Player invited) {
		addPTGCallbacks.stream().forEach(cb -> cb.onBeforePlayerAddToGroup(group, invited));
		group.addMember(new PlayerGroupMember(invited));
		addPTGCallbacks.stream().forEach(cb -> cb.onAfterPlayerAddToGroup(group, invited));
	}
	
	public static Set<AddPlayerToGroupCallback> getAddPlayerToGroupCallbacks() {
		return addPTGCallbacks;
	}

	/**
	 * Change group's loot rules and notify team members
	 */
	public static final void changeGroupRules(PlayerGroup group, LootGroupRules lootRules) {
		group.onEvent(new ChangeGroupLootRulesEvent(group, lootRules));
	}

	/**
	 * Player entered world - search for non expired group
	 */
	public static final void onPlayerLogin(Player player) {
		for (PlayerGroup group : groups.values()) {
			PlayerGroupMember member = group.getMember(player.getObjectId());
			if (member != null) {
				group.onEvent(new PlayerConnectedEvent(group, player));
			}
		}
	}

	/**
	 * Player leaved world - set last online on member
	 */
	public static final void onPlayerLogout(Player player) {
		PlayerGroup group = player.getPlayerGroup2();
		if (group != null) {
			PlayerGroupMember member = group.getMember(player.getObjectId());
			member.updateLastOnlineTime();
			group.onEvent(new PlayerDisconnectedEvent(group, player));
		}
	}

	/**
	 * Update group members to some event of player
	 */
	public static final void updateGroup(Player player, GroupEvent groupEvent) {
		PlayerGroup group = player.getPlayerGroup2();
		if (group != null) {
			group.onEvent(new PlayerGroupUpdateEvent(group, player, groupEvent));
		}
	}
	
	public static final void updateGroupEffects(Player player, int slot) {
		PlayerGroup group = player.getPlayerGroup2();
		if (group != null) {
			group.onEvent(new PlayerGroupUpdateEvent(group, player, GroupEvent.UPDATE_EFFECTS, slot));
		}
	}

	/**
	 * Add player to group
	 */
	public static final void addPlayer(PlayerGroup group, Player player) {
		Preconditions.checkNotNull(group, "Group should not be null");
		group.onEvent(new PlayerEnteredEvent(group, player));
	}

	/**
	 * Remove player from group (normal leave, or kick offline player)
	 */
	public static final void removePlayer(Player player) {
		PlayerGroup group = player.getPlayerGroup2();
		if (group != null) {
			group.onEvent(new PlayerGroupLeavedEvent(group, player));
		}
	}

	/**
	 * Remove player from group (ban)
	 */
	public static final void banPlayer(Player bannedPlayer, Player banGiver) {
		Preconditions.checkNotNull(bannedPlayer, "Banned player should not be null");
		Preconditions.checkNotNull(banGiver, "Bangiver player should not be null");
		PlayerGroup group = banGiver.getPlayerGroup2();
		if (group != null) {
			if (group.hasMember(bannedPlayer.getObjectId())) {
				group.onEvent(new PlayerGroupLeavedEvent(group, bannedPlayer, LeaveReson.BAN, banGiver.getName()));
			}
			else {
				log.warn("TEAM2: banning player not in group {}", group.onlineMembers());
			}
		}
	}

	/**
	 * Disband group by removing all players one by one
	 */
	public static void disband(PlayerGroup group) {
		playerGrpDisbCallbacks.stream().forEach(cb -> cb.onBeforeGroupDisband(group));
		Preconditions.checkState(group.onlineMembers() <= 1, "Can't disband group with more than one online member");
		groups.remove(group.getTeamId());
		group.onEvent(new GroupDisbandEvent(group));
		playerGrpDisbCallbacks.stream().forEach(cb -> cb.onAfterGroupDisband(group));
	}
	
	public static Set<PlayerGroupDisbandCallback> getGroupDisbandCallbacks() {
		return playerGrpDisbCallbacks;
	}

	/**
	 * Share specific amount of kinah between group members
	 */
	public static void distributeKinah(Player player, long kinah) {
		PlayerGroup group = player.getPlayerGroup2();
		if (group != null) {
			group.onEvent(new TeamKinahDistributionEvent<PlayerGroup>(group, player, kinah));
		}
	}

	/**
	 * Show specific mark on top of player
	 */
	public static void showBrand(Player player, int targetObjId, int brandId) {
		PlayerGroup group = player.getPlayerGroup2();
		if (group != null) {
			group.onEvent(new ShowBrandEvent<PlayerGroup>(group, targetObjId, brandId));
		}
	}

	public static void changeLeader(Player player) {
		PlayerGroup group = player.getPlayerGroup2();
		if (group != null) {
			group.onEvent(new ChangeGroupLeaderEvent(group, player));
		}
	}

	/**
	 * Start mentoring in group
	 */
	public static void startMentoring(Player player) {
		PlayerGroup group = player.getPlayerGroup2();
		if (group != null) {
			group.onEvent(new PlayerStartMentoringEvent(group, player));
		}
	}

	/**
	 * Stop mentoring in group
	 */
	public static void stopMentoring(Player player) {
		PlayerGroup group = player.getPlayerGroup2();
		if (group != null) {
			group.onEvent(new PlayerGroupStopMentoringEvent(group, player));
		}
	}

	public static final void cleanup() {
		log.info(getServiceStatus());
		groups.clear();
	}

	public static final String getServiceStatus() {
		return "Number of groups: " + groups.size();
	}

	public static final PlayerGroup searchGroup(Integer playerObjId) {
		for (PlayerGroup group : groups.values()) {
			if (group.hasMember(playerObjId)) {
				return group;
			}
		}
		return null;
	}
	
	public static Map<Integer, PlayerGroup> getGroups() {
		return groups;
	}
}
