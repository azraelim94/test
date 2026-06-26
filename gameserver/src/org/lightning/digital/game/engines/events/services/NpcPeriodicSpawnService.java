/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.engines.events.services;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.world.WorldMapInstance;
import org.lightning.digital.game.world.WorldPosition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
public class NpcPeriodicSpawnService {

	private static final Logger log = LoggerFactory.getLogger(NpcPeriodicSpawnService.class);
	private int npcId;
	private int npcCount;
	private String notice;
	private long interval;
	private WorldMapInstance instance;
	private List<Npc> npcs;
	private List<WorldPosition> positions;
	private Future<?> task;

	public NpcPeriodicSpawnService(int npcId, int npcCount,  long interval, WorldMapInstance instance) {
		this.npcId = npcId;
		this.npcCount = npcCount;
		this.interval = interval;
		this.instance = instance;
		this.npcs = new ArrayList<>();
		this.positions = new ArrayList<>();
	}

	public void addPosition(WorldPosition wp) {
		this.positions.add(wp);
	}

	public void onInstanceDestroy() {
		if (this.positions != null)
			positions.clear();
		if (this.task != null) {
			this.task.cancel(true);
			this.task = null;
		}
	}

	public void startSpawn() {
		if (this.positions.size() < 1) {
			log.info("[NpcPeriodicSpawnService]: Error. Npc position null. NpcId: " + this.npcId + ".");
			return;
		}
		this.task = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			//despawn random npcs
			List<Npc> npcsToRemove = new ArrayList<Npc>();
			for (Npc npc : npcs) {
				if (!npc.getAggroList().getList().isEmpty())
					continue;
				else {
					npcsToRemove.add(npc);
					npc.getController().onDelete();
				}
			}
			this.npcs.removeAll(npcsToRemove);
			npcsToRemove.clear();
			npcsToRemove = null;
			//Spawn random npcs
			for (int i = 0; i < npcCount; i++) {
				WorldPosition pos = this.positions.get(Rnd.get(0, this.positions.size() - 1));
				Npc npc = (Npc) this.instance.getEventHandler().spawnEventObject(this.npcId, pos.getX(), pos.getY(), pos.getZ(), pos.getHeading(), 0, 0);
				this.npcs.add(npc);
			}
		}, 1 * 1000, this.interval);
	}
}
