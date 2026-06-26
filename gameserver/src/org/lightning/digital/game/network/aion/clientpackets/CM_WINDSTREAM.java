/**
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser Public License as published by the Free
 * Software Foundation, either version 3 of the License, or (at your option) any
 * later version.
 *
 * aion-lightning is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE. See the GNU Lesser Public License for more details.
 *
 * You should have received a copy of the GNU Lesser Public License along with
 * aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.engines.achievements.AchievementEngine;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.events.restrictions.RestrictionEventManager;
import org.lightning.digital.game.engines.events.restrictions.models.EventRestrictionType;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.actions.PlayerMode;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.gameobjects.state.FlyState;
import org.lightning.digital.game.model.templates.windstreams.WindstreamPath;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_TRANSFORM;
import org.lightning.digital.game.network.aion.serverpackets.SM_WINDSTREAM;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CM_WINDSTREAM extends AionClientPacket {

	private final Logger log = LoggerFactory.getLogger(CM_WINDSTREAM.class);
	int teleportId;
	int distance;
	int state;

	public CM_WINDSTREAM(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected void readImpl() {
		teleportId = readD();
		distance = readD();
		state = readD();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected void runImpl() {
		Player player = getConnection().getActivePlayer();
		
		if(!WorldActionService.getInstance().canUseWindstream(player))
			return;
		
		if (RestrictionEventManager.getInstance().isRestricted(player, EventRestrictionType.WINDSTREAM))
			return;
		
		switch (state) {
			case 0:
			case 4:
			case 7:
			case 8:
				if (state == 0) {
					player.unsetPlayerMode(PlayerMode.RIDE);
				}
				else if (state == 7) { // start boost
					PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.WINDSTREAM_START_BOOST, 0, 0), true);
				}
				else if (state == 8) { // end boost
					PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.WINDSTREAM_END_BOOST, 0, 0), true);
				}
				PacketSendUtility.sendPacket(player, new SM_WINDSTREAM(state, 1));
				break;
			case 1:
				if (player.isInPlayerMode(PlayerMode.WINDSTREAM)) {
					return;
				}
				if (player.isFlying()) {
					player.setPlayerMode(PlayerMode.WINDSTREAM, new WindstreamPath(teleportId, distance));
					player.unsetState(CreatureState.ACTIVE);
					player.unsetState(CreatureState.GLIDING);
					player.setState(CreatureState.FLYING);
					player.unsetFlyState(FlyState.GLIDING);
					player.setFlyState(FlyState.FLYING);
					PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.WINDSTREAM, teleportId, distance), true);
					player.getLifeStats().triggerFpRestore();
					AchievementEngine.getInstance().onEnterWindStream(new AchievementEnv(null, player, 0), teleportId);
					QuestEngine.getInstance().onEnterWindStream(new QuestEnv(null, player, 0, 0), teleportId);
				}
				break;
			case 2:
			case 3: //leaving windstream
				if (!player.isInPlayerMode(PlayerMode.WINDSTREAM)) {
					return;
				}
				player.unsetState(CreatureState.FLYING);
				player.setState(CreatureState.ACTIVE);
				player.unsetFlyState(FlyState.FLYING);
				player.unsetFlyState(FlyState.GLIDING);
				if (state == 2) {
					player.getFlyController().switchToGliding();
				} else 
					player.getGameStats().updateStatsAndSpeedVisually();
				player.unsetPlayerMode(PlayerMode.WINDSTREAM);
				PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, state == 2 ? EmotionType.WINDSTREAM_END
						: EmotionType.WINDSTREAM_EXIT, 0, 0), true);
				if (player.isTransformed()) //send sm_transform if player is transformed
					PacketSendUtility.broadcastPacketAndReceive(player, new SM_TRANSFORM(player));
				PacketSendUtility.sendPacket(player, new SM_WINDSTREAM(state, 1));
				break;
			default:
				log.error("Unknown Windstream state #" + state + " was found!");
		}
	}

}