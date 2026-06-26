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

import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.shield.Shield;
import org.lightning.digital.game.model.siege.FortressLocation;
import org.lightning.digital.game.model.siege.SiegeRace;
import org.lightning.digital.game.services.ShieldService;
import org.lightning.digital.game.services.SiegeService;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.knownlist.KnownList.DeleteType;

/**
 * @author Source
 */
public class ShieldController extends VisibleObjectController<Shield> {

	   ConcurrentHashMap<Integer, ActionObserver> observed = new ConcurrentHashMap<>();

	@Override
	public void see(VisibleObject object) {
		FortressLocation loc = SiegeService.getInstance().getFortress(getOwner().getId());
		Player player = (Player) object;

		if (loc.isUnderShield())
			if (loc.getRace() != SiegeRace.getByRace(player.getRace())) {
				ActionObserver observer = ShieldService.getInstance().createShieldObserver(loc.getLocationId(), player);
				if (observer != null) {
					player.getObserveController().addObserver(observer);
					observed.put(player.getObjectId(), observer);
				}
			}
	}

	@Override
	public void notSee(VisibleObject object, DeleteType deleteType) {
		FortressLocation loc = SiegeService.getInstance().getFortress(getOwner().getId());
		Player player = (Player) object;

		if (loc.isUnderShield())
			if (loc.getRace() != SiegeRace.getByRace(player.getRace())) {
				ActionObserver observer = observed.remove(player.getObjectId());
				if (observer != null) {
					if (deleteType.equals(DeleteType.OUT_RANGE))
						observer.moved();

					player.getObserveController().removeObserver(observer);
				}
			}
	}

	public void disable() {
		for (ConcurrentHashMap.Entry<Integer, ActionObserver> e : observed.entrySet()) {
			ActionObserver observer = observed.remove(e.getKey());
			Player player = World.getInstance().findPlayer(e.getKey());
			if (player != null)
				player.getObserveController().removeObserver(observer);
		}
	}

}
