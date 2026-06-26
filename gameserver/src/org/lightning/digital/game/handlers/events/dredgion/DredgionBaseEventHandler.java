/*
 *   Lightning Digital - Aion Game Server.
 *   Copyright (C) 2017 - 2019 Lightning Digital <lightning-digital.ru>
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package org.lightning.digital.game.handlers.events.dredgion;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apache.commons.lang3.mutable.MutableInt;
import org.lightning.digital.game.configs.main.GroupConfig;
import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.engines.quests.QuestEngine;
import org.lightning.digital.game.engines.quests.models.QuestEnv;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.actions.NpcActions;
import org.lightning.digital.game.model.actions.PlayerActions;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.playerreward.DredgionPlayerReward;
import org.lightning.digital.game.model.instance.playerreward.InstancePlayerReward;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_INSTANCE_SCORE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
@EventID(10100)
public class DredgionBaseEventHandler extends GeneralEventHandler {

	private static final long INSTANCE_START_DELAY = 2 * 60 * 1000;
	private static final long INSTANCE_END_DELAY = 40 * 60 * 1000 + INSTANCE_START_DELAY;
	private static final long INSTANCE_PORTAL_SPAWN_DELAY = 10 * 60 * 1000 + INSTANCE_START_DELAY;
	protected int surkanKills;
	protected CustomDredgionReward dredgionReward;
	protected boolean isInstanceDestroyed = false;
	protected AtomicBoolean isInstanceStarted = new AtomicBoolean(false);
	protected AtomicBoolean isInstanceFinished = new AtomicBoolean(false);
	protected AtomicBoolean isCaptainSpawned = new AtomicBoolean(false);
	protected AtomicBoolean isCaptainAttacked = new AtomicBoolean(false);
	private long instanceTime;
	private Future<?> instanceTask;
	private Future<?> captainAttackedMessageTask;
	private Future<?> portalSpawnTask;
	
	protected DredgionPlayerReward getPlayerReward(Player player) {
		if (dredgionReward.getPlayerReward(player.getObjectId()) == null) {
			addPlayerToReward(player);
		}
		return (DredgionPlayerReward) dredgionReward.getPlayerReward(player.getObjectId());
	}

	protected void captureRoom(EventTeam teamType, int roomId) {
		dredgionReward.getDredgionRoomById(roomId).captureRoom(teamType);
	}

	private void addPlayerToReward(Player player) {
		dredgionReward.addPlayerReward(new DredgionPlayerReward(player.getObjectId()));
	}

	private boolean containPlayer(Integer object) {
		return dredgionReward.containPlayer(object);
	}
	
	@Override
	public void onEventCreate(WorldMapInstance instance) {
		super.onEventCreate(instance);
		dredgionReward = new CustomDredgionReward(mapId, instanceId);
		dredgionReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		startInstanceTask();
		if (isInstanceStarted.compareAndSet(false, true)) {
			if (Rnd.get(1, 100) < 21) {
				sp(219265, 476.63f, 312.16f, 402.89807f, (byte) 97, 720000, "5540A84BAD08498B96C315281F6418D0BD825175");
			}
			if (Rnd.get(1, 100) < 21) {
				sp(219266, 485.403f, 596.602f, 390.944f, (byte) 90, 720000);
			}
			if (Rnd.get(1, 100) < 51) {
				switch(Rnd.get(2)) {
					case 0:
						super.spawnEventObject(219255, 421.89111f, 285.20471f, 409.7311f, (byte) 80);
						break;
					default:
						super.spawnEventObject(219255, 551.407f, 289.058f, 409.7311f, (byte) 80);
						break;
				}
			}
			int spawnTime = Rnd.get(10,15) * 60 * 1000 + 120000;
			sendMsgByTeam(1401417, EventTeam.NONE, spawnTime);
			sp(219270, 484.664f, 314.207f, 403.715f, (byte) 30, spawnTime);
		}
	}
	
	@Override
	public void onEnterEvent(final Player player) {
		super.onEnterEvent(player);
		if (!containPlayer(player.getObjectId())) {
			addPlayerToReward(player);
		}
		super.applyRoot(player);
		if (player.getEventSettings().getEventTeam() == EventTeam.GREEN) {
			TranslationService.getInstance().sendColorMessage(player, Color.GREEN, "Вы присоеденились к GREEN team.", "You joined the GREEN team.");
		}
		else if (player.getEventSettings().getEventTeam() == EventTeam.BLUE) {
			TranslationService.getInstance().sendColorMessage(player, Color.BLUE, "Вы присоеденились к BLUE team.", "You joined the BLUE team.");
		}
		player.getLifeStats().increaseHp(TYPE.NATURAL_HP, player.getLifeStats().getMaxHp(), 0, LOG.HEAL);
		player.getLifeStats().increaseMp(TYPE.NATURAL_MP, player.getLifeStats().getMaxMp(), 0, LOG.MPHEAL);
		player.getCommonData().setDp(0);
		player.getEffectController().removeNoEventEffects();
		sendPacket();
	}

	protected void startInstanceTask() {
		instanceTime = System.currentTimeMillis();
		ThreadPoolManager.getInstance().schedule(() -> {
			openDoor(173);
			openDoor(4);
			dredgionReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
			sendPacket();
			for(Player p : instance.getPlayersInside())
				cancelRoot(p);
		}, INSTANCE_START_DELAY);
		
		instanceTask = ThreadPoolManager.getInstance().schedule(() -> {
			stopInstance(dredgionReward.getWinningTeamByScore());
		}, INSTANCE_END_DELAY);
		
		portalSpawnTask = ThreadPoolManager.getInstance().schedule(() -> {
			super.spawnEventObject(730558, 415.034f, 174.004f, 433.940f, (byte) 0, 34);
			super.spawnEventObject(730559, 572.038f, 185.252f, 433.940f, (byte) 0, 10);
			sendMsgByTeam(1401424, EventTeam.NONE, 720000);
		}, INSTANCE_PORTAL_SPAWN_DELAY);
	}

	protected void stopInstance(EventTeam teamType) {
		if(this.isInstanceFinished.compareAndSet(false, true)) {
			stopInstanceTask();
			cancelCaptainAttackedTask();
			dredgionReward.setWinningTeam(teamType);
			dredgionReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
			doReward();
			sendPacket();
			if (this.portalSpawnTask != null && this.portalSpawnTask.isDone()) {
				this.portalSpawnTask.cancel(true);
				this.portalSpawnTask = null;
			}
		}
	}

	public void doReward() {
		for (Player player : instance.getPlayersInside()) {
			InstancePlayerReward playerReward = getPlayerReward(player);
			float abyssPoint = playerReward.getPoints() * 10; // to do finde on what depend this modifier
			if (player.getEventSettings().getEventTeam() == dredgionReward.getWinningTeam()) {
				abyssPoint += dredgionReward.getWinnerPoints();
					rewardWinner(player);
			}
			else {
				abyssPoint += dredgionReward.getLooserPoints();
					rewardLooser(player);
			}
			AbyssPointsService.getInstance().increase(player, (int) abyssPoint);
			QuestEnv env = new QuestEnv(null, player, 0, 0);
			QuestEngine.getInstance().onDredgionReward(env);
		}
		for (Npc npc : instance.getNpcs()) {
			npc.getController().onDelete();
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				for (Player player : instance.getPlayersInside()) {
					if (PlayerActions.isAlreadyDead(player)) {
						PlayerReviveService.duelRevive(player);
					}
					super.cancelRoot(player);
					checkBalance();
					TeleportService2.teleportFromEvent(player);
				}
				EventService.getInstance().destroyInstance(instance);
			}
		}, 10 * 1000);
	}
	
	@Override
	public void rewardWinner(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 19, ObjectStatus.WINNER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLooser(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 19, ObjectStatus.LOOSER);
		super.endEvent(player);
	}
	
	@Override
	public boolean onRevive(Player player, int skillId) {
		super.onRevive(player, skillId);
 		SkillEngine.getInstance().applyEffectDirectly(19145, player, player, 5000);
		dredgionReward.portToPosition(player);
		return true;
	}

	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0, player.equals(lastAttacker) ? 0
			: lastAttacker.getObjectId()), true);

		PacketSendUtility.sendPacket(player, new SM_DIE(player.haveSelfRezEffect(), false, 0, 8));
		int points = 100;

		if(lastAttacker instanceof Player) {
			Player killer = (Player) lastAttacker;
			if(killer.getEventSettings().getEventTeam() != player.getEventSettings().getEventTeam()) {
				updateScore((Player) lastAttacker, player, points, true);
			}
		}
		updateScore(player, player, -points, false);
		return true;
	}

	private MutableInt getPointsByTeam(EventTeam team) {
		return dredgionReward.getPointsByTeam(team);
	}

	private void addPointsByTeam(EventTeam team, int points) {
		dredgionReward.addPointsByTeam(team, points);
	}

	private void addPointToPlayer(Player player, int points) {
		getPlayerReward(player).addPoints(points);
	}

	private void addPvPKillToPlayer(Player player) {
		getPlayerReward(player).addPvPKillToPlayer();
	}

	private void addBalaurKillToPlayer(Player player) {
		getPlayerReward(player).addMonsterKillToPlayer();
	}

	protected void updateScore(Player player, Creature target, int points, boolean pvpKill) {
		if (points == 0 || player == null)
			return;
		
		// group score
		addPointsByTeam(player.getEventSettings().getEventTeam(), points * 3);

		if (dredgionReward.getBossPoints())
			spawnBoss();

		// player score
		List<Player> playersToGainScore = new ArrayList<>();

		if (target != null && player.isInGroup2()) {
			for (Player member : player.getPlayerGroup2().getOnlineMembers()) {
				if (member.getLifeStats().isAlreadyDead()) {
					continue;
				}
				if (MathUtil.isIn3dRange(member, target, GroupConfig.GROUP_MAX_DISTANCE)) {
					playersToGainScore.add(member);
				}
			}
		}
		else {
			playersToGainScore.add(player);
		}

		for (Player playerToGainScore : playersToGainScore) {
			addPointToPlayer(playerToGainScore, points / playersToGainScore.size());
			if (target instanceof Npc) {
				PacketSendUtility.sendPacket(playerToGainScore, new SM_SYSTEM_MESSAGE(1400237, new DescriptionId(((Npc) target).getObjectTemplate().getNameId() * 2 + 1), points));
			}
			else if (target instanceof Player) {
				PacketSendUtility.sendPacket(playerToGainScore, new SM_SYSTEM_MESSAGE(1400237, target.getName(), points));
			}
		}

		// recalculate point multiplier
		int pointDifference = getPointsByTeam(EventTeam.GREEN).intValue() - (getPointsByTeam(EventTeam.BLUE)).intValue();
		if (pointDifference < 0) {
			pointDifference *= -1;
		}
		// pvpKills for pvp and balaurKills for pve
		if (pvpKill && points > 0) {
			addPvPKillToPlayer(player);
		}
		else if (target instanceof Npc && ((Npc) target).getRace().equals(Race.DRAKAN)){
			addBalaurKillToPlayer(player);
		}
		sendPacket();
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		Player mostPlayerDamage = npc.getAggroList().getMostPlayerDamage();
		if (mostPlayerDamage == null || dredgionReward.getInstanceScoreType() != InstanceScoreType.START_PROGRESS) {
			return;
		}
		EventTeam team = mostPlayerDamage.getEventSettings().getEventTeam();
		switch (npc.getNpcId()) {
			case 701441:
			case 701442:
				onDieSurkan(npc, mostPlayerDamage, 400);
				return;
			case 701443:
			case 701451:
			case 701452:
			case 701453:
			case 701454:
				onDieSurkan(npc, mostPlayerDamage, 700);
				return;
			case 701448:
			case 701449:
				onDieSurkan(npc, mostPlayerDamage, 800);
				return;
			case 701450:
				onDieSurkan(npc, mostPlayerDamage, 900);
				return;
			case 701444:
			case 701445:
				onDieSurkan(npc, mostPlayerDamage, 1000);
				return;
			case 701446:
			case 701447:
				onDieSurkan(npc, mostPlayerDamage, 1100);
				return;
			case 730572:
				super.spawnEventObject(730566, 446.729f, 493.224f, 395.938f, (byte) 0, 12);
				NpcActions.delete(npc);
				return;
			case 730573:
				super.spawnEventObject(730567, 520.404f, 493.261f, 395.938f, (byte) 0, 133);
				NpcActions.delete(npc);
				return;
			case 730570:
				sendMsgByTeam(1401418, team, 0);
				super.spawnEventObject(730560, 396.979f, 184.392f, 433.940f, (byte) 0, 42);
				break;
			case 730571:
				sendMsgByTeam(1401418, team, 0);
				super.spawnEventObject(730561, 554.64f, 173.535f, 433.940f, (byte) 0, 9);
				break;
			case 219271:
				sendMsgByTeam(1401419, EventTeam.NONE, 0);
				if (team.equals(EventTeam.GREEN)) {
					super.spawnEventObject(730562, 496.178f, 761.770f, 390.805f, (byte) 0, 186);
				}
				else {
					super.spawnEventObject(730563, 473.759f, 761.864f, 390.805f, (byte) 0, 33);
				}
				return;
			case 219270:
				updateScore(mostPlayerDamage, npc, 1000, false);
				return;
			case 219264:
				if (!dredgionReward.isRewarded()) {
					updateScore(mostPlayerDamage, npc, 1000, false);
					EventTeam winningTeam = dredgionReward.getWinningTeamByScore();
					stopInstance(winningTeam);
				}
				return;
			case 701439:
				updateScore(mostPlayerDamage, npc, 100, false);
				NpcActions.delete(npc);
				return;
			case 219242:
			case 219240:
			case 219243:
			case 219244:
				updateScore(mostPlayerDamage, npc, 30, false);
				NpcActions.delete(npc);
				return;
		}
		int hpGauge = npc.getObjectTemplate().getHpGauge();
		if (hpGauge <= 5) {
			updateScore(mostPlayerDamage, npc, 12, false);
		}
		else if (hpGauge <= 9) {
			updateScore(mostPlayerDamage, npc, 32, false);
		}
		else {
			updateScore(mostPlayerDamage, npc, 42, false);
		}
	}
	
	private void onDieSurkan(Npc npc, Player mostPlayerDamage, int points) {
		EventTeam team = mostPlayerDamage.getEventSettings().getEventTeam();
		captureRoom(team, npc.getNpcId() + 14 - 701454);
		for (Player player : instance.getPlayersInside()) {
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400199, new DescriptionId(team.equals(EventTeam.GREEN) ? 1800483 : 1800481), new DescriptionId(npc.getObjectTemplate().getNameId() * 2 + 1)));
		}
		/*if (++surkanKills == 5) {
			spawn(219264, 485.423f, 808.826f, 416.868f, (byte) 30);
			sendMsgByRace(1401416, Race.PC_ALL, 0);
		}*/
		getPlayerReward(mostPlayerDamage).captureZone();
		updateScore(mostPlayerDamage, npc, points, false);
		NpcActions.delete(npc);
	}

	@Override
	public void onEventDestroy() {
		stopInstanceTask();
		isInstanceDestroyed = true;
		dredgionReward.clear();
		doors.clear();
	}

	private void sendPacket() {
		instance.doOnAllPlayers((Player) -> {
            PacketSendUtility.sendPacket(Player, new SM_INSTANCE_SCORE(new CustomDredgionScoreInfo(dredgionReward, instance.getPlayersInside()), dredgionReward, getTime()));
        });
	}

	private int getTime() {
		long result = System.currentTimeMillis() - instanceTime;
		if (result < 120000) {
			return (int) (120000 - result);
		}
		else if (result < 2520000) {
			return (int) (2400000 - (result - 120000));
		}
		return 0;
	}

	protected void sp(final int npcId, final float x, final float y, final float z, final byte h, final int time) {
		sp(npcId, x, y, z, h, 0, time);
	}

	protected void sp(final int npcId, final float x, final float y, final float z, final byte h, final int staticId, final int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			if (!isInstanceDestroyed) {
				super.spawnEventObject(npcId, x, y, z, h, staticId);
			}
		}, time);
	}

	protected void sendMsgByTeam(final int msg, final EventTeam team, int time) {
		ThreadPoolManager.getInstance().schedule(() -> {
			instance.doOnAllPlayers((Player) -> {
				if (Player.getEventSettings().getEventTeam() == team || team.equals(EventTeam.NONE)) {
					PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(msg));
				}
			});
		}, time);
	}

	private void stopInstanceTask() {
		if (instanceTask != null) {
			instanceTask.cancel(true);
		}
	}
	
	@Override
	public void onLeaveEvent(Player player) {
		super.onLeaveEvent(player);
		if(player.isInGroup2())
			PlayerGroupService.removePlayer(player);
		cancelRoot(player);
		checkBalance();
//		checkForLeave(player);
	}
	

	public void onSpawnedNpc(Npc npc) {
		if (npc.getNpcId() == 219264) {
			npc.getLifeStats().setCurrentHp((int) (npc.getLifeStats().getCurrentHp() * 2));
		}
	}
	

	public boolean isHoldPersecutionDistanceNpc(Npc npc) {
		return true;
	}
	
	@Override
	public void onAttack(Creature attacked, Creature attacker, int damage) {
		super.onAttack(attacked, attacker, damage);
		if(attacked instanceof Npc) {
			Npc npc = (Npc) attacked;
			if(npc.getNpcId() == 219264 && isCaptainAttacked.compareAndSet(false, true)) {
				startCaptainAttackedTask();
			}
		}
	}
	
	private void startCaptainAttackedTask() {
		this.captainAttackedMessageTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			instance.doOnAllPlayers((Player) -> {
				PacketSendUtility.sendPacket(Player, new SM_SYSTEM_MESSAGE(1400198, new DescriptionId(326138 * 2 + 1)));
			});
		}, 0, 15 * 1000);
	}
	
	private void cancelCaptainAttackedTask() {
		if(this.captainAttackedMessageTask != null) {
			this.captainAttackedMessageTask.cancel(false);
			this.captainAttackedMessageTask = null;
		}
	}

	private void checkBalance() {
		ThreadPoolManager.getInstance().schedule(() -> {
			if(!isInstanceFinished.get() && !isCaptainSpawned.get()) {
				int greenTeamInside = 0;
				int blueTeamInside = 0;
				for(Player e : instance.getPlayersInside()) {
					if(e.getEventSettings().getEventTeam() == EventTeam.GREEN)
						greenTeamInside++;
					else
						blueTeamInside++;
				}
				if(greenTeamInside == 0 || blueTeamInside == 0 && !this.isCaptainSpawned.get()) {
					spawnBoss();
				}
			}
		}, 10 * 1000);
	}
	
	private void spawnBoss() {
		if (!this.isCaptainSpawned.getAndSet(true)) {
			if (instance.getNpc(219264) == null) {
				super.spawnEventObject(219264, 485.423f, 808.826f, 416.868f, (byte) 30);
				sendMsgByTeam(1401416, EventTeam.NONE, 0);	
			}
		}	
	}

//	private void checkForLeave(Player player) { TODO need refactore
//		if(this.isCaptainSpawned.get() || this.isInstanceFinished.get())
//			return;
//		
//		ThreadPoolManager.getInstance().schedule(new Runnable() {
//			@Override
//			public void run() {
//				if(instance.isInInstance(player.getObjectId()) || isInstanceFinished.get())
//					return;
//
//				PortalCooldown cd = player.getPortalCooldownList().getEventCooldown(eventTemplate.getEventId());
//				while(cd.getEnterCount() < eventTemplate.getMaxEnterCount())
//					cd.increaseEnterCount();
//				if(player.isOnline())
//					PacketSendUtility.sendMessage(player, "You've leaved event and got addition entrance cooldown.");
//				else
//					DAOManager.getDAO(PortalCooldownsDAO.class).storePortalCooldowns(player);
//			}
//		}, 5 * 60 * 1000);
//	}
	
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch(npc.getNpcId()) {
			case 730562: { //GREEN
				if (player.getEventSettings().getEventTeam() == EventTeam.GREEN)
					super.teleportToEvent(player, 485.5936f, 859.6671f, 417.98563f);
				else
					TranslationService.getInstance().sendTranslationMessage(player, 100048);
				break;
			}
			case 730563: { //BLUE
				if (player.getEventSettings().getEventTeam() == EventTeam.BLUE)
					super.teleportToEvent(player, 485.5936f, 859.6671f, 417.98563f);
				else
					TranslationService.getInstance().sendTranslationMessage(player, 100048);
				break;
			}
		}
	}
	
	@Override
	public TribeClass getTribe(Player player) {
		switch(player.getEventSettings().getEventTeam()) {
			case GREEN:
				return TribeClass.GUARD;
			case BLUE:
				return TribeClass.GUARD_DARK;
			default:
				return null;
		}
	}
}
