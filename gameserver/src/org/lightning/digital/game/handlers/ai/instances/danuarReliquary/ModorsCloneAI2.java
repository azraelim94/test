/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.ai.instances.danuarReliquary;

import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.templates.item.ItemAttackType;
import org.lightning.digital.game.services.NpcShoutsService;
import org.lightning.digital.game.skillengine.SkillEngine;

import com.aionemu.commons.utils.Rnd;

/**
 *
 * @author Ritsu
 */
@AIName("modors_clone")
public class ModorsCloneAI2 extends AggressiveNpcAI2 {

	private Future<?> skillTask;
	private AtomicBoolean isHome = new AtomicBoolean(true);

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		if (getOwner().getNpcId() != 284384) {
			ThreadPoolManager.getInstance().schedule(() -> {
				NpcShoutsService.getInstance().sendMsg(getOwner(), 343532, getObjectId(), 0, 0);
			}, Rnd.get(5000, 10000));
		}
	}

	@Override
	public ItemAttackType modifyAttackType(ItemAttackType type) {
		return ItemAttackType.MAGICAL_WATER;
	}

	@Override
	public int modifyMattack(int value) {
		return 1000;
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isHome.compareAndSet(true, false)) {
			startSkillTask();
		}
	}

	private void startSkillTask() {
		skillTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelSkillTask();
			} else {
				if (!isAlreadyDead()) {
					Creature creature = getAggroList().getMostHated();
					SkillEngine.getInstance().getSkill(getOwner(), 21175, 60, creature).useSkill();
				}
				ThreadPoolManager.getInstance().schedule(() -> {
					if (!isAlreadyDead()) {
						Creature creature = getAggroList().getMostHated();
						SkillEngine.getInstance().getSkill(getOwner(), 21175, 60, creature).useSkill();
					}
				}, 15000);
				ThreadPoolManager.getInstance().schedule(() -> {
					if (!isAlreadyDead()) {
						SkillEngine.getInstance().getSkill(getOwner(), 21177, 1, getOwner()).useSkill();
						if (getOwner().getNpcId() != 284384)
							spawn(284386, 255.98627f, 259.0136f, 241.73842f, (byte) 0);
					}
				}, 25000);
			}
		}, 5000, 40000);
	}

	private void cancelSkillTask() {
		if (skillTask != null && !skillTask.isDone()) {
			skillTask.cancel(true);
		}
	}

	@Override
	protected void handleDied() {
		cancelSkillTask();
		super.handleDied();
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		cancelSkillTask();
	}

	@Override
	protected void handleBackHome() {
		super.handleBackHome();
		cancelSkillTask();
		isHome.set(true);
	}
}
