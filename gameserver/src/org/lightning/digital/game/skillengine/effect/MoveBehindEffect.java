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
package org.lightning.digital.game.skillengine.effect;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.skillengine.model.DashStatus;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.SkillMoveType;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.World;

import com.aionemu.commons.geo.collision.CollisionIntention;
import com.aionemu.commons.geo.math.Vector3f;

/**
 * @author Sarynth, modified Bobobear
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MoveBehindEffect")
public class MoveBehindEffect extends DamageEffect {
	
	@Override
	public void calculate(Effect effect) {
		effect.setDashStatus(DashStatus.MOVEBEHIND);
		effect.setSkillMoveType(SkillMoveType.MOVEBEHIND);
		final Player effector = (Player) effect.getEffector();
		final Creature effected = effect.getEffected();
		double radian = Math.toRadians(MathUtil.convertHeadingToDegree(effected.getHeading()));
		float x1 = (float) (Math.cos(Math.PI + radian) * 1.3F);
		float y1 = (float) (Math.sin(Math.PI + radian) * 1.3F);
		float z = GeoEngine.getInstance().getZAfterMoveBehind(effected.getWorldId(), effected.getX() + x1,
				effected.getY() + y1, effected.getZ(), effected.getInstanceId());
		effected.getEffectController().removeEffect(2918);
		byte intentions = (byte) (CollisionIntention.PHYSICAL.getId() | CollisionIntention.DOOR.getId());
		Vector3f closestCollision = GeoEngine.getInstance().getClosestCollision(effector, effected.getX() + x1,
				effected.getY() + y1, z, false, intentions);
		if (effector.isFlying())
			z = effector.isFlying() ? effector.getZ() : closestCollision.getZ();
		World.getInstance().updatePosition(effector, closestCollision.getX(), closestCollision.getY(), z, effected.getHeading());
		//set target position for SM_CASTSPELL_RESULT
		effect.getSkill().setTargetPosition(closestCollision.getX(), closestCollision.getY(), z, effected.getHeading());
		super.calculate(effect);
	}
}