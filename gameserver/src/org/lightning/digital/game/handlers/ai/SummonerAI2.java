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
package org.lightning.digital.game.handlers.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.ai.Percentage;
import org.lightning.digital.game.model.ai.SummonGroup;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.world.World;

import com.aionemu.commons.utils.Rnd;

/**
 * @author xTz
 */
@AIName("summoner")
public class SummonerAI2 extends AggressiveNpcAI2 {

	private final List<Integer> spawnedNpc = new ArrayList<Integer>();

	private List<Percentage> percentage = Collections.emptyList();

	private int spawnedPercent = 0;

	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		checkPercentage(getLifeStats().getHpPercentage());
	}

	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		
		synchronized(spawnedNpc) {
			removeHelpersSpawn();
			spawnedNpc.clear();
		}
		
		percentage.clear();
	}

	@Override
	protected void handleBackHome() {
		super.handleBackHome();
		
		synchronized(spawnedNpc) {
			removeHelpersSpawn();
			spawnedNpc.clear();
		}
		
		spawnedPercent = 0;
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		percentage = DataManager.AI_DATA.getAiTemplate().get(getNpcId()).getSummons().getPercentage();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		removeHelpersSpawn();
		spawnedNpc.clear();
		percentage.clear();
	}

	private void removeHelpersSpawn() {
		for (Integer object : spawnedNpc) {
			VisibleObject npc = World.getInstance().findVisibleObject(object);
			if (npc != null && npc.isSpawned()) {
				npc.getController().onDelete();
			}
		}
	}
	
	protected void addHelpersSpawn(int objId) {	
		synchronized(spawnedNpc) {
			spawnedNpc.add(objId);
		}
	}

	private void checkPercentage(int hpPercentage) {
		for (Percentage percent : percentage) {
			if (spawnedPercent != 0 && spawnedPercent <= percent.getPercent()) {
				continue;
			}

			if (hpPercentage <= percent.getPercent()) {
				int skill = percent.getSkillId();
				if (skill != 0) {
					AI2Actions.useSkill(this, skill);
				}

				if (percent.isIndividual()) {
					handleIndividualSpawnedSummons(percent);
				}
				else if (percent.getSummons() != null) {
					handleBeforeSpawn(percent);
					for (SummonGroup summonGroup : percent.getSummons()) {
						final SummonGroup sg = summonGroup;
						ThreadPoolManager.getInstance().schedule(() -> {
							spawnHelpers(sg);
						}, summonGroup.getSchedule());
						
					}
				}
				spawnedPercent = percent.getPercent();
			}
		}
	}
	
	protected void spawnHelpers(SummonGroup summonGroup) {
		if (!isAlreadyDead() && checkBeforeSpawn()) {
			int count = 0;
			if (summonGroup.getCount() != 0) {
				count = summonGroup.getCount();
			}
			else {
				count = Rnd.get(summonGroup.getMinCount(), summonGroup.getMaxCount());
			}
			for (int i = 0; i < count; i++) {
						SpawnTemplate summon = null;
					if (summonGroup.getDistance() != 0) {
						summon = rndSpawnInRange(summonGroup.getNpcId(), summonGroup.getDistance());
					}
					else {
						summon = SpawnEngine.addNewSingleTimeSpawn(getPosition().getMapId(), summonGroup.getNpcId(),
							summonGroup.getX(), summonGroup.getY(), summonGroup.getZ(), summonGroup.getH());
					}
					VisibleObject npc = SpawnEngine.spawnObject(summon, getPosition().getInstanceId());
					addHelpersSpawn(npc.getObjectId());
			}
			handleSpawnFinished(summonGroup);
		}
	}

	protected SpawnTemplate rndSpawnInRange(int npcId, float distance) {
		float direction = Rnd.get(0, 199) / 100f;
		float x = (float) (Math.cos(Math.PI * direction) * distance);
		float y = (float) (Math.sin(Math.PI * direction) * distance);
		return SpawnEngine.addNewSingleTimeSpawn(getPosition().getMapId(), npcId, getPosition().getX() + x, getPosition().getY()
			+ y, getPosition().getZ(), getPosition().getHeading());
	}

	protected boolean checkBeforeSpawn() {
		return true;
	}
	
	protected void handleBeforeSpawn(Percentage percent) {
	}
	
	protected void handleSpawnFinished(SummonGroup summonGroup) {
	}
	
	protected void handleIndividualSpawnedSummons(Percentage percent) {
	}

}
