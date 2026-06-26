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
package org.lightning.digital.game.controllers.attack;

import org.lightning.digital.game.engines.ai.event.AbstractEvent;
import org.lightning.digital.game.model.gameobjects.Creature;

/**
 * @author Rolandas
 */
public class AddDamageEvent extends AbstractEvent<AggroList> {

	private static final long serialVersionUID = -4421622095402153276L;

	private final int damage;
	private final Creature attacker;

	public AddDamageEvent(AggroList source, Creature attacker, int damage) {
		super(source);
		this.damage = damage;
		this.attacker = attacker;
	}

	public int getDamage() {
		return damage;
	}

	public Creature getAttacker() {
		return attacker;
	}

}
