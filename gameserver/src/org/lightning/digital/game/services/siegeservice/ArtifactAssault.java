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
package org.lightning.digital.game.services.siegeservice;

import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.siege.SiegeModType;
import org.lightning.digital.game.model.siege.SiegeRace;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Luzien
 * @modified Whoop
 * TODO: onAssaultFail(), if BalaurAssaulter fails to capture
 */
public class ArtifactAssault extends Assault<ArtifactSiege> {
	
	private boolean spawned = false;

	public ArtifactAssault(ArtifactSiege siege) {
		super(siege);
	}

	@Override
	public void scheduleAssault(int delay) {
		spawnTask = ThreadPoolManager.getInstance().schedule(() -> {
			spawnAttacker();
		}, delay * 60 * 1000); //Assault between 1h and 10h
	}

	@Override
	public void onAssaultFinish(boolean captured) {
		if (!spawned)
			return;
	
		if (captured) {
			siegeLocation.doOnAllPlayers((Player) -> {
				PacketSendUtility.sendPacket(Player, SM_SYSTEM_MESSAGE.STR_ABYSS_DRAGON_BOSS_KILLED);
			});
		}
	}
	
	private void spawnAttacker() {
		if (spawned)
			return;
		
		spawned = true;
		
		float x1 = (float) (boss.getX() + Math.cos(Math.PI * Rnd.get()));
		float y1 = (float) (boss.getY() + Math.sin(Math.PI * Rnd.get()));
		
		SpawnTemplate spawnTemplate = SpawnEngine.addNewSiegeSpawn(worldId, getAssaulterIdByBossLvl(), locationId, 
			SiegeRace.BALAUR, SiegeModType.ASSAULT, x1, y1, boss.getZ(), (byte) 0);
		Npc assaulter = (Npc) SpawnEngine.spawnObject(spawnTemplate, 1);
		assaulter.getAggroList().addHate(boss, 1000);
	}
	
	private int getAssaulterIdByBossLvl() {
		switch (boss.getLevel()) {
			case 40:
				return 276719;
			case 50:
				return 277016;
			default:
				return 251160;
		}
	}
}