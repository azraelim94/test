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
package org.lightning.digital.game.handlers.ai.customEvents;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.SummonedObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.skillengine.model.Skill;


/**
 * @author Cheatkiller
 *
 */
@AIName("gods76AI2")
public class Gods76AI2 extends AggressiveNpcAI2 {
	
	@Override
	protected void handleDeactivate() {
		
	}
	
	@Override
	public boolean canAddHate(Creature creature) {
		if (creature instanceof Player || creature instanceof Summon || creature instanceof SummonedObject<?>)
			return false;
		else {
			return true;
		}
	}
	
	
	@Override
	public int modifyDamage(Skill skill, Creature creature, int damage) {
		if (creature instanceof Player || creature instanceof Summon)
			return 0;
		else if (skill != null && (skill.getSkillId() == 20933 || skill.getSkillId() == 20929))
			return 1000000;
		return damage;
	}
	
	@Override
	public int modifyDamage(Creature creature, int damage) {
		if (creature instanceof Player || creature instanceof Summon)
			return 0;
		return damage;
	}
}
