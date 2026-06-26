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
@AIName("1002001_boss_3")
public class _1002001_Boss3  extends AggressiveNpcAI2 {
	
	AtomicBoolean _80hp = new AtomicBoolean(false);
	AtomicBoolean _60hp = new AtomicBoolean(false);
	AtomicBoolean _50hp = new AtomicBoolean(false);
	AtomicBoolean _40hp = new AtomicBoolean(false);
	AtomicBoolean _30hp = new AtomicBoolean(false);
	AtomicBoolean _20hp = new AtomicBoolean(false);
	
	@Override
	protected void handleAttack(Creature creature) {
		super.handleAttack(creature);
		if(getOwner().getLifeStats().getHpPercentage() <= 80 && getOwner().getLifeStats().getHpPercentage() > 65) {
			if(_80hp.compareAndSet(false, true))
				spawnMinions();
		}
		if(getOwner().getLifeStats().getHpPercentage() <= 60 && getOwner().getLifeStats().getHpPercentage() > 55) {
			if(_60hp.compareAndSet(false, true))
				spawnMinions();
		}
		if(getOwner().getLifeStats().getHpPercentage() <= 50 && getOwner().getLifeStats().getHpPercentage() > 45) {
			if(_50hp.compareAndSet(false, true))
				spawnMinions50hp();
		}
		if(getOwner().getLifeStats().getHpPercentage() <= 40 && getOwner().getLifeStats().getHpPercentage() > 35) {
			if(_40hp.compareAndSet(false, true))
				spawnMinions();
		}
		if(getOwner().getLifeStats().getHpPercentage() <= 30 && getOwner().getLifeStats().getHpPercentage() > 25) {
			if(_30hp.compareAndSet(false, true))
				spawnMinions30hp();
		}
		if(getOwner().getLifeStats().getHpPercentage() <= 20 && getOwner().getLifeStats().getHpPercentage() > 15) {
			if(_20hp.compareAndSet(false, true))
				spawnMinions();
		}
	}
	
	private void spawnMinions() {
		NpcTemplate npcTemplate = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(1002001).getNpcTemplate(235632);
		spawn(npcTemplate, 482, 630, 396, (byte) 108);
		spawn(npcTemplate, 474, 636, 396, (byte) 107);
		spawn(npcTemplate, 485, 646, 396, (byte) 107);
		spawn(npcTemplate, 493, 637, 396, (byte) 102);
	}
	
	private void spawnMinions50hp() {
		NpcTemplate npcTemplate = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(1002001).getNpcTemplate(235633);
		spawn(npcTemplate, 494, 649, 396, (byte) 83);
		npcTemplate = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(1002001).getNpcTemplate(236083);
		spawn(npcTemplate, 476, 630, 396, (byte) 13);
	}
	
	private void spawnMinions30hp() {
		NpcTemplate npcTemplate = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(1002001).getNpcTemplate(235649);
		spawn(npcTemplate, 481, 648, 396, (byte) 106);
		spawn(npcTemplate, 479, 645, 396, (byte) 107);
		spawn(npcTemplate, 477, 643, 396, (byte) 107);
		spawn(npcTemplate, 474, 641, 396, (byte) 107);
	}
	
	private void spawn(NpcTemplate template, float x, float y, float z, byte h) {
		SpawnTemplate spawn = SpawnEngine.addNewSingleTimeSpawn(getOwner().getWorldId(), template.getTemplateId(), x, y, z, h);
		VisibleObjectSpawner.spawnEventNpc(spawn, template, getOwner().getInstanceId());
	}
}
