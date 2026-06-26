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
package org.lightning.digital.game.handlers.ai.customSpawns;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.handlers.ai.GeneralNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.custom.chests_spawner.ChestsSpawner;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author ViA;
 *
 */
@AIName("custom_chest_flag")
public class CustomChestFlagAI2 extends GeneralNpcAI2 {

	private long spawnTime = 0;
	private boolean chestNearby = false;
	private List<Integer> enterPlayers = new ArrayList<>();
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		this.spawnTime = System.currentTimeMillis();
		startChestTask();
	}
	
	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		enterPlayers.clear();
	}
	
	@Override
	protected void handleCreatureSee(Creature creature) {
		super.handleCreatureSee(creature);
		if(creature instanceof Player) {
			Player player = (Player) creature;
			if(enterPlayers.contains(player.getObjectId()))
				return;
			if(!isNearby(player))
				return;
			if(chestRevealed())
				return;
			enterPlayers.add(player.getObjectId());
			sendRestTime(player);
			TranslationService.getInstance().sendYellowMessage(player, 
				"Вы входите в зону ВОЗМОЖНОГО появления сундука с наградой",
				"You've entered reward chest possible spawn zone.");
		}
	}
	
	private void sendRestTime(Player player) {
		int restTime = (int) (ChestsSpawner.RESPAWN_DELAY / 1000 - (System.currentTimeMillis() - spawnTime) / 1000);
		PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, restTime));
	}
	
	private boolean chestRevealed() {
		return System.currentTimeMillis() - this.spawnTime > ChestsSpawner.RESPAWN_DELAY;
	}
	
	private void startChestTask() {
		ThreadPoolManager.getInstance().schedule(() -> {
			for(VisibleObject vo : getOwner().getKnownList().getVisibleObjects().values()) {
				if(vo instanceof Npc) {
					Npc npc = (Npc) vo;
					if(npc.getNpcId() == ChestsSpawner.CUSTOM_SPAWN_NPC_ID) {
						chestNearby = true;
						break;
					}
				}
			}
			if(!getOwner().isSpawned())
				return;
			for(Player player : getOwner().getKnownList().getKnownPlayers().values()) {
				if(isNearby(player))
					sendChestInfo(player);
			}
		}, ChestsSpawner.RESPAWN_DELAY + 1);
	}
	
	private void sendChestInfo(Player player) {
		if(chestNearby) {
			TranslationService.getInstance().sendYellowMessage(player, 
					"Недалеко от вас появился сундук с наградой.",
					"Reward chest appeared nearby.");
		}
		else {
			TranslationService.getInstance().sendYellowMessage(player, 
					"В данной зоне сундука с наградой нет",
					"There is no reward box in this zone");
		}
	}
	
	private boolean isNearby(Player player) {
		return MathUtil.getDistance(getOwner(), player) <= 100;
	}
}
