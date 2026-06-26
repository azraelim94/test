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

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.skillengine.model.DashStatus;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.World;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DashEffect")
public class DashEffect extends DamageEffect {

	@Override
	public void calculate(Effect effect) {
		Creature effected = effect.getEffected();
		if (effected.equals(effect.getSkill().getFirstTarget())) { //move only once for Dash-AoE (e.g 2705)
			effect.setDashStatus(DashStatus.DASH);
			double radian = Math.toRadians(MathUtil.convertHeadingToDegree(effect.getSkill().getFirstTarget().getHeading()));
			float x = effect.getSkill().getFirstTarget().getX();
			float y = effect.getSkill().getFirstTarget().getY();
			float z = effect.getSkill().getFirstTarget().getZ();
			float x1 = (float) (Math.cos(Math.PI + radian) * 1.1F);
			float y1 = (float) (Math.sin(Math.PI + radian) * 1.1F);
			effected.getEffectController().removeEffect(2918);
			effect.getSkill().setTargetPosition(x - x1, y - y1, z, effected.getHeading());
			World.getInstance().updatePosition(effect.getEffector(), x - x1, y - y1, z, effect.getEffector().getHeading());
		}
		super.calculate(effect);
	}
}
