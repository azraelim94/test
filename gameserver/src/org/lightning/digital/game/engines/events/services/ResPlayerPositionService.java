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
package org.lightning.digital.game.engines.events.services;

import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.model.TeleportAnimation;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.geometry.Point3D;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class ResPlayerPositionService {

	private WorldMapInstance instance;
	private CustomEvent eventTemplate;
	private Map<Integer, Point3D> resPosition;
	
	public ResPlayerPositionService(WorldMapInstance instance, CustomEvent eventTemplate) {
		this.instance = instance;
		this.eventTemplate = eventTemplate;
		this.resPosition = new HashMap<>();
	}

	public WorldMapInstance getInstance() {
		return instance;
	}

	public CustomEvent getEventTemplate() {
		return eventTemplate;
	}
	
	public Map<Integer, Point3D> getResPositions() {
		return resPosition;
	}
	
	public void rememberResPos(Player player) {
		if (resPosition.containsKey(player.getObjectId())) {
			removeResPos(player);
		}
		this.resPosition.put(player.getObjectId(), new Point3D(player.getX(), player.getY(), player.getZ()));
	}
	
	public void rememberResPos(Player player, Point3D point) {
		if (resPosition.containsKey(player.getObjectId())) {
			removeResPos(player);
		}
		this.resPosition.put(player.getObjectId(), point);
	}
	
	public void setNewResPos(Player player, Point3D point) {
		if (resPosition.containsKey(player.getObjectId())) {
			removeResPos(player);
		}
		this.resPosition.put(player.getObjectId(), point);
	}
	
	public Point3D getResPos(Player player) {
		return this.resPosition.get(player.getObjectId());
	}
	
	public void removeResPos(Player player) {
		this.resPosition.remove(player.getObjectId());
	}
	
	public void teleportToResPosition(Player player) {
		if(this.resPosition.containsKey(player.getObjectId())) {
			Point3D resp = resPosition.get(player.getObjectId());
			TeleportService2.teleportTo(player, getEventTemplate().getWorldId(), getInstance().getInstanceId(), resp.getX(), resp.getY(), resp.getZ(), player.getHeading(), TeleportAnimation.BEAM_ANIMATION);
		}
	}
	
	public void onDestroy() {
		this.resPosition.clear();
	}
}
