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

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.functions.IStatFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatAddFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatRateFunction;
import org.lightning.digital.game.model.stats.calc.functions.StatSetFunction;
import org.lightning.digital.game.model.stats.container.CreatureGameStats;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.skillengine.change.Change;
import org.lightning.digital.game.skillengine.condition.Conditions;
import org.lightning.digital.game.skillengine.model.Effect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "BufEffect")
public abstract class BufEffect extends EffectTemplate {

	@XmlAttribute
	protected boolean maxstat;

	private static final Logger log = LoggerFactory.getLogger(BufEffect.class);

	@Override
	public void applyEffect(Effect effect) {
		effect.addToEffectedController();
	}

	/**
	 * Will be called from effect controller when effect ends
	 */
	@Override
	public void endEffect(Effect effect) {
		Creature effected = effect.getEffected();
		effected.getGameStats().endEffect(effect);
	}

	/**
	 * Will be called from effect controller when effect starts
	 */
	@Override
	public void startEffect(Effect effect) {
		Creature effected = effect.getEffected();
		CreatureGameStats<? extends Creature> cgs = effected.getGameStats();

		List<IStatFunction> modifiers = getModifiers(effect);

		if (modifiers.size() > 0)
			cgs.addEffect(effect, modifiers);
			
		if (maxstat) {
			effected.getLifeStats().increaseHp(TYPE.REGULAR, 0, 0, LOG.REGULAR);
			effected.getLifeStats().increaseMp(TYPE.MP, effected.getGameStats().getMaxMp().getCurrent(), 0, LOG.REGULAR);
		}
	}

	/**
	 * @param effect
	 * @return
	 */
	protected List<IStatFunction> getModifiers(Effect effect) {
		int skillId = effect.getSkillId();
		int skillLvl = effect.getSkillLevel();

		List<IStatFunction> modifiers = new ArrayList<IStatFunction>();

		if (change == null)
			return modifiers;
		
		for (Change changeItem : change) {
			if (changeItem.getStat() == null) {
				log.warn("Skill stat has wrong name for skillid: " + skillId);
				continue;
			}

			int valueWithDelta = changeItem.getValue() + changeItem.getDelta() * skillLvl;
			
			Conditions conditions = changeItem.getConditions();
			switch (changeItem.getFunc()) {
				case ADD:
					modifiers.add(new StatAddFunction(changeItem.getStat(), valueWithDelta, true).withConditions(conditions));
					break;
				case PERCENT:
					if (effect.getEffected() instanceof Player && this instanceof StatupEffect) {
						if (changeItem.getStat() == StatEnum.PHYSICAL_ATTACK) {
							Item mainWeapon = ((Player) effect.getEffected()).getEquipment().getMainHandWeapon();
							if (mainWeapon != null && !mainWeapon.getItemTemplate().isTwoHandWeapon()) {
								modifiers.add(new StatRateFunction(StatEnum.MAIN_HAND_POWER, valueWithDelta, true).withConditions(conditions));
								modifiers.add(new StatRateFunction(StatEnum.OFF_HAND_POWER, valueWithDelta, true).withConditions(conditions));
							}
							else
								modifiers.add(new StatRateFunction(changeItem.getStat(), valueWithDelta, true).withConditions(conditions));
						}
						else {
							modifiers.add(new StatRateFunction(changeItem.getStat(), valueWithDelta, true).withConditions(conditions));
						}
					}
					else {
						modifiers.add(new StatRateFunction(changeItem.getStat(), valueWithDelta, true).withConditions(conditions));
					}
					break;
				case REPLACE:
					modifiers.add(new StatSetFunction(changeItem.getStat(), valueWithDelta).withConditions(conditions));
					break;
			}
		}
		return modifiers;
	}

	@Override
	public void onPeriodicAction(Effect effect) {
		// TODO Auto-generated method stub
	}
}
