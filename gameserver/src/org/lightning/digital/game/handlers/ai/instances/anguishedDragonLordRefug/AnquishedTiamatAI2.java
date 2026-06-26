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
package org.lightning.digital.game.handlers.ai.instances.anguishedDragonLordRefug;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Cheatkiller
 * @reworked Luzien
 */
@AIName("adlr_tiamat")
public class AnquishedTiamatAI2 extends AggressiveNpcAI2 {

	protected List<Integer> percents = new ArrayList<Integer>();
	private AtomicBoolean isHome = new AtomicBoolean(true);
	private AtomicBoolean isSinkingFlag = new AtomicBoolean(false);
	private Future<?> skillTask;
	private Future<?> painTask;
	private Future<?> addTask;
	private Future<?> sinkingTask;
	private int variable = 95;

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isHome.compareAndSet(true, false)) {
			startSkillTask();
			startSlickTask();
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	@Override
	protected void handleAttackComplete() {
		super.handleAttackComplete();
		if (isSinkingFlag.get() == true) {
			spawnSinkingSand(variable += 5);
			if (variable == 130) {
				variable = 0;
			}
			if (variable == 20) {
				isSinkingFlag.set(false);
				variable = 95;
			}
		}
	}

	private void startSlickTask() {
		sinkingTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead())
				cancelSinkTask();
			else {
				isSinkingFlag.set(true);
			}
		}, 10000, 50000);
	}

	private void startPainTask() {
		painTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead())
				cancelTasks();
			else {
				spawnInfinitePain();
			}
		}, 80000, 80000);
	}

	private void startSkillTask() {
		skillTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead())
				cancelTasks();
			else {
				atrocityEvent();
			}
		}, 10000, 25000);
	}

	private void cancelTasks() {
		cancelSkillTask();
		if (addTask != null && !addTask.isCancelled()) {
			addTask.cancel(true);
		}
		if (painTask != null && !painTask.isCancelled()) {
			painTask.cancel(true);
		}
		if (sinkingTask != null && !sinkingTask.isCancelled()) {
			sinkingTask.cancel(true);
		}
	}

	private void cancelSkillTask() {
		if (skillTask != null && !skillTask.isCancelled()) {
			skillTask.cancel(true);
		}
	}

	private void cancelSinkTask() {
		if (sinkingTask != null && !sinkingTask.isCancelled()) {
			sinkingTask.cancel(true);
		}
	}

	private synchronized void checkPercentage(int hpPercentage) {
		for (Integer percent : percents) {
			if (hpPercentage <= percent) {
				percents.remove(percent);
				switch (percent) {
				case 50:
					cancelSkillTask();
					spawnDivisiveCreation();
					break;
				case 25:
					startPainTask();
					spawnGravityCrusher();
					break;
				case 15:
				case 5:
					spawnGravityCrusher();
					break;
				}

				break;
			}
		}
	}

	/*
	 * sinking sand 283330 skill -> 20965 TODO
	 */
	private void atrocityEvent() {
		int var = Rnd.get(3);
		int skill = 20922 + (var * 2); // 20922/20924/20926, left,central,right
		spawnAtrocityNPCs(var);
		SkillEngine.getInstance().getSkill(getOwner(), skill, 65, getOwner()).useNoAnimationSkill(); // Animation
																										// without
																										// damage
	}

	private void spawnAtrocityNPCs(int var) {
		switch (var) {
		case 0:
			spawn(856121, 445.0000f, 550.7000f, 417.4000f, (byte) 0);
			spawn(856121, 445.0000f, 550.7000f, 417.4000f, (byte) 0);
			break;
		case 1:
			spawn(856122, 457.8000f, 514.6000f, 417.4000f, (byte) 0);
			spawn(856122, 462.3000f, 514.6000f, 417.4000f, (byte) 0);
			/*
			 * spawn(856122, 469.7000f, 514.6000f, 417.4000f, (byte) 0); spawn(856122,
			 * 466.6000f, 514.6000f, 417.4000f, (byte) 0); spawn(856122, 473.6000f,
			 * 514.6000f, 417.4000f, (byte) 0); spawn(856122, 479.3000f, 514.6000f,
			 * 417.4000f, (byte) 0); spawn(856122, 475.8000f, 514.6000f, 417.4000f, (byte)
			 * 0); spawn(856122, 491.2000f, 514.6000f, 417.4000f, (byte) 0); spawn(856122,
			 * 482.7000f, 514.6000f, 417.4000f, (byte) 0); spawn(856122, 485.2000f,
			 * 514.6000f, 417.4000f, (byte) 0); spawn(856122, 488.1000f, 514.6000f,
			 * 417.4000f, (byte) 0);
			 */
			break;
		case 2:
			spawn(856123, 454.1000f, 474.9000f, 417.4000f, (byte) 0);
			spawn(856123, 454.1000f, 474.9000f, 417.4000f, (byte) 0);
			break;
		}
	}

	// 105, 110, 115, 120, 125, 5, 10, 20
	private void spawnSinkingSand(float heading) {
		double radian = Math.toRadians(MathUtil.convertHeadingToDegree((byte) heading));
		int dist = 5;
		for (int i = 0; i < 10; i++) {
			dist += 3;
			float x = (float) (Math.cos(radian) * dist);
			float y = (float) (Math.sin(radian) * dist);
			spawn(856041, getPosition().getX() + x, getPosition().getY() + y, getPosition().getZ(), (byte) 0);
			spawn(856124, getPosition().getX() + x, getPosition().getY() + y, getPosition().getZ(), (byte) 0);
		}
	}

	private void spawnDivisiveCreation() {
		addTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead())
				cancelTasks();
			else {
				spawn(856042, 464.24f, 462.26f, 417.4f, (byte) 18);
				spawn(856042, 542.79f, 465.03f, 417.4f, (byte) 43);
				spawn(856042, 541.79f, 563.71f, 417.4f, (byte) 74);
				spawn(856042, 465.79f, 565.43f, 417.4f, (byte) 100);
			}
		}, 70000, 40000);
	}

	private void spawnGravityCrusher() {
		spawn(856045, 464.24f, 462.26f, 417.4f, (byte) 18);
		spawn(856045, 542.79f, 465.03f, 417.4f, (byte) 43);
		spawn(856045, 541.79f, 563.71f, 417.4f, (byte) 74);
		spawn(856045, 465.79f, 565.43f, 417.4f, (byte) 100);
	}

	private void spawnInfinitePain() {
		spawn(856048, 508.32f, 515.18f, 417.4f, (byte) 0);
		spawn(856049, 508.32f, 515.18f, 417.4f, (byte) 0);
	}

	private void addPercent() {
		percents.clear();
		Collections.addAll(percents, new Integer[] { 50, 25, 15, 5 });
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		addPercent();
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		percents.clear();
		despawnAdds();
		cancelTasks();
	}

	@Override
	protected void handleBackHome() {
		addPercent();
		super.handleBackHome();
		despawnAdds();
		cancelTasks();
		isHome.set(true);
		isSinkingFlag.set(false);
	}

	private void despawnAdds() {
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		deleteNpcs(instance.getNpcs(856045));
		deleteNpcs(instance.getNpcs(856042));
		deleteNpcs(instance.getNpcs(856046));
	}

	private void deleteNpcs(List<Npc> npcs) {
		for (Npc npc : npcs) {
			if (npc != null) {
				npc.getController().onDelete();
			}
		}
	}

	@Override
	protected void handleDied() {
		percents.clear();
		despawnAdds();
		super.handleDied();
		cancelTasks();
	}
}
