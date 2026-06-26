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
package org.lightning.digital.game.engines.spawn;

import java.util.HashSet;

import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.templates.spawns.SpawnGroup2;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;

import javolution.util.FastList;
import javolution.util.FastMap;

import com.aionemu.commons.services.CronService;

/**
 * @author ViAl
 */
public class CronSpawnsEngine {

	private static final FastList<SpawnGroup2> cronSpawns = new FastList<SpawnGroup2>();
	private static final FastMap<SpawnGroup2, HashSet<Integer>> cronSpawnInstanceMap = new FastMap<SpawnGroup2, HashSet<Integer>>();

	public static void spawnAll() {
		scheduleSpawn();
		scheduleDespawn();
	}
	
	private static void scheduleSpawn() {
		for (SpawnGroup2 spawn : cronSpawns) {
			HashSet<Integer> instances = cronSpawnInstanceMap.get(spawn);
			if (spawn.hasPool()) {
				for(SpawnTemplate sst : spawn.getSpawnTemplates())
					CronService.getInstance().schedule(() -> {
						for (Integer instanceId : instances) {
							spawn.resetTemplates(instanceId);
							for (int pool = 0; pool < spawn.getPool(); pool++) {
								SpawnTemplate template = spawn.getRndTemplate(instanceId);
								SpawnEngine.spawnObject(template, instanceId);
							}
						}
					}, sst.getCronSpawn().getSpawnCronExpression());
			}
			else {
				for(SpawnTemplate st : spawn.getSpawnTemplates()) {
					CronService.getInstance().schedule(() -> {
						for (Integer instanceId : instances)
								SpawnEngine.spawnObject(st, instanceId);
					}, st.getCronSpawn().getSpawnCronExpression());
				}
			}
		}
	}

	private static void scheduleDespawn() {
		for (SpawnGroup2 spawn : cronSpawns) {
			for(SpawnTemplate template : spawn.getSpawnTemplates())
				if(template.getCronSpawn().getDespawnCronExpression() != null)
					CronService.getInstance().schedule(() -> {
						VisibleObject object = template.getVisibleObject();
						if (object != null) {
							if (object instanceof Npc) {
								Npc npc = (Npc) object;
								if (!npc.getLifeStats().isAlreadyDead()	&& template.hasPool()) {
									spawn.setTemplateUse(npc.getInstanceId(), template, false);
								}
								npc.getController().cancelTask(TaskId.RESPAWN);
							}
							if (object.isSpawned()) {
								object.getController().onDelete();
							}
						}
					}, template.getCronSpawn().getDespawnCronExpression());
			}
		}
	

	/**
	 * @param spawnTemplate
	 */
	public static void addSpawnGroup(SpawnGroup2 spawn, int instanceId) {
		cronSpawns.add(spawn);
		HashSet<Integer> instances = cronSpawnInstanceMap.get(spawn);
		if (instances == null) {
			instances = new HashSet<Integer>();
			cronSpawnInstanceMap.put(spawn, instances);
		}
		instances.add(instanceId);
	}
}
