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

import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PositionUtil;

import com.aionemu.commons.geo.collision.CollisionIntention;
import com.aionemu.commons.geo.math.Vector3f;

/**
 * @author WeRn
 *
 */
public class FearTask implements Runnable {

	private Creature effector;
	private Creature effected;

	public FearTask(Creature effector, Creature effected) {
		this.effector = effector;
		this.effected = effected;
	}

	@Override
	public void run() {
		if (effected.getEffectController().isUnderFear()) {
			float x = effected.getX();
			float y = effected.getY();
			if (!MathUtil.isNearCoordinates(effected, effector, 40))
				return;
			byte moveAwayHeading = PositionUtil.getMoveAwayHeading(effector, effected);
			double radian = Math.toRadians(MathUtil.convertHeadingToDegree(moveAwayHeading));
			float maxDistance = effected.getGameStats().getMovementSpeedFloat();
			float x1 = (float) (Math.cos(radian) * maxDistance);
			float y1 = (float) (Math.sin(radian) * maxDistance);
			byte intentions = (byte) (CollisionIntention.PHYSICAL.getId() | CollisionIntention.DOOR.getId());
			Vector3f closestCollision = GeoEngine.getInstance().getClosestCollision(effected, x+x1, y+y1, effected.getZ(), true, intentions);
			if (effected.isFlying()) {
				closestCollision.setZ(effected.getZ());
			}
			if (effected instanceof Npc){
				((Npc)effected).getMoveController().resetMove();
				((Npc)effected).getMoveController().moveToPoint(closestCollision.getX(), closestCollision.getY(),
				closestCollision.getZ());
			}
			else{
				effected.getMoveController().setNewDirection(closestCollision.getX(), closestCollision.getY(),
					closestCollision.getZ(), moveAwayHeading);
				effected.getMoveController().startMovingToDestination();
			}
		}
	}
}
