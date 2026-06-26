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
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.skillengine.model.DashStatus;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillMoveType;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.World;

import com.aionemu.commons.geo.collision.CollisionIntention;
import com.aionemu.commons.geo.math.Vector3f;

/**
 * @author WeRn
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "RandomMoveLocEffect")
public class RandomMoveLocEffect extends EffectTemplate {

	@XmlAttribute(name = "distance")
	private float distance;
	@XmlAttribute(name = "direction")
	private float direction;
	@XmlAttribute(name = "reserved5")
	private int reserved5;
	
	@Override
	public void applyEffect(Effect effect) {
		final Player effector = (Player) effect.getEffector();

		Skill skill = effect.getSkill();
		World.getInstance().updatePosition(effector, skill.getX(), skill.getY(), skill.getZ(), skill.getH());
	}

	@Override
	public void calculate(Effect effect) {
		effect.addSucessEffect(this);
		DashStatus ds = reserved5 == 1 ? DashStatus.RANDOMMOVELOC_NEW : DashStatus.RANDOMMOVELOC;
		SkillMoveType mt = direction == 1 ? SkillMoveType.MOVEBEHIND: SkillMoveType.DODGE;
		effect.setSkillMoveType(mt);
		effect.setDashStatus(ds);
		final Player effector = (Player) effect.getEffector();

		// Move Effector backwards direction=1 or frontwards direction=0
		if (distance != 0) {
			double radian = Math.toRadians(MathUtil.convertHeadingToDegree(effector.getHeading()));
			float x1 = (float) (Math.cos(Math.PI * direction + radian) * distance);
			float y1 = (float) (Math.sin(Math.PI * direction + radian) * distance);
			float targetZ = GeoEngine.getInstance().getZ(effector.getWorldId(), effector.getX() + x1, effector.getY() + y1, effector.getZ(), 0.2f, effector.getInstanceId());
			if(effector.isInState(CreatureState.FLYING))
				targetZ = effector.getZ();
			byte intentions = (byte) (CollisionIntention.PHYSICAL.getId() | CollisionIntention.DOOR.getId());
			Vector3f closestCollision = GeoEngine.getInstance().getClosestCollision(effector, effector.getX() + x1, effector.getY() + y1, targetZ, false, intentions);
			effect.getSkill().setTargetPosition(closestCollision.getX(), closestCollision.getY(), closestCollision.getZ(), effector.getHeading());
		}
		else
			effect.getSkill().setTargetPosition(effector.getX(), effector.getY(), effector.getZ(), effector.getHeading());
	}
}