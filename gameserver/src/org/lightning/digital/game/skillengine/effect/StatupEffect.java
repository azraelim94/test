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
import org.lightning.digital.game.skillengine.model.Effect;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "StatupEffect")
public class StatupEffect extends BufEffect {

	  @Override
	  public void applyEffect(Effect effect) {
			int skill = effect.getSkillId();
			
			if (skill == 1808) {
				  if (effect.getEffected().getEffectController().hasAbnormalEffect(1810)) {
					  effect.getEffected().getEffectController().removeEffect(1810);
					  }
			}
			if (skill == 1810) {
				if (effect.getEffected().getEffectController().isAbnormalPresentBySkillId(1808))
					return;
			}

	    effect.addToEffectedController();
	  }
	
   @Override
   public void endEffect(Effect effect) {
	  super.endEffect(effect);
	  effect.getEffected().getLifeStats().updateCurrentStats();
   }

}
