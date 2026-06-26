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
package org.lightning.digital.game.handlers.ai.instances.infinityShard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.engines.ai.managers.WalkManager;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Cheatkiller
 *
 */
@AIName("hyperion")
public class HyperionAI2 extends AggressiveNpcAI2 {

	private static final int SHIELD_SKILL_ID = 21254;
	private List<Integer> percents = new ArrayList<Integer>();

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		addPercent();
		SkillEngine.getInstance().applyEffectDirectly(SHIELD_SKILL_ID, getOwner(), getOwner(), 0);
	}

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	private synchronized void checkPercentage(int hpPercentage) {
		for (Integer percent : percents) {
			if (hpPercentage <= percent) {
				percents.remove(percent);
				switch (percent) {
				case 100:
				case 80:
				case 60:
				case 40:
					usePowerfulEnergyBlast();
					break;
				case 75:
					AI2Actions.useSkill(this, 21245);
					spawnSummons(231096);
					spawnAncientTyrhund();
					break;
				case 65:
					combo();// TODO start in Task
					break;
				case 55:
				case 25:
					AI2Actions.useSkill(this, 21245);
					ThreadPoolManager.getInstance().schedule(() -> {
						AI2Actions.targetSelf(HyperionAI2.this);
						AI2Actions.useSkill(HyperionAI2.this, 21253);
						spawnSummons(231097);
						spawnAncientTyrhund();
					}, 5000);
					break;
				case 50:
				case 15:
					AI2Actions.useSkill(this, 21245);
					ThreadPoolManager.getInstance().schedule(() -> {
						AI2Actions.targetSelf(HyperionAI2.this);
						AI2Actions.useSkill(HyperionAI2.this, 21253);
						spawnSummons(231098);
						spawnAncientTyrhund();
					}, 5000);
					break;
				case 45:
					AI2Actions.useSkill(this, 21245);
					ThreadPoolManager.getInstance().schedule(() -> {
						AI2Actions.targetSelf(HyperionAI2.this);
						AI2Actions.useSkill(HyperionAI2.this, 21253);
						spawnSummons(231099);
						spawnAncientTyrhund();
					}, 5000);
					break;

				}
				break;
			}
		}
	}

	private void spawnAncientTyrhund() {
		spawn(231103, 113.02703f, 140.92065f, 114.50903f, (byte) 0);
		spawn(231103, 117.32612f, 143.28151f, 114.50903f, (byte) 0);
		spawn(231103, 122.51532f, 132.23872f, 114.50903f, (byte) 0);
		spawn(231103, 128.51788f, 146.87315f, 114.50903f, (byte) 0);
		spawn(231103, 130.39738f, 128.78751f, 114.50903f, (byte) 0);
		spawn(231103, 134.41382f, 144.65814f, 114.50903f, (byte) 0);
		spawn(231103, 141.98439f, 134.14197f, 114.50903f, (byte) 0);
		spawn(231103, 143.54959f, 132.97408f, 114.50903f, (byte) 0);
	}

	private void spawnSummons(int npcId) {
		// TODO summons count increased?
		final Npc sum1 = (Npc) spawn(npcId, 112.005295f, 122.89348f, 123.30229f, (byte) 0);
		final Npc sum2 = (Npc) spawn(npcId, 148.12657f, 150.3456f, 123.72856f, (byte) 0);
		ThreadPoolManager.getInstance().schedule(() -> {
			startWalk(sum1, "hyperionGuards1");
			startWalk(sum2, "hyperionGuards2");
		}, 2000);
	}

	private void startWalk(Npc npc, String walkId) {
		npc.getSpawn().setWalkerId(walkId);
		WalkManager.startWalking((NpcAI2) npc.getAi2());
		npc.setState(1);
		PacketSendUtility.broadcastPacket(npc, new SM_EMOTION(npc, EmotionType.START_EMOTE2, 0, npc.getObjectId()));
	}

	private void combo() {
		AI2Actions.useSkill(this, 21250);
		ThreadPoolManager.getInstance().schedule(() -> {
			AI2Actions.useSkill(HyperionAI2.this, 21251);
		}, 3000);
	}

	private void usePowerfulEnergyBlast() {
		long time = 0;
		for (int i = 0; i < 3; i++) {
			time += 6000;
			ThreadPoolManager.getInstance().schedule(() -> {
				AI2Actions.useSkill(HyperionAI2.this, 21241);
			}, time);
		}
	}

	@Override
	protected void handleBackHome() {
		super.handleBackHome();
		addPercent();
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		percents.clear();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		percents.clear();
	}

	private void addPercent() {
		percents.clear();
		Collections.addAll(percents, new Integer[] { 100, 80, 75, 65, 60, 55, 50, 45, 40, 25, 15 });
	}

	@Override
	protected void handleCreatureSee(Creature creature) {
		super.handleCreatureSee(creature);
		if (creature instanceof Player)
			checkShield();
	}

	private void checkShield() {
		Npc gen1 = getOwner().getPosition().getWorldMapInstance().getNpc(231074);
		Npc gen2 = getOwner().getPosition().getWorldMapInstance().getNpc(231078);
		Npc gen3 = getOwner().getPosition().getWorldMapInstance().getNpc(231082);
		Npc gen4 = getOwner().getPosition().getWorldMapInstance().getNpc(231086);
		if (!isDead(gen1) || !isDead(gen2) || !isDead(gen3) && !isDead(gen4)) {
			SkillEngine.getInstance().applyEffectDirectly(SHIELD_SKILL_ID, getOwner(), getOwner(), 0);
		}
	}

	private boolean isDead(Npc npc) {
		return (npc == null || npc.getLifeStats().isAlreadyDead());
	}
}
