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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.utils;

import org.lightning.digital.game.engines.ai.event.AIEventType;
import org.lightning.digital.game.engines.zone.models.SiegeZoneInstance;
import org.lightning.digital.game.model.ChatType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.network.aion.serverpackets.SM_MESSAGE;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.knownlist.Visitor;

import com.aionemu.commons.objects.filter.ObjectFilter;

/**
 * This class contains static methods, which are utility methods, all of them are interacting only with objects passed as parameters.<br>
 * These methods could be placed directly into Player class, but we want to keep Player class as a pure data holder.<br>
 *
 * @author Luno
 */
public class PacketSendUtility {

	/**
	 * Global message sending
	 */
	public static void sendMessage(Player player, String msg) {
		sendPacket(player, new SM_MESSAGE(0, null, msg, ChatType.GOLDEN_YELLOW));
	}

	public static void sendWhiteMessage(Player player, String msg) {
		sendPacket(player, new SM_MESSAGE(0, null, msg, ChatType.WHITE));
	}

	public static void sendWhiteMessageOnCenter(Player player, String msg) {
		sendPacket(player, new SM_MESSAGE(0, null, msg, ChatType.WHITE_CENTER));
	}

	public static void sendYellowMessage(Player player, String msg) {
		sendPacket(player, new SM_MESSAGE(0, null, msg, ChatType.YELLOW));
	}

	public static void sendYellowMessageOnCenter(Player player, String msg) {
		sendPacket(player, new SM_MESSAGE(0, null, msg, ChatType.YELLOW_CENTER));
	}

	public static void sendBrightYellowMessage(Player player, String msg) {
		sendPacket(player, new SM_MESSAGE(0, null, msg, ChatType.BRIGHT_YELLOW));
	}

	public static void sendBrightYellowMessageOnCenter(Player player, String msg) {
		sendPacket(player, new SM_MESSAGE(0, null, msg, ChatType.BRIGHT_YELLOW_CENTER));
	}
	
	public static void sendGroupLeaderMessageOnCenter(Player player, String sender, String msg) {
		sendPacket(player, new SM_MESSAGE(1, sender, msg, ChatType.GROUP_LEADER));
	}

	/**
	 * Send packet to this player
	 */
	public static void sendPacket(Player player, AionServerPacket packet) {
		if (player.getClientConnection() != null) {
			player.getClientConnection().sendPacket(packet);
		}
	}

	/**
	 * Broadcast packet to all visible players.
	 *
	 * @param player
	 * @param packet ServerPacket that will be broadcast
	 * @param toSelf true if packet should also be sent to this player
	 */
	public static void broadcastPacket(Player player, AionServerPacket packet, boolean toSelf) {
		if (toSelf)
			sendPacket(player, packet);

		broadcastPacket(player, packet);
	}

	/**
	 * Broadcast packet to players.
	 *
	 * @param player
	 * @param packet ServerPacket that will be broadcast
	 * @param toSelf true if packet should also be sent to this player
	 * @param toTeam true if packet should be sent to this player team or all others w/o team members
	 */
	public static void broadcastPacketTeam(Player player, AionServerPacket packet, boolean toSelf, boolean toTeam) {
		if (toSelf)
			sendPacket(player, packet);

		broadcastTeamPacket(player, packet, toTeam);
	}

	/**
	 * Broadcast packet to Players only in team or all others w/o team members
	 *
	 * @param visibleObject
	 * @param packet
	 * @param toTeam
	 */
	public static void broadcastTeamPacket(final Player visibleObject, final AionServerPacket packet, final boolean toTeam) {
		visibleObject.getKnownList().doOnAllPlayers(new Visitor<Player>() {

			@Override
			public void visit(Player player) {
				if (player.isOnline()) {
					if (toTeam) {
						if (player.isInTeam() && player.getCurrentTeamId() == visibleObject.getCurrentTeamId()) {
							sendPacket(player, packet);
						}
					}
					else if ((!player.isInTeam() || player.getCurrentTeamId() != visibleObject.getCurrentTeamId())) {
						sendPacket(player, packet);
					}
				}
			}

		});
	}

	/**
	 * Broadcast packet to all visible players.
	 *
	 * @param visibleObject
	 * @param packet
	 */
	public static void broadcastPacketAndReceive(VisibleObject visibleObject, AionServerPacket packet) {
		if (visibleObject instanceof Player)
			sendPacket((Player) visibleObject, packet);

		broadcastPacket(visibleObject, packet);
	}

