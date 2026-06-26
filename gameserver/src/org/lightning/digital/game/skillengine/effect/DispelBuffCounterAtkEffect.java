/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.skillengine.effect;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.controllers.attack.AttackUtil;
import org.lightning.digital.game.model.SkillElement;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.SpellStatus;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DispelBuffCounterAtkEffect")
public class DispelBuffCounterAtkEffect extends DamageEffect {

	@XmlAttribute
	protected int dpower;
	@XmlAttribute
	protected int power;
	@XmlAttribute
	protected int hitvalue;
	@XmlAttribute
	protected int hitdelta;
	@XmlAttribute(name = "dispel_level")
	protected int dispelLevel;
	private int i;
	private int finalPower;
	
	
	@Override
	public void applyEffect(Effect effect) {
		effect.getEffected().getController().onAttack(effect.getEffector(), effect.getSkillId(), effect.getReserveds(this.position).getValue(), false, effect.getAttackStatus());
		effect.getEffector().getObserveController().notifyAttackObservers(effect.getEffected());
	}
	
	@Override
	public boolean calculate(Effect effect, StatEnum statEnum, SpellStatus spellStatus, SkillElement element) {
		this.addSuccessEffect(effect, spellStatus);
		calculateDamage(effect);
		effect.getEffected().getObserveController().checkAttackStatus(AttackStatus.RESIST);
		return true;
	}

	@Override
	public void calculateDamage(Effect effect) {
		Creature effected = effect.getEffected();
		int count = value + delta * effect.getSkillLevel();
		finalPower = power + dpower * effect.getSkillLevel();
		
		if (effect.getSkillTemplate().getGroup() != null) {
			switch (effect.getSkillTemplate().getGroup()) {
		        case "EL_DISPELEXPLOSION":
		          finalPower = 30;
		          break;
		        case "BA_SONGOFMANAREVERSE":
		          finalPower = 20;
		          break;
			}
		}
		
		i = effected.getEffectController().calculateNumberOfEffects(dispelLevel);
		i = (i < count ? i : count);
		
		int newValue = 0;
		if (i == 1)
			newValue = hitvalue;
		else if (i > 1)
			newValue = hitvalue + ((hitvalue / 2) * (i - 1));

		int valueWithDelta = newValue + hitdelta * effect.getSkillLevel();

		effect.getEffected().getEffectController().dispelBuffCounterAtkEffect(count, dispelLevel, finalPower);
		AttackUtil.calculateSkillResult(effect, valueWithDelta, this, false);
	}
}
