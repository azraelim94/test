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
package org.lightning.digital.game.model.actions;

import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.player.InRoll;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.templates.ride.RideInfo;
import org.lightning.digital.game.model.templates.windstreams.WindstreamPath;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 *
 * @author xTz
 */
public class PlayerActions extends CreatureActions {

	public static boolean isInPlayerMode(Player player, PlayerMode mode) {
		switch(mode) {
			case RIDE:
				return player.getRide() != null;
			case IN_ROLL:
				return player.getInRoll() != null;
			case WINDSTREAM:
				return player.getWindstreamPath() != null;
		}
		return false;
	}

	public static void setPlayerMode(Player player, PlayerMode mode, Object obj) {
		switch(mode) {
			case RIDE:
				player.setRide((RideInfo) obj);
				break;
			case IN_ROLL:
				player.setInRoll((InRoll) obj);
				break;
			case WINDSTREAM:
				player.setWindstreamPath((WindstreamPath) obj);
				break;
		}
	}

	public static boolean unsetPlayerMode(Player player, PlayerMode mode) {
		switch (mode) {
			case RIDE:
				RideInfo ride = player.getRide();
				if (ride == null) {
					return false;
				}
				//check for sprinting when forcefully dismounting player
				if (player.isInSprintMode()) {
					if (!player.isInFlyingState())//if player is flying while dismounting, do not start restore task
						player.getLifeStats().triggerFpRestore();
					player.setSprintMode(false);
				}
				player.unsetState(CreatureState.RESTING);
				player.unsetState(CreatureState.FLOATING_CORPSE);
				player.setState(CreatureState.ACTIVE);
				player.setRide(null);
				PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.START_EMOTE2, 0, 0), true);
				PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RIDE_END), true);
								
				player.getGameStats().updateStatsAndSpeedVisually();

				//remove rideObservers
				for (ActionObserver observer : player.getRideObservers()) {
					player.getObserveController().removeObserver(observer);
				}
				player.getRideObservers().clear();
				return true;
			case IN_ROLL:
				if (player.getInRoll() == null) {
					return false;
				}
				player.setInRoll(null);
				return true;
			case WINDSTREAM:
				if (player.getWindstreamPath() == null) {
					return false;
				}
				player.setWindstreamPath(null);
				return true;
			default:
				return false;
		}
	}

}