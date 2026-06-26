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

import org.lightning.digital.game.model.stats.container.PlayerLifeStats;
import org.lightning.digital.game.model.templates.zone.ZoneType;
import org.lightning.digital.game.world.World;

/**
 * @author WeRn
 *
 */
public class FpReduceTask implements Runnable {

	private PlayerLifeStats lifeStats;
	private Integer costFp;
	
	public FpReduceTask(PlayerLifeStats lifeStats, final Integer costFp) {
		this.lifeStats = lifeStats;
		this.costFp = costFp;
	}

	@Override
	public void run() {
		boolean inWorld = World.getInstance().isInWorld(lifeStats.getOwner());
		if (!inWorld || lifeStats.isAlreadyDead()){
			lifeStats.cancelFpReduce();
			lifeStats = null;
			return;
		}

		if (lifeStats.getCurrentFp() == 0) {
			if (lifeStats.getOwner().isFlying()) {
				lifeStats.getOwner().getFlyController().endFly(true);
			}
			else {
				lifeStats.triggerFpRestore();
			}
		}
		else {
			int reduceFp = lifeStats.getOwner().getFlyState() == 2 && lifeStats.getOwner().isInsideZoneType(ZoneType.FLY) ? 1 : 2;
			if (costFp != null) {
				reduceFp = costFp.intValue();
			}

			lifeStats.reduceFp(reduceFp);
			lifeStats.specialrestoreFp();
		}
	}
}
