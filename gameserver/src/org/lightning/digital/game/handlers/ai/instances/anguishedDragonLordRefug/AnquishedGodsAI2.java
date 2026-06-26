/*
 * This file is part of aion-lightning <aion-lightning.org>.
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
package org.lightning.digital.game.handlers.ai.instances.anguishedDragonLordRefug;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.skillengine.SkillEngine;

/**
 * @author Bobobear
 */

@AIName("adlr_gods")
public class AnquishedGodsAI2 extends AggressiveNpcAI2 {
   
   Npc tiamat;
	
	@Override
	protected  void handleDeactivate() {
	}
	
	@Override
	public int modifyDamage(Creature creature, int damage) {
		return 6000;
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		tiamat = getPosition().getWorldMapInstance().getNpc(236276);
		if (getNpcId() == 856020 || getNpcId() == 856023) {  
			//empyrean lord (god) debuff all players before start attack Tiamat
			ThreadPoolManager.getInstance().schedule(() -> {
				SkillEngine.getInstance().getSkill(getOwner(), (getOwner().getNpcId() == 856020 ? 20932 : 20936), 100, getOwner()).useSkill();
			}, 8000);
			//empyrean lord (god) start attack Tiamat Dragon
			ThreadPoolManager.getInstance().schedule(() -> {
				AI2Actions.targetCreature(AnquishedGodsAI2.this, tiamat);
				getAggroList().addHate(tiamat, 100000);
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401550);
				SkillEngine.getInstance().getSkill(getOwner(), (getNpcId() == 856020 ? 20931 : 20935), 60, tiamat).useNoAnimationSkill(); //adds 1mio hate
			}, 12000);
		} else if (getNpcId() == 856021 || getNpcId() == 856024) {
			//empyrean lord (god) start final attack to Tiamat Dragon before became exausted
			NpcShoutsService.getInstance().sendMsg(getOwner(), (getNpcId() == 856021 ? 1401538 : 1401539));
			ThreadPoolManager.getInstance().schedule(() -> {
				SkillEngine.getInstance().getSkill(getOwner(), (getNpcId() == 856021 ? 20929 : 20933), 100, tiamat).useNoAnimationSkill();
			}, 2000);
		}
	}
	
	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	@Override
	protected void handleActivate() {
		super.handleActivate();
		tiamat = getPosition().getWorldMapInstance().getNpc(236276);
		if (getOwner().getNpcId() == 856020 || getOwner().getNpcId() == 856023) {
			AI2Actions.targetCreature(AnquishedGodsAI2.this, tiamat);
			SkillEngine.getInstance().getSkill(getOwner(), (getNpcId() == 856020 ? 20931 : 20935), 60, tiamat).useSkill();
		}
	}

	private void checkPercentage(int hpPercentage) {
		if (getOwner().getNpcId() == 856020 || getOwner().getNpcId() == 856020) {
			if (hpPercentage == 50) {
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401548);
			}
			if (hpPercentage == 15) {
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401549);
			}
			if (hpPercentage < 5) {
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401548);
				NpcShoutsService.getInstance().sendMsg(getOwner(), 1401549);
			}
		}
	}
}