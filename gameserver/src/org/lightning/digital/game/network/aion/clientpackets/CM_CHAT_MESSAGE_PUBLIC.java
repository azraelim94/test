/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 * aion-emu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-emu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.configs.main.AntiHackConfig;
import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.LoggingConfig;
import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.engines.commands.admin.AdminCommandEngine;
import org.lightning.digital.game.engines.commands.player.PlayerCommandEngine;
import org.lightning.digital.game.engines.events.restrictions.RestrictionEventManager;
import org.lightning.digital.game.engines.events.restrictions.models.EventRestrictionType;
import org.lightning.digital.game.model.ChatType;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_MESSAGE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.restrictions.RestrictionsManager;
import org.lightning.digital.game.services.NameRestrictionService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerChatService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.lightning.digital.game.utils.stats.AbyssRankEnum;

import com.aionemu.commons.objects.filter.ObjectFilter;

/**
 * Packet that reads normal chat messages.<br>
 *
 * @author SoulKeeper
 */
public class CM_CHAT_MESSAGE_PUBLIC extends AionClientPacket {

	private ChatType type;
	private String message;

	public CM_CHAT_MESSAGE_PUBLIC(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		type = ChatType.getChatTypeByInt(readC());
		message = readS();
	}

	@Override
	protected void runImpl() {

		final Player player = getConnection().getActivePlayer();
		
		if(player.getPlayerAccount().isHacked() && !AntiHackConfig.HDD_SERIAL_HACKED_ACCOUNTS_ALLOW_CHATMESSAGES) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_L2AUTH_S_KICKED_DOUBLE_LOGIN);
			PacketSendUtility.sendMessage(player, "Account hacking attempt detected. You can't use this function. Please, contact your server support.");
			return;
		}
		
		if(WorldActionService.getInstance().handleChatMessage(player, message))
			return;

		if (PlayerCommandEngine.getInstance().handleCommand(player, message)) {
			return;
		}
		
		if (AdminCommandEngine.getInstance().handleCommand(player, message)) {
			return;
		}

		message = NameRestrictionService.filterMessage(message);

		if (LoggingConfig.LOG_CHAT)
			PlayerChatService.chatLogging(player, type, message);

		if (RestrictionsManager.canChat(player) && !PlayerChatService.isFlooding(player)) {
			switch (this.type) {
				case GROUP:
					if (!player.isInTeam())
						return;
					if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.GROUP_CHAT))
						return;
					broadcastToGroupMembers(player);
					break;
				case ALLIANCE:
					if (!player.isInAlliance2())
						return;
					if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.GROUP_CHAT))
						return;
					broadcastToAllianceMembers(player);
					break;
				case GROUP_LEADER:
					if (!player.isInTeam())
						return;
					if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.GROUP_CHAT))
						return;
					// Alert must go to entire group or alliance.
					if (player.isInGroup2())
						broadcastToGroupMembers(player);
					else
						broadcastToAllianceMembers(player);
					break;
				case LEGION:
					if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.LEGION_CHAT))
						return;
					
					if (player.isBandit()) {
						TranslationService.getInstance().sendColorMessage(player, Color.RED, "В режиме бандита запрещен чат легиона.", "Legion chat is not allowed in bandit mode.");
						return;
					}
					broadcastToLegionMembers(player);
					break;
				case LEAGUE:
				case LEAGUE_ALERT:
					if (!player.isInLeague()) {
						return;
					}
					if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.GROUP_CHAT))
						return;
					broadcastToLeagueMembers(player);
					break;
				case NORMAL:
				case SHOUT:
					if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.PUBLIC_CHAT))
						return;
					if (player.isGM()) {
						broadcastFromGm(player);
					}
					else {
						if (CustomConfig.SPEAKING_BETWEEN_FACTIONS  || WorldActionService.getInstance().isSpeakingBetweenFactionsEnabled(player)) {
							broadcastToNonBlockedPlayers(player);
						}
						else {
							broadcastToNonBlockedRacePlayers(player);
						}
					}
					break;
				case COMMAND:
					if (player.getAbyssRank().getRank() == AbyssRankEnum.COMMANDER || player.getAbyssRank().getRank() == AbyssRankEnum.SUPREME_COMMANDER) {
						broadcastFromCommander(player);
					}
					if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.GROUP_CHAT))
						return;
					break;
				default:
					if (player.isGM()) {
						broadcastFromGm(player);
					}
					else {
						AuditLogger.info(player, String.format("Send message type %s. Message: %s", type, message));
					}
					break;
			}
		}
	}

	private void broadcastFromCommander(final Player player) {
		final int senderRace = player.getRace().getRaceId();
		PacketSendUtility.broadcastPacket(player, new SM_MESSAGE(player, message, type), true, new ObjectFilter<Player>() {
			@Override
			public boolean acceptObject(Player object) {
				if (object.isGM())
					return true;
				else if (senderRace != object.getRace().getRaceId() && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE)
					return false;
				else
					return true;
			}

		});
	}
	/**
	 * Sends message to all players from admin
	 *
	 * @param player
	 */
	private void broadcastFromGm(final Player player) {
		PacketSendUtility.broadcastPacket(player, new SM_MESSAGE(player, message, type), true);
	}

	/**
	 * Sends message to all players that are not in blocklist
	 *
	 * @param player
	 */
	private void broadcastToNonBlockedPlayers(final Player player) {
		PacketSendUtility.broadcastPacket(player, new SM_MESSAGE(player, message, type), true, new ObjectFilter<Player>() {

			@Override
			public boolean acceptObject(Player object) {
				return !object.getBlockList().contains(player.getObjectId());
			}

		});
	}

	/**
	 * Sends message to races members (other race will receive an unknown message)
	 *
	 * @param player
	 */
	private void broadcastToNonBlockedRacePlayers(final Player player) {
		final int senderRace = player.getRace().getRaceId();
		PacketSendUtility.broadcastPacket(player, new SM_MESSAGE(player, message, type), true, new ObjectFilter<Player>() {

			@Override
			public boolean acceptObject(Player object) {
				return ((senderRace == object.getRace().getRaceId() && !object.getBlockList().contains(player.getObjectId())) || object.isGM());
			}

		});
		PacketSendUtility.broadcastPacket(player, new SM_MESSAGE(player, "Unknow Message", type), false, new ObjectFilter<Player>() {

			@Override
			public boolean acceptObject(Player object) {
				return senderRace != object.getRace().getRaceId() && !object.getBlockList().contains(player.getObjectId()) && !object.isGM();
			}

		});
	}

	/**
	 * Sends message to all group members (regular player group, or alliance
	 * sub-group Error 105, random value for players to report. Should never
	 * happen.
	 *
	 * @param player
	 */
	private void broadcastToGroupMembers(final Player player) {
		if (player.isInTeam()) {
			player.getCurrentGroup().sendPacket(new SM_MESSAGE(player, message, type));
		}
		else {
			PacketSendUtility.sendMessage(player, "You are not in an alliance or group. (Error 105)");
		}
	}

	/**
	 * Sends message to all alliance members
	 *
	 * @param player
	 */
	private void broadcastToAllianceMembers(final Player player) {
		player.getPlayerAlliance2().sendPacket(new SM_MESSAGE(player, message, type));
	}

	/**
	 * Sends message to all league members
	 *
	 * @param player
	 */
	private void broadcastToLeagueMembers(final Player player) {
		player.getPlayerAlliance2().getLeague().sendPacket(new SM_MESSAGE(player, message, type));
	}

	/**
	 * Sends message to all legion members
	 *
	 * @param player
	 */
	private void broadcastToLegionMembers(final Player player) {
		if (player.isLegionMember()) {
			PacketSendUtility.broadcastPacketToLegion(player.getLegion(), new SM_MESSAGE(player, message, type));
		}
	}

}