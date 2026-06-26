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
package org.lightning.digital.game.world;

import org.lightning.digital.game.engines.events.EventEngine;
import org.lightning.digital.game.engines.events.handler.EventHandler;
import org.lightning.digital.game.engines.instance.InstanceEngine;
import org.lightning.digital.game.engines.instance.handler.InstanceHandler;
import org.lightning.digital.game.world.models.InstanceType;
import org.lightning.digital.game.world.models.WorldMapType;

/**
 * @author WeRn
 */
public class WorldMapInstanceFactory {

	public static WorldMapInstance createWorldMapInstance(WorldMap worldMap, int instanceId) {
		return createWorldMapInstance(worldMap, instanceId, 0);
	}

	public static WorldMapInstance createWorldMapInstance(WorldMap worldMap, int instanceId, int ownerId) {
		WorldMapInstance worldMapInstance = null;
		if (worldMap.getMapId() == WorldMapType.RESHANTA.getId()) {
			worldMapInstance = new WorldMap3DInstance(worldMap, instanceId);
		}
		else {
			worldMapInstance = new WorldMap2DInstance(worldMap, instanceId, ownerId);
		}
		InstanceHandler instanceHandler = InstanceEngine.getInstance().getNewInstanceHandler(worldMap.getMapId());
		worldMapInstance.setInstanceHandler(instanceHandler);
		return worldMapInstance;
	}
	
	public static WorldMapInstance createEventWorldMapInstance(WorldMap parent, int instanceId, int ownerId, InstanceType type, int eventId) {
		WorldMapInstance worldMapInstance = null;
		if (parent.getMapId() == WorldMapType.RESHANTA.getId()) {
			worldMapInstance = new WorldMap3DInstance(parent, instanceId);
		}
		else {
			worldMapInstance = new WorldMap2DInstance(parent, instanceId, ownerId);
		}
		EventHandler eventHandler = EventEngine.getInstance().getNewEventHandler(eventId);
		worldMapInstance.setEventHandler(eventHandler);
		worldMapInstance.setInstanceType(type);
		return worldMapInstance;
	}
}
