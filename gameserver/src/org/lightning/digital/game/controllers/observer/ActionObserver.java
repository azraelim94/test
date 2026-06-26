/*
 * This file is part of aion-unique <www.aion-unique.com>.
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
package org.lightning.digital.game.controllers.observer;

import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;

/**
 * @author ATracer
 */
public class ActionObserver {

	private AtomicBoolean used;

	private ObserverType observerType;

	public ActionObserver(ObserverType observerType) {
		this.observerType = observerType;
	}

	/**
	 * Make this observer usable exactly one time
	 */
	public void makeOneTimeUse() {
		used = new AtomicBoolean(false);
	}

	/**
	 * Try to use this observer. Will return true only once.
	 * 
	 * @return
	 */
	public boolean tryUse() {
		return used.compareAndSet(false, true);
	}

	/**
	 * @return the observerType
	 */
	public ObserverType getObserverType() {
		return observerType;
	}

	public void moved() {
	};

	/**
	 * @param creature
	 */
	public void attacked(Creature creature) {
	};

	/**
	 * @param creature
	 */
	public void attack(Creature creature) {
	};

	/**
	 * @param item
	 * @param owner
	 */
	public void equip(Item item, Player owner) {
	};

	/**
	 * @param item
	 * @param owner
	 */
	public void unequip(Item item, Player owner) {
	};

	/**
	 * @param skill
	 */
	public void startSkillCast(Skill skill) {
	};
	
	/**
	 * @param skill
	 */
	public void endSkillCast(Skill skill) {
	};
	
	/**
	 * @param skill
	 */
	public void boostSkillCost(Skill skill) {
	};
	
	/**
	 * @param creature
	 */
	public void died(Creature creature) {
	};

	/**
	 * @param creature
	 * @param dotEffect 
	 */
	public void dotattacked(Creature creature, Effect dotEffect) {
	};
	
	/**
	 * 
	 * @param item
	 */
	public void itemused(Item item) {
	};
	
	/**
	 * 
	 * @param npc
	 */
	public void npcdialogrequested(Npc npc) {
	};
	
	/**
	 * 
	 * @param state
	 */
	public void abnormalsetted(AbnormalState state) {
	};
	
	/**
	 * 
	 * @param 
	 */
	public void summonrelease() {
	};

	/**
	 * 
	 * @param 
	 */
	public void sit() {
	};
	
	/**
	 * 
	 * @param 
	 */
	public void hpChanged(int value) {
	};
	
	/**
	 * @param creature
	 */
	public void provokedAttacked(Creature creature, int skillId) {
	};
	
	public void provokedAttack(Creature creature, int skillId) {
	};
}
