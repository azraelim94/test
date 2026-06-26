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
package org.lightning.digital.game.model.instance.instanceposition;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.teleport.TeleportService2;

/**
 *
 * @author xTz
 */
public class GenerealInstancePosition implements InstancePositionHandler {

	protected int mapId;
	protected int instanceId;

	@Override
	public void initsialize(Integer mapId, int instanceId) {
		this.mapId = mapId;
		this.instanceId = instanceId;
	}

	@Override
	public void port(Player player, int zone, int position) {
		throw new UnsupportedOperationException("Not supported yet.");
	}

	protected void teleport(Player player, float x, float y, float z, byte h) {
		boolean wasDead = player.getLifeStats().isAlreadyDead();
		TeleportService2.teleportTo(player, mapId, instanceId, x, y, z, h);
		if(wasDead) {
			player.getLifeStats().setCurrentHp(player.getLifeStats().getMaxHp());
			player.getLifeStats().setCurrentMp(player.getLifeStats().getMaxMp());
			player.getEffectController().removeEffect(8291); //removing soul sickness
		}
	}
}
