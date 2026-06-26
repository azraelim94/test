/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.tasks;

import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.model.gameobjects.Creature;

/**
 * @author WeRn
 *
 */
public class DelayedOnAttackTask implements Runnable {

	private Creature target;
	private Creature creature;
	private int finalDamage;
	private AttackStatus attackStatus;

	public DelayedOnAttackTask(Creature target, Creature creature, int finalDamage, AttackStatus attackStatus) {
		this.target = target;
		this.creature = creature;
		this.finalDamage = finalDamage;
		this.attackStatus = attackStatus;
	}

	@Override
	public void run() {
		target.getController().onAttack(creature, finalDamage, true, attackStatus);
		target = null;
		creature = null;
	}

}
