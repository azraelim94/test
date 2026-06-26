/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.controllers;

import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.actions.PlayerMode;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.gameobjects.state.FlyState;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.restrictions.RestrictionsManager;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer
 */
public class FlyController {

	@SuppressWarnings("unused")
	private static final Logger log = LoggerFactory.getLogger(FlyController.class);

	private static final long FLY_REUSE_TIME = 10000;
	private Player player;
	
	
	public FlyController(Player player) {
		this.player = player;
	}

	/**
	 * 
	 */
	public void onStopGliding() {
		if (player.isInGlidingState()) {
			if (player.isInFlyState(FlyState.FLYING)) {
				player.unsetFlyState(FlyState.GLIDING);
				player.unsetState(CreatureState.GLIDING);
				//PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.STOP_GLIDE, 0, 0), true);
			}
			else {
				player.unsetFlyState(FlyState.GLIDING);
				player.unsetState(CreatureState.GLIDING);
				player.getLifeStats().triggerFpRestore();
				PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.STOP_GLIDE, 0, 0), true);
			}
			player.getGameStats().updateStatsAndSpeedVisually();
		}
	}

	/**
	 * Ends flying 1) by CM_EMOTION (pageDown or fly button press) 2) from server side during teleportation (abyss gates
	 * should not break flying) 3) when FP is decreased to 0
	 */
	public void endFly(boolean forceEndFly) {
		// unset flying and gliding
		if (player.isFlying()) {
			player.unsetFlyState(FlyState.FLYING);
			player.unsetFlyState(FlyState.GLIDING);
			player.unsetState(CreatureState.FLYING);
			player.unsetState(CreatureState.GLIDING);
			player.unsetState(CreatureState.FLOATING_CORPSE);
			player.getGameStats().updateStatsAndSpeedVisually();

			if(forceEndFly)
				PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.LAND, 0, 0), true);
			player.getLifeStats().triggerFpRestore();
		}
	}

	/**
	 * This method is called to start flying (called by CM_EMOTION when pageUp or pressed fly button)
	 */
	public void startFly() {
		if (player.getFlyReuseTime() > System.currentTimeMillis()){
			AuditLogger.info(player, "No Flight Cooldown Hack. Reuse time: "+((player.getFlyReuseTime()-System.currentTimeMillis())/1000));
			return;
		}
		if (!RestrictionsManager.canFly(player))
			return;
		player.setFlyReuseTime(System.currentTimeMillis() + FLY_REUSE_TIME);
		player.setFlyState(FlyState.FLYING);
		player.setState(CreatureState.FLYING);
		if (player.isInPlayerMode(PlayerMode.RIDE)) {
			player.setState(CreatureState.FLOATING_CORPSE);
		}
		player.getLifeStats().triggerFpReduce();
		player.getGameStats().updateStatsAndSpeedVisually();
		
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.FLY, 0, 0), true);
	}

	/**
	 * Switching to glide mode (called by CM_MOVE with VALIDATE_GLIDE movement type) 1) from standing state 2) from flying
	 * state If from stand to glide - start fp reduce + emotions/stats if from fly to glide - only emotions/stats
	 */
	public boolean switchToGliding() {
		if (!player.isInGlidingState()) {
			//check restrictions
			if (!RestrictionsManager.canGlide(player)) {
				return false;
			}
			if (player.getFlyState() == 0) {
				//fly reuse time only if gliding from walking
				if (player.getFlyReuseTime() > System.currentTimeMillis()){
					return false;
				}
				player.setFlyReuseTime(System.currentTimeMillis() + FLY_REUSE_TIME);
				player.getLifeStats().triggerFpReduce();
			}
			player.setFlyState(FlyState.GLIDING);
			player.setState(CreatureState.GLIDING);
			player.getGameStats().updateStatsAndSpeedVisually();
			return true;
		}
		return false;
	}
}
