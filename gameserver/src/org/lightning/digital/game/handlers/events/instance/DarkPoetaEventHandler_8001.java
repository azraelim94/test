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
package org.lightning.digital.game.handlers.events.instance;

import java.util.Map;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.TeleportType;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Gatherable;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.StaticDoor;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.instancereward.DarkPoetaReward;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.network.aion.instanceinfo.DarkPoetaScoreInfo;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_INSTANCE_SCORE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
@EventID(8001)
public class DarkPoetaEventHandler_8001 extends GeneralEventHandler {

	private Map<Integer, StaticDoor> doors;
	private final AtomicInteger specNpcKilled = new AtomicInteger();
	private Future<?> instanceTimer;
	private long startTime;
	private DarkPoetaReward instanceReward;
	private boolean isInstanceDestroyed;

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		Creature master = npc.getMaster();
		if (master instanceof Player)
			return;

		int npcId = npc.getNpcId();

		int points = calculatePointsReward(npc);
		if (instanceReward.getInstanceScoreType().isStartProgress()) {
			instanceReward.addNpcKill();
			instanceReward.addPoints(points);
			sendPacket(npc.getObjectTemplate().getNameId(), points);
		}
		switch (npcId) {
		case 214896:
		case 214895:
		case 214897:
			int killedCount = specNpcKilled.incrementAndGet();
			if (killedCount == 3) {
				super.spawnEventObject(214904, 275.34537f, 323.02072f, 130.9302f, (byte) 52, 0, 0);
			}
			break;
		case 214904:
			instanceReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
			instanceReward.setRank(checkRank(instanceReward.getPoints()));
			sendPacket(npc.getObjectTemplate().getNameId(), points);
			break;
		}
	}

	private int getTime() {
		long result = System.currentTimeMillis() - startTime;
		if (result < 5000) {
			return (int) (5000 - result);
		} else if (result < 14520000) {
			return (int) (14400000 - (result - 120000));
		}
		return 0;
	}

	private void sendPacket(final int nameId, final int point) {
		instance.doOnAllPlayers((Player player) -> {
			if (nameId != 0) {
				PacketSendUtility.sendPacket(player,
						new SM_SYSTEM_MESSAGE(1400237, new DescriptionId(nameId * 2 + 1), point));
			}
			PacketSendUtility.sendPacket(player,
					new SM_INSTANCE_SCORE(new DarkPoetaScoreInfo(instanceReward), instanceReward, getTime()));
		});
	}

	private int checkRank(int totalPoints) {
		int timeRemain = getTime();
		int rank = 0;
		if (timeRemain > 7200000 && totalPoints >= 17817) {
			super.spawnEventObject(215280, 1189f, 1244f, 141f, (byte) 76, 0, 0);
			rank = 1;
		} else if (timeRemain > 5400000 && totalPoints >= 15219) {
			super.spawnEventObject(215281, 1189f, 1244f, 141f, (byte) 76, 0, 0);
			rank = 2;
		} else if (timeRemain > 3600000 && totalPoints > 10913) {
			super.spawnEventObject(215282, 1189f, 1244f, 141f, (byte) 76, 0, 0);
			rank = 3;
		} else if (timeRemain > 1800000 && totalPoints > 6656) {
			super.spawnEventObject(215283, 1189f, 1244f, 141f, (byte) 76, 0, 0);
			rank = 4;
		} else if (timeRemain > 1) {
			super.spawnEventObject(215284, 1189f, 1244f, 141f, (byte) 76, 0, 0);
			rank = 5;
		} else {
			rank = 8;
		}
		super.spawnEventObject(700478, 298.24423f, 316.21954f, 133.29759f, (byte) 56);
		deletePortal();

		return rank;
	}

	private void deletePortal() {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed && getNpc(700478) != null)
				getNpc(700478).getController().onDelete();
		}, 300000);
	}

	private int calculatePointsReward(Npc npc) {
		int pointsReward = 0;

		// Special npcs
		switch (npc.getObjectTemplate().getTemplateId()) {
		// Generators
		case 214895:
		case 214896:
		case 214897:
			pointsReward = 7000;
			break;
		}
		PlayerGroup group = instance.getRegisteredGroup();
		if (group != null) {
			if (group.getLeaderObject().getAbyssRank().getRank().getId() >= 10)
				pointsReward = Math.round(pointsReward * 1.1f);
		}
		return pointsReward;
	}

	@Override
	public void onEnterEvent(final Player player) {
		super.onEnterEvent(player);
		if (instanceTimer == null) {
			startTime = System.currentTimeMillis();
			instanceTimer = ThreadPoolManager.getInstance().schedule(() -> {
				instanceReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
				sendPacket(0, 0);
				openDoors();
			}, 121000);
		}
		sendPacket(0, 0);
		instanceReward.addPoints(20000);
	}

	@Override
	public void onEventDestroy() {
		if (instanceTimer != null) {
			instanceTimer.cancel(false);
		}
		isInstanceDestroyed = true;
		doors.clear();
	}

	@Override
	public void onEventCreate(WorldMapInstance instance) {
		super.onEventCreate(instance);
		instanceReward = new DarkPoetaReward(mapId, instanceId);
		instanceReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		doors = instance.getDoors();
	}

	private void openDoors() {
		for (StaticDoor door : doors.values())
			if (door != null)
				door.setOpen(true);
	}

	@Override
	public void onGather(Player player, Gatherable gatherable) {
		instanceReward.addGather();
		sendPacket(0, instanceId);
	}

	@Override
	public boolean onDie(final Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
				player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);

		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), player.haveSelfRezItem(), 0, 8));
		return true;
	}

	@Override
	public void onExitEvent(Player player) {
		if (instanceReward.getInstanceScoreType().isEndProgress()) {
			TeleportService2.moveToInstanceExit(player, mapId, player.getRace());
		}
	}

	@Override
	public boolean onRevive(Player player, int skillId) {
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		super.teleportToEvent(player, TeleportType.NORMAL);
		player.getKnownList().doUpdate();
		return true;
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
