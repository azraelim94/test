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
package org.lightning.digital.game.skillengine.periodicaction;

import javax.xml.bind.annotation.XmlAttribute;

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.skillengine.model.Effect;

/**
 * @author antness
 */
public class HpUsePeriodicAction extends PeriodicAction {

	@XmlAttribute(name = "value")
	protected int value;
	@XmlAttribute(name = "delta")
	protected int delta;
	@XmlAttribute
	protected boolean ratio;

	@Override
	public void act(Effect effect) {
		Creature effected = effect.getEffected();
		int maxHp = effected.getGameStats().getMaxHp().getCurrent();
		int requiredHp = ratio ? (int) (maxHp * (value / 100f)) : value;
		if (effected.getLifeStats().getCurrentHp() < requiredHp) {
			effect.endEffect();
			return;
		}
		effected.getLifeStats().reduceHp(SM_ATTACK_STATUS.TYPE.USED_HP, requiredHp, 0, LOG.REGULAR, effected);
	}

}
