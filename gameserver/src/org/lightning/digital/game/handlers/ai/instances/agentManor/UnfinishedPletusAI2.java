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
package org.lightning.digital.game.handlers.ai.instances.agentManor;

import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 *
 * @author xTz
 */
@AIName("unfinished_pletus")
public class UnfinishedPletusAI2 extends GeneralNpcAI2 {

	private Future<?> phaseTask;
	private Future<?> skillTask;
	private AtomicBoolean isHome = new AtomicBoolean(true);
	private AtomicBoolean isSpawnedHelpers = new AtomicBoolean(false);

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if (isHome.compareAndSet(true, false)) {
			getPosition().getWorldMapInstance().getDoors().get(26).setOpen(false);
			startPhaseTask();
			sendMsg(1500466);
		}
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private void checkPercentage(int hpPercentage) {
		if (hpPercentage <= 75) {
			if (isSpawnedHelpers.compareAndSet(false, true)) {
				startWalker((Npc) spawn(282146, 880.497f, 1091.01f, 91.2582f, (byte) 0), "3001500001");
				startWalker((Npc) spawn(282146, 880.497f, 1091.01f, 91.2582f, (byte) 0), "3001500002");
			}
		}
	}

	private void startWalker(Npc npc, String walkerId) {
		npc.getSpawn().setWalkerId(walkerId);
		WalkManager.startWalking((NpcAI2) npc.getAi2());
		npc.setState(1);
		PacketSendUtility.broadcastPacket(npc, new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
	}

	private void cancelPhaseTask() {
		if (phaseTask != null && !phaseTask.isDone()) {
			phaseTask.cancel(true);
		}
	}

	private void cancelSkillTask() {
		if (skillTask != null && !skillTask.isDone()) {
			skillTask.cancel(true);
		}
	}

	private void startPhaseTask() {
		phaseTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead()) {
				cancelPhaseTask();
			}
			else {
				sendMsg(1500467);
				SkillEngine.getInstance().getSkill(getOwner(), 19304, 60, getOwner()).useNoAnimationSkill();
				ThreadPoolManager.getInstance().schedule(() -> {
					if (!isAlreadyDead()) {
						sendMsg(1500469);
						SkillEngine.getInstance().getSkill(getOwner(), 19300, 60, getOwner()).useNoAnimationSkill();
						starSkillEvent();
					}
				}, 3000);
			}
		}, 34000, 60000);
	}

	private void starSkillEvent() {
		skillTask = ThreadPoolManager.getInstance().schedule(() -> {
			if (!isAlreadyDead()) {
				sendMsg(1500468);
				SkillEngine.getInstance().getSkill(getOwner(), 19303, 60, getOwner()).useNoAnimationSkill();
			}
		}, 30000);
	}

	private void deleteHelpers() {
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		if (instance != null) {
			deleteNpcs(instance.getNpcs(282148));
			deleteNpcs(instance.getNpcs(282146));
		}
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
		sendMsg(1500470);
		cancelSkillTask();
		cancelPhaseTask();
		WorldMapInstance instance = getPosition().getWorldMapInstance();
		if (instance != null) {
			instance.getDoors().get(26).setOpen(true);
			instance.getDoors().get(158).setOpen(true);
			instance.getDoors().get(10).setOpen(true);
		}
		super.handleDied();
		deleteHelpers();
		AI2Actions.deleteOwner(this);
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		cancelPhaseTask();
		cancelSkillTask();
		deleteHelpers();
	}

	@Override
	protected void handleBackHome() {
		super.handleBackHome();
		cancelPhaseTask();
		cancelSkillTask();
		getPosition().getWorldMapInstance().getDoors().get(26).setOpen(true);
		isSpawnedHelpers.set(false);
		isHome.set(true);
		deleteHelpers();
	}
}