	public static void broadcastPacketAndReceive(Creature creature, AionServerPacket packet, AIEventType et) {
		if (creature instanceof Player)
			sendPacket((Player) creature, packet);

		broadcastPacketAndAIEvent(creature, packet, et);
	}

	/**
	 * Broadcast packet to all Players from knownList of the given visible object.
	 *
	 * @param visibleObject
	 * @param packet
	 */
	public static void broadcastPacket(VisibleObject visibleObject, final AionServerPacket packet) {
		visibleObject.getKnownList().doOnAllPlayers(new Visitor<Player>() {

			@Override
			public void visit(Player player) {
				if (player.isOnline()) {
					sendPacket(player, packet);
				}
			}

		});
	}

	public static void broadcastPacketAndAIEvent(final Creature creature, final AionServerPacket packet, final AIEventType et) {
		creature.getKnownList().doOnAllObjects(new Visitor<VisibleObject>() {

			@Override
			public void visit(VisibleObject object) {
				if (object instanceof Player) {
					Player p = ((Player) object);
					if (p.isOnline()) {
						sendPacket(p, packet);
					}
				}
				else if (et != null && object instanceof Npc) {
					Npc npc = ((Npc) object);
					npc.getAi2().onCreatureEvent(et, creature);
				}
			}

		});
	}

	/**
	 * Broadcasts packet to all visible players matching a filter
	 *
	 * @param player
	 * @param packet ServerPacket to be broadcast
	 * @param toSelf true if packet should also be sent to this player
	 * @param filter filter determining who should be messaged
	 */
	public static void broadcastPacket(Player player, final AionServerPacket packet, boolean toSelf,
									   final ObjectFilter<Player> filter) {
		if (toSelf) {
			sendPacket(player, packet);
		}

		player.getKnownList().doOnAllPlayers(new Visitor<Player>() {

			@Override
			public void visit(Player object) {
				if (filter.acceptObject(object))
					sendPacket(object, packet);
			}

		});
	}

	/**
	 * Broadcasts packet to all Players from knownList of the given visible object within the specified distance in meters
	 *
	 * @param visibleObject
	 * @param packet
	 * @param distance
	 */
	public static void broadcastPacket(final VisibleObject visibleObject, final AionServerPacket packet, final int distance) {
		visibleObject.getKnownList().doOnAllPlayers(new Visitor<Player>() {

			@Override
			public void visit(Player p) {
				if (MathUtil.isIn3dRange(visibleObject, p, distance))
					sendPacket(p, packet);
			}

		});
	}

	/**
	 * Broadcasts packet to ALL players matching a filter
	 *
	 * @param player
	 * @param packet ServerPacket to be broadcast
	 * @param filter filter determining who should be messaged
	 */
	public static void broadcastFilteredPacket(final AionServerPacket packet,
											   final ObjectFilter<Player> filter) {
		World.getInstance().doOnAllPlayers(new Visitor<Player>() {

			@Override
			public void visit(Player object) {
				if (filter.acceptObject(object))
					sendPacket(object, packet);
			}

		});
	}

	/**
	 * Broadcasts packet to all legion members of a legion
	 *
	 * @param legion Legion to broadcast packet to
	 * @param packet ServerPacket to be broadcast
	 */
	public static void broadcastPacketToLegion(Legion legion, AionServerPacket packet) {
		for (Player onlineLegionMember : legion.getOnlineLegionMembers()) {
			sendPacket(onlineLegionMember, packet);
		}
	}

	public static void broadcastPacketToLegion(Legion legion, AionServerPacket packet, int playerObjId) {
		for (Player onlineLegionMember : legion.getOnlineLegionMembers()) {
			if (onlineLegionMember.getObjectId() != playerObjId)
				sendPacket(onlineLegionMember, packet);
		}
	}

	public static void broadcastPacketToZone(SiegeZoneInstance zone, final AionServerPacket packet) {
		zone.doOnAllPlayers(new Visitor<Player>() {

			@Override
			public void visit(Player player) {
				sendPacket(player, packet);

			}

		});
	}

	   public static void sendAnnounceMessage(Player player, String message, ChatType chattype) {
		      sendPacket(player, new SM_MESSAGE(1, (String)null, message, chattype));
		   }

}