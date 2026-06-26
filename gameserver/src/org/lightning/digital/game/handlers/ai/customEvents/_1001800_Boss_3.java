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

import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.engines.spawn.models.VisibleObjectSpawner;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;


/**
 * @author ViAl
 *
 */
@AIName("1001800_boss_3")
public class _1001800_Boss_3  extends AggressiveNpcAI2 {
	
	AtomicBoolean minionsSpawned = new AtomicBoolean(false);
	
	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if(getOwner().getLifeStats().getHpPercentage() <= 50 && getOwner().getLifeStats().getHpPercentage() > 45) {
			if(minionsSpawned.compareAndSet(false, true))
				spawnMinions();
		}
	}
	
	private void spawnMinions() {
		NpcTemplate npcTemplate = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(1001800).getNpcTemplate(235925);
		spawn(npcTemplate, 489, 389, 396, (byte) 103);
		spawn(npcTemplate, 500, 641, 396, (byte) 43);
		spawn(npcTemplate, 484, 626, 396, (byte) 42);
		spawn(npcTemplate, 471, 641, 396, (byte) 104);
	}
	
	private void spawn(NpcTemplate template, float x, float y, float z, byte h) {
		SpawnTemplate spawn = SpawnEngine.addNewSingleTimeSpawn(getOwner().getWorldId(), template.getTemplateId(), x, y, z, h);
		VisibleObjectSpawner.spawnEventNpc(spawn, template, getOwner().getInstanceId());
	}
}
