/*
 * This file is part of aion-unique <aion-unique.com>.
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

import org.lightning.digital.game.controllers.attack.AttackUtil;
import org.lightning.digital.game.skillengine.change.Func;
import org.lightning.digital.game.skillengine.model.Effect;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DamageEffect")
public abstract class DamageEffect extends EffectTemplate {

	@XmlAttribute
  protected Func mode = Func.ADD;
	@XmlAttribute
	protected boolean shared;
	
	@Override
	public void applyEffect(Effect effect) {
		effect.getEffected().getController().onAttack(effect.getEffector(), effect.getSkillId(), effect.getReserveds(this.position).getValue(), true, effect.getAttackStatus());
	  effect.getEffector().getObserveController().notifyAttackObservers(effect.getEffected());
	}

	@Override
	public void calculateDamage(Effect effect) {
		int skillLvl = effect.getSkillLevel();
		int valueWithDelta = value + delta * skillLvl;
		
		switch (element) {
			case NONE:
				valueWithDelta *= 1;
				break;
			default:
				valueWithDelta *= effect.getEffector().getGameStats().getKnowledge().getCurrent() * 0.01f;
				break;
		}
		
		AttackUtil.calculateSkillResult(effect, valueWithDelta, this, false);
	}

	public Func getMode() {
		return mode;
	}
	
	/**
	 * @return the shared
	 */
	public boolean isShared() {
		return shared;
	}
}
