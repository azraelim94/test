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
package org.lightning.digital.game.tasks;

import java.util.Map;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.rift.RiftLocation;
import org.lightning.digital.game.services.RiftService;
import org.lightning.digital.game.services.rift.RiftInformer;

/**
 * @author WeRn
 *
 */
public class RiftOpenTask implements Runnable {

	private final int worldId;
	private final boolean guards;

	public RiftOpenTask(int worldId, boolean guards) {
		this.worldId = worldId;
		this.guards = guards;
	}

	@Override
	public void run() {
		Map<Integer, RiftLocation> locations = RiftService.getInstance().getRiftLocations();
		for (RiftLocation loc : locations.values()) {
			if (loc.getWorldId() == worldId) {
				RiftService.getInstance().openRifts(loc, guards);
			}
		}

		// Scheduled rifts close
		ThreadPoolManager.getInstance().schedule(() -> {
			RiftService.getInstance().closeRifts();
		}, RiftService.getInstance().getDuration() * 3540 * 1000);
		// Broadcast rift spawn on map
		RiftInformer.sendRiftsInfo(worldId);
	}
}
