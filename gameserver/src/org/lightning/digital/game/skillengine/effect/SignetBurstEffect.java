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

import org.lightning.digital.game.controllers.attack.AttackUtil;
import org.lightning.digital.game.skillengine.model.Effect;

import com.aionemu.commons.utils.Rnd;

/**
 * @author ATracer, kecimis
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SignetBurstEffect")
public class SignetBurstEffect extends DamageEffect {

  @XmlAttribute
  protected int signetlvl;
  @XmlAttribute
  protected String signet;
   
  @Override
  public void calculateDamage(Effect effect) {
	  Effect signetEffect = effect.getEffected().getEffectController().getAnormalEffect(signet);
	  int valueWithDelta = value + delta * effect.getSkillLevel();

	  if (signetEffect == null) {
		  valueWithDelta *= 0.05f;
		  AttackUtil.calculateSkillResult(effect, valueWithDelta, this, false);
		  effect.setLaunchSubEffect(false);
	   }
	   else {
	  	  int level = signetEffect.getSkillLevel();
			  effect.setSignetBurstedCount(level);
			  int failChance = 0;
			  switch (level) {
				  case 1:
				    valueWithDelta *= 0.2f;
				    failChance = 90;
				    break;
			  	case 2:
				    valueWithDelta *= 0.5f;
				    failChance = 70;
				    break;
				  case 3:
				    valueWithDelta *= 1.0f;
				    break;
				  case 4:
				    valueWithDelta *= 1.2f;
				    break;
				  case 5:
				    valueWithDelta *= 1.5f;
				    break;
			  }
			  AttackUtil.calculateSkillResult(effect, valueWithDelta, this, false);
			  if (Rnd.get(0, 100) < failChance) {
			  	effect.setLaunchSubEffect(false);
			  }
			  if (signetEffect != null) {
					signetEffect.endEffect();
			 }  
	   }
  }
				 
  @Override
  public void calculate(Effect effect) {
	  Effect signetEffect = effect.getEffected().getEffectController().getAnormalEffect(signet);
	  if (!super.calculate(effect, null, null)) {
	  	if (signetEffect != null) {
				 signetEffect.endEffect();
	  	}
	  }
  }
}