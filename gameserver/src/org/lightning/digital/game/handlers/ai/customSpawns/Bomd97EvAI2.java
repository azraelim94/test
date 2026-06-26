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
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.configs.main.GroupConfig;
import org.lightning.digital.game.controllers.observer.ItemUseObserver;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.handlers.ai.ActionItemNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_USE_OBJECT;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;


/**
 * @author Cheatkiller
 *
 */
@AIName("bomb96")
public class Bomd97EvAI2 extends ActionItemNpcAI2 {
	
  private static final Logger log = LoggerFactory.getLogger(Bomd97EvAI2.class);
  private Npc flag;
  private Future<?> boombTask;
  private Future<?> spawnTask;
  private List<Npc> helpers = new ArrayList<Npc>();
  private AtomicBoolean isBusy = new AtomicBoolean(false);
	
	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		flag = (Npc)spawn(832819, getOwner().getX(), getOwner().getY(), getOwner().getZ(), (byte) 0);
		rndSpawn(230787, 2, 5, false);
		rndSpawn(230793, 2, 5, false);
	}
	
	@Override
	protected void handleDialogStart(Player player) {
		if (!player.isInGroup2()) {
			PacketSendUtility.sendBrightYellowMessageOnCenter(player, "Используйте в группе!");
			return;
		}
		if (!isBusy.getAndSet(true)) {
		  	for (Player p: player.getCurrentTeam().getOnlineMembers()) {
		  		if (!MathUtil.isIn3dRange(player, p, GroupConfig.GROUP_MAX_DISTANCE)) {
					 continue;
				 }
		  		PacketSendUtility.sendBrightYellowMessageOnCenter(p, "Успейте разминировать бомбу за отведенное время");
		  	}
		  	if (boombTask == null) {
				sendTimer();
				startSpawnTask();
				boombTask = ThreadPoolManager.getInstance().schedule(() -> {
					cancelSpawnTask();
					spawnFailBoomb(231104, 30);
					getOwner().getController().onDelete();
				},2 * 60000);
			}
		  	handleUseItemStart(player);
		}
		else {
			PacketSendUtility.sendBrightYellowMessageOnCenter(player, "Таймер уже запущен");
		}
	}
		
	
	@Override
	protected void handleUseItemStart(final Player player) {
		final int delay = getTalkDelay();
		if (delay > 1) {
			final ItemUseObserver observer = new ItemUseObserver() {

				@Override
				public void abort() {
					player.getController().cancelTask(TaskId.ACTION_ITEM_NPC);
					PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, getObjectId()), true);
					PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), getObjectId(), 0, cancelBarAnimation));
					observers.remove(this);
					player.getObserveController().removeObserver(this);
					isBusy.set(false);
				}

			};

			player.getObserveController().addObserver(observer);
			observers.add(observer);
			PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), getObjectId(), getTalkDelay(), startBarAnimation));
			PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.START_QUESTLOOT, 0, getObjectId()), true);
			player.getController().addTask(TaskId.ACTION_ITEM_NPC, ThreadPoolManager.getInstance().schedule(() -> {
				PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.END_QUESTLOOT, 0, getObjectId()), true);
				PacketSendUtility.sendPacket(player, new SM_USE_OBJECT(player.getObjectId(), getObjectId(), getTalkDelay(), cancelBarAnimation));
				player.getObserveController().removeObserver(observer);
				observers.remove(observer);
				handleUseItemFinish(player);
			}, delay));
		}
		else {
			handleUseItemFinish(player);
		}
	}
	
	@Override
	protected void handleUseItemFinish(Player player) {
		cancelBoombTask();
		cancelSpawnTask();
		endTimer();
		super.handleUseItemFinish(player);
		getOwner().getController().scheduleRespawn();
		getOwner().getController().onDelete();
		if (player.isInTeam()) {
			for (Player p: player.getCurrentTeam().getOnlineMembers()) {
				if (!MathUtil.isIn3dRange(player, p, GroupConfig.GROUP_MAX_DISTANCE)) {
					continue;
				}
				log.info(p.getName()  + " was rewarded for bomb demine");
				AbyssPointsService.getInstance().increase(p, 200000);
				GloryPointsService.getInstance().increase(p, 40);
				ItemService.addItem(p, 186000242, 10); //seramium
				ItemService.addItem(p, 166030005, 1); //holy water
				PacketSendUtility.sendBrightYellowMessageOnCenter(p, "Бомба разминирована");
			}
		}
	}
	
	private void startSpawnTask() {
		spawnTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (isAlreadyDead())
				cancelSpawnTask();
			else {
				rndSpawn(230787, 1, 7, true);
				rndSpawn(230793, 1, 7, true);
			}
		}, 5000, 30000);
	}
	
	private void sendTimer() {
		getKnownList().doOnAllPlayers((Player) -> {
			PacketSendUtility.sendPacket(Player, new SM_QUEST_ACTION(0, 120));
		});
	}
	
	private void endTimer() {
		getKnownList().doOnAllPlayers((Player) -> {
			PacketSendUtility.sendPacket(Player, new SM_QUEST_ACTION(0, 0));
		});
	}
	
	private void cancelBoombTask() {
		if (boombTask != null && !boombTask.isCancelled()) {
			boombTask.cancel(true);
	  }
	}
	
	private void cancelSpawnTask() {
		if (spawnTask != null && !spawnTask.isCancelled()) {
			spawnTask.cancel(true);
	  }
	}

	
	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		cancelBoombTask();
		cancelSpawnTask();
		for (Npc npc : helpers) {
			npc.getController().onDelete();
		}
		if (flag != null)
			flag.getController().onDelete();
	}
	
	@Override
	protected void handleDied() {
		super.handleDied();
		cancelBoombTask();
		cancelSpawnTask();
		for (Npc npc : helpers) {
			npc.getController().onDelete();
		}
		if (flag != null)
			flag.getController().onDelete();
	}
	
	private void rndSpawn(int npcId, int count, int range, boolean delete) {
		for (int i = 0; i < count; i++) {
			SpawnTemplate template = rndSpawnInRange(npcId, range);
			Npc npc = (Npc)SpawnEngine.spawnObject(template, getPosition().getInstanceId());
			helpers.add(npc);
			if (delete) {
				ThreadPoolManager.getInstance().schedule(() -> {
					npc.getController().onDelete();
				},60000);
			}
		}
	}
	
	private void spawnFailBoomb(int npcId, int count) {
		log.info("Bomd demine is fail");
		for (int i = 0; i < count; i++) {
			SpawnTemplate template = rndSpawnInRange(npcId, Rnd.get(5, 20));
			Npc npc = (Npc)SpawnEngine.spawnObject(template, getPosition().getInstanceId());
			npc.setTarget(npc);
			npc.getController().useSkill(18560);
			ThreadPoolManager.getInstance().schedule(() -> {
				npc.getController().onDelete();
			},3000);
		}
	}
	
	private SpawnTemplate rndSpawnInRange(int npcId, int range) {
		float direction = Rnd.get(0, 199) / 100f;
		float x1 = (float) (Math.cos(Math.PI * direction) * range);
		float y1 = (float) (Math.sin(Math.PI * direction) * range);
		return SpawnEngine.addNewSingleTimeSpawn(getPosition().getMapId(), npcId, getPosition().getX() + x1, getPosition().getY()
				+ y1, getPosition().getZ(), (byte)Rnd.get(0, 100));
	}

}
