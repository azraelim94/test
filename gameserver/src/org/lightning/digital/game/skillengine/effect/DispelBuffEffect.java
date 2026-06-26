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

import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.model.SkillElement;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.skillengine.model.DispelCategoryType;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.skillengine.model.SpellStatus;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DispelBuffEffect")
public class DispelBuffEffect extends AbstractDispelEffect {

	@Override
	public void applyEffect(Effect effect) {
		applyEffect(effect, DispelCategoryType.BUFF, SkillTargetSlot.BUFF);
	}

	@Override
	public void applyEffect(Effect effect, DispelCategoryType type, SkillTargetSlot slot) {
		boolean isItemTriggered = (effect.getItemTemplate() != null); 
		int count = value + delta * effect.getSkillLevel();
		int finalPower = power + dpower * effect.getSkillLevel();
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
		effect.getEffected().getEffectController().removeEffectByDispelCat(type, slot, count, dispelLevel, finalPower, isItemTriggered);
	}
	
	@Override
	public boolean calculate(Effect effect, StatEnum statEnum, SpellStatus spellStatus, SkillElement element) {
		this.addSuccessEffect(effect, spellStatus);
		effect.getEffected().getObserveController().checkAttackStatus(AttackStatus.RESIST);
		return true;
	}
}
