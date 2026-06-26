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
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.skillengine.model.AbnormalProtectionType;
import org.lightning.digital.game.skillengine.model.Effect;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SleepEffect")
public class SleepEffect extends EffectTemplate {

	@Override
	public void applyEffect(Effect effect) {
		effect.addToEffectedController();
	}

	@Override
	public void calculate(Effect effect) {
		final Creature effected = effect.getEffected();
		if (effected instanceof Player) {
			int count = effected.getEffectController().getAbnormalСount().get(AbnormalProtectionType.SLEEP);
			if (count == 3) {
				if (Rnd.get(0, 100) <= 40) {
					return;
				}
			}
			else if (count == 4) {
				if (Rnd.get(0, 100) <= 80) {
					return;
				}
			}
			else if (count >= 5) {
				return;
			}
		}
		super.calculate(effect, StatEnum.SLEEP_RESISTANCE, null);
		
	}

	@Override
	public void startEffect(final Effect effect) {
		final Creature effected = effect.getEffected();
		effected.getController().cancelCurrentSkill();
		effect.setAbnormal(AbnormalState.SLEEP.getId());
		effected.getEffectController().setAbnormal(AbnormalState.SLEEP.getId());
		effect.setCancelOnDmg(true);
		if (effected instanceof Player) {
			int count = effected.getEffectController().getAbnormalСount().get(AbnormalProtectionType.SLEEP);
			count++;
			effected.getEffectController().getAbnormalСount().put(AbnormalProtectionType.SLEEP, count);
			effected.getEffectController().refreshAbnormalCounterTime(AbnormalProtectionType.SLEEP, 15000);
		}	
	}

	@Override
	public void endEffect(Effect effect) {
		effect.getEffected().getEffectController().unsetAbnormal(AbnormalState.SLEEP.getId());
	}
	
}
