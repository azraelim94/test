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
package org.lightning.digital.game.engines.zone.models;

import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.gameobjects.state.FlyState;
import org.lightning.digital.game.model.templates.zone.ZoneInfo;
import org.lightning.digital.game.model.templates.zone.ZoneType;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.audit.AuditLogger;

/**
 * @author MrPoke
 */
public class FlyZoneInstance extends ZoneInstance {

	public FlyZoneInstance(int mapId, ZoneInfo template) {
		super(mapId, template);
	}

	@Override
	public synchronized boolean onEnter(Creature creature) {
		if (super.onEnter(creature)) {
			creature.setInsideZoneType(ZoneType.FLY);
			return true;
		}
		else {
			return false;
		}
	}

	@Override
	public synchronized boolean onLeave(Creature creature) {
		if (super.onLeave(creature)) {
			creature.unsetInsideZoneType(ZoneType.FLY);
			if (creature instanceof Player) {
				Player player = (Player)creature;
				if (player.isInFlyingState())	{
					if (player.isInGlidingState()) {
						player.unsetFlyState(FlyState.FLYING);
						player.unsetState(CreatureState.FLYING);
						player.getGameStats().updateStatsAndSpeedVisually();
						PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.STOP_FLY, 0, 0), true);
					}
					else {// forcefully end fly
						player.getFlyController().endFly(true);
						AuditLogger.info(player, "On leave Fly zone in fly state!!");
					}
				}
			}
			return true;
		}
		else
			return false;
	}
}
