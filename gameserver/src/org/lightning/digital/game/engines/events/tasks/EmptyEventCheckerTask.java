/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.engines.events.tasks;

import java.util.Iterator;

import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldMap;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class EmptyEventCheckerTask implements Runnable {

	private WorldMapInstance worldMapInstance;
	private long soloInstanceDestroyTime;
	private static final int SOLO_INSTANCES_DESTROY_DELAY = 10 * 60 * 1000; // 10 minutes

	public EmptyEventCheckerTask(WorldMapInstance worldMapInstance) {
		this.worldMapInstance = worldMapInstance;
		this.soloInstanceDestroyTime = System.currentTimeMillis() + SOLO_INSTANCES_DESTROY_DELAY;
	}

	private boolean canDestroySoloInstance() {
		return System.currentTimeMillis() > this.soloInstanceDestroyTime && !worldMapInstance.isDestroyed();
	}

	private void updateSoloInstanceDestroyTime() {
		this.soloInstanceDestroyTime = System.currentTimeMillis() + SOLO_INSTANCES_DESTROY_DELAY;
	}

	@Override
	public void run() {
		int instanceId = worldMapInstance.getInstanceId();
		int worldId = worldMapInstance.getMapId();
		WorldMap map = World.getInstance().getWorldMap(worldId);
		PlayerGroup registeredGroup = worldMapInstance.getRegisteredGroup();
		if (registeredGroup == null) {
			if (worldMapInstance.playersCount() > 0) {
				updateSoloInstanceDestroyTime();
				return;
			}
			if (worldMapInstance.playersCount() == 0) {
				if (canDestroySoloInstance() || worldMapInstance.isPersonal()) {
					map.removeWorldMapInstance(instanceId);
					EventService.getInstance().destroyInstance(worldMapInstance);
					return;
				}
				else {
					return;
				}
			}
			Iterator<Player> playerIterator = worldMapInstance.playerIterator();
			int mapId = worldMapInstance.getMapId();
			while (playerIterator.hasNext()) {
				Player player = playerIterator.next();
				if (player.isOnline() && player.getWorldId() == mapId)
					return;
			}
			map.removeWorldMapInstance(instanceId);
			EventService.getInstance().destroyInstance(worldMapInstance);
		}
		else if (registeredGroup.size() == 0) {
			map.removeWorldMapInstance(instanceId);
			EventService.getInstance().destroyInstance(worldMapInstance);
		}
	}
}
