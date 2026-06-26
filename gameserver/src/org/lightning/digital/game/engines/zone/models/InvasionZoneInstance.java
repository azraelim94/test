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
package org.lightning.digital.game.engines.zone.models;

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.zone.ZoneInfo;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javolution.util.FastMap;

/**
 * @author Source
 */
public class InvasionZoneInstance extends ZoneInstance {

	private static final Logger log = LoggerFactory.getLogger(InvasionZoneInstance.class);
	private FastMap<Integer, Player> players = new FastMap<Integer, Player>();

	/**
	 * @param mapId
	 * @param template
	 * @param handler
	 */
	public InvasionZoneInstance(int mapId, ZoneInfo template) {
		super(mapId, template);
	}

	@Override
	public boolean onEnter(Creature creature) {
		if (super.onEnter(creature)) {
			if (creature instanceof Player) {
				players.put(creature.getObjectId(), (Player) creature);
			}
			return true;
		}
		return false;
	}

	@Override
	public synchronized boolean onLeave(Creature creature) {
		if (super.onLeave(creature)) {
			if (creature instanceof Player) {
				players.remove(creature.getObjectId());
			}
			return true;
		}
		return false;
	}

	public void doOnAllPlayers(Visitor<Player> visitor) {
		try {
			for (FastMap.Entry<Integer, Player> e = players.head(), mapEnd = players.tail(); (e = e.getNext()) != mapEnd;) {
				Player player = e.getValue();
				if (player != null) {
					visitor.visit(player);
				}
			}
		}
		catch (Exception ex) {
			log.error("Exception when running visitor on all players" + ex);
		}
	}

}