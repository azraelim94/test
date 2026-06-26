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
package org.lightning.digital.game.handlers.events.instance;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticDoor;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
@EventID(8004)
public class HiddenTreasureSpirits_8004 extends GeneralEventHandler {

	private static final int[] KEYS_LIST = new int[] { 185000119, 185000184, 185000128 };
	private static final int FIRST_TIMER_DURATION = 10 * 60;
	private static final int SECOND_TIMER_DURATION = 3 * 60;
	private static final int PREPARE_TIMER_DURATION = 30;
	private long currStageStartTime;
	private long prepStageStartTime;
	private int currentStage;
	private Future<?> firstStageTask = null;
	private Future<?> secondStageTask = null;

	@Override
	public void onEventCreate(WorldMapInstance inst) {
		super.onEventCreate(inst);
		changeStage(1);
	}

	@Override
	public void onEventDestroy() {
		super.onEventDestroy();
		cancelFirstStageTask();
		cancelSecondStageTask();
	}

	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		player.getLifeStats().increaseHp(player.getLifeStats().getMaxHp());
		player.getLifeStats().increaseMp(player.getLifeStats().getMaxHp());
		sendTimer(player);
		ThreadPoolManager.getInstance().schedule(() -> {
			applyMorph(player);
			super.openDoor(430);
			if (currentStage == 0)
				applyRoot(player);
			else
				cancelRoot(player);
		}, 1000);
	}

	@Override
	public void onLeaveEvent(Player player) {
		super.onLeaveEvent(player);
		cancelMorph(player);
		removeKeys(player);
	}

	@Override
	public void onPlayerLogOut(Player player) {
		super.onPlayerLogOut(player);
		cancelMorph(player);
		removeKeys(player);
	}

	@Override
	public boolean onRevive(Player player, int skillId) {
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		applyMorph(player);
		player.getKnownList().doUpdate();
		sendTimer(player);
		return true;
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		switch (npc.getNpcId()) {
		case 235660: { // 1st boss
			super.openDoor(431);
			break;
		}
		case 235642: { // 2nd boss
			super.openDoor(428);
			super.spawnEventObject(235643, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading(), 0, 0);
			break;
		}
		case 235634: { // 3rd boss
			super.spawnEventObject(832925, 469f, 656f, 397f, (byte) 45, 0, 0);
			break;
		}
		case 235631:
		case 235632:
			npc.getController().onDelete();
			break;
		}
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch (npc.getNpcId()) {
		case 832925: // teleport
			Npc boss = instance.getNpc(235634); // 3rd boss
			if (boss != null && !boss.getLifeStats().isAlreadyDead())
				return;
			TeleportService2.teleportTo(player, player.getWorldId(), player.getInstanceId(), 425f, 694f, 399f,
					(byte) 44);
			changeStage(2);
			break;
		}
	}

	@Override
	public boolean canOpenDoor(StaticDoor door) {
		switch (door.getObjectTemplate().getDoorId()) {
		case 431: {
			Npc boss = instance.getNpc(235660);
			if (boss == null || boss.getLifeStats().isAlreadyDead())
				return false;
			else
				return true;
		}
		case 428: {
			Npc boss = instance.getNpc(235642);
			if (boss == null || boss.getLifeStats().isAlreadyDead())
				return false;
			else
				return true;
		}
		default:
			return false;
		}
	}

	private void applyMorph(Player player) {
		SkillEngine.getInstance().applyEffectDirectly(player.getRace() == Race.ELYOS ? 21831 : 21834, player, player,
				86400000);
	}

	private void cancelMorph(Player player) {
		player.getEffectController().removeEffect(player.getRace() == Race.ELYOS ? 21831 : 21834);
	}

	private void changeStage(int newStageId) {
		this.currentStage = 0;
		this.prepStageStartTime = System.currentTimeMillis();
		for (Player player : instance.getPlayersInside()) {
			sendTimer(player);
			applyRoot(player);
		}
		switch (newStageId) {
		case 1: {
			ThreadPoolManager.getInstance().schedule(() -> {
				currentStage = newStageId;
				startFirstStageTask();
				for (Player player : instance.getPlayersInside()) {
					cancelRoot(player);
					sendTimer(player);
				}
			}, PREPARE_TIMER_DURATION * 1000);
			break;
		}
		case 2: {
			ThreadPoolManager.getInstance().schedule(() -> {
				currentStage = newStageId;
				cancelFirstStageTask();
				startSecondStageTask();
				for (Player player : instance.getPlayersInside()) {
					cancelRoot(player);
					sendTimer(player);
				}
			}, PREPARE_TIMER_DURATION * 1000);
			break;
		}
		}
	}

	private void startFirstStageTask() {
		currStageStartTime = System.currentTimeMillis();
		firstStageTask = ThreadPoolManager.getInstance().schedule(() -> {
			announce("Время вышло", "Time is over");
			for (Player player : instance.getPlayersInside())
				TeleportService2.teleportToCapital(player);
		}, FIRST_TIMER_DURATION * 1000);
	}

	private void cancelFirstStageTask() {
		if (firstStageTask != null) {
			firstStageTask.cancel(false);
			firstStageTask = null;
		}
	}

	private void startSecondStageTask() {
		currStageStartTime = System.currentTimeMillis();
		secondStageTask = ThreadPoolManager.getInstance().schedule(() -> {
			announce("Время вышло", "Time is over");
			for (Player player : instance.getPlayersInside())
				TeleportService2.teleportToCapital(player);
		}, SECOND_TIMER_DURATION * 1000);
	}

	private void cancelSecondStageTask() {
		if (secondStageTask != null) {
			secondStageTask.cancel(false);
			secondStageTask = null;
		}
	}

	private void sendTimer(Player player) {
		switch (currentStage) {
		case 0: {
			int restTime = (int) (PREPARE_TIMER_DURATION - (System.currentTimeMillis() - prepStageStartTime) / 1000);
			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, restTime));
			break;
		}
		case 1: {
			int restTime = (int) (FIRST_TIMER_DURATION - (System.currentTimeMillis() - currStageStartTime) / 1000);
			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, restTime));
			break;
		}
		case 2: {
			int restTime = (int) (SECOND_TIMER_DURATION - (System.currentTimeMillis() - currStageStartTime) / 1000);
			PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, restTime));
			break;
		}
		}
	}

	private void removeKeys(Player player) {
		for (int i : KEYS_LIST) {
			player.getInventory().decreaseByItemId(i, 100);
		}
	}
	
	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		if(skill.getSkillTemplate().hasReturnEffect() || skill.getSkillTemplate().hasSummonGroupGate()
			||	skill.getSkillTemplate().hasEscape()) {
			return false;
		}
		return true;
	}
}
