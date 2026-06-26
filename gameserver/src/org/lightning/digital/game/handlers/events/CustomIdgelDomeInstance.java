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
package org.lightning.digital.game.handlers.events;

import static org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME;

import java.util.concurrent.Future;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.engines.events.services.EventService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.DescriptionId;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.actions.PlayerActions;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.geometry.Point3D;
import org.lightning.digital.game.model.instance.InstanceScoreType;
import org.lightning.digital.game.model.instance.instancereward.CustomIdgelDomeReward;
import org.lightning.digital.game.model.instance.instancereward.IdgelDomeReward;
import org.lightning.digital.game.model.instance.playerreward.IdgelDomePlayerReward;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.network.aion.instanceinfo.IdgelDomeScoreInfo;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_INSTANCE_SCORE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
@EventID(10000)
public class CustomIdgelDomeInstance extends GeneralEventHandler {
	
	protected CustomIdgelDomeReward idgelDomeReward;
	private long instanceTime;
	private Future<?> instanceTask;
	private Future<?> timeCheckTask;
	private Future<?> spawnChestTask;
	private Future<?> spawnBossTask;
	private Future<?> spawnIdeEnergyTask;

	private void addPlayerToReward(Player player) {
		idgelDomeReward.addPlayerReward(new IdgelDomePlayerReward(player.getObjectId(), player.getEventSettings().getEventTeam()));
	}

	private boolean containPlayer(Integer object) {
		return idgelDomeReward.containPlayer(object);
	}

	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		if (!containPlayer(player.getObjectId())) {
			addPlayerToReward(player);
		}
		PacketSendUtility.sendPacket(player, new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 6, player.getObjectId()), idgelDomeReward, getTime()));
		PacketSendUtility.sendPacket(player, new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 7, player.getObjectId(), instance.getPlayersInside()), idgelDomeReward, getTime()));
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
	}

	private void startInstanceTask() {
		instanceTime = System.currentTimeMillis();
		ThreadPoolManager.getInstance().schedule(() -> {
			super.openAllDoors();
		}, 2 * 59 * 1000);
		ThreadPoolManager.getInstance().schedule(() -> {
			idgelDomeReward.setInstanceScoreType(InstanceScoreType.START_PROGRESS);
			sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 2, 0), idgelDomeReward, getTime()));
			sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 7, 0, instance.getPlayersInside()), idgelDomeReward, getTime()));
			bossSpawn();
			for (Player p : instance.getPlayersInside())
				super.cancelRoot(p);
			spawnIdeEngergy();
			//chest start spawn
			ThreadPoolManager.getInstance().schedule(() -> {
				spawnChestTask();
				spawnChestTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
					spawnChestTask();
				}, 5 * 60 * 1000, 5 * 60 * 1000);
			}, 5 * 60 * 1000);
		}, 2 * 60 * 1000);
		instanceTask = ThreadPoolManager.getInstance().schedule(() -> {
			stopInstance();
		}, 22 * 60 * 1000);
		
	}
	
	private void spawnIdeEngergy() {
		spawnIdeEnergyTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			Point3D point = null;
	    	float Rx = (float) Rnd.get(-2, 2);
	    	float Ry = (float) Rnd.get(-2, 2);
			switch(Rnd.get(0, 29)) {
				case 0:
					point = new Point3D(280.00867f, 238.88274f, 85.375f);
					break;
				case 1:
					point = new Point3D(294.65027f, 274.3337f, 90.36505f);
					break;
				case 2:
					point = new Point3D(209.18584f, 256.8443f, 85.17249f);
					break;
				case 3:
					point = new Point3D(272.3378f, 292.4274f, 89.31072f);
					break;
				case 4:
					point = new Point3D(266.35608f, 278.44217f, 85.34033f);
					break;
				case 5:
					point = new Point3D(266.35608f, 278.44217f, 85.34033f);
					break;
				case 6:
					point = new Point3D(305.10504f, 311.90793f, 79.86219f);
					break;
				case 7:
					point = new Point3D(218.77754f + Rx, 210.01488f + Ry, 79.86219f);
					break;
				case 8:
					point = new Point3D(201.71503f + Rx, 194.91075f + Ry, 79.86219f);
					break;
				case 9:
					point = new Point3D(207.26093f + Rx, 228.40112f + Ry, 79.975296f);
					break;
				case 10:
					point = new Point3D(199.48077f + Rx, 244.93388f + Ry, 82.53585f);
					break;
				case 11:
					point = new Point3D(212.02956f + Rx, 245.16733f + Ry, 82.635704f);
					break;
				case 12:
					point = new Point3D(204.86206f + Rx, 259.98297f + Ry, 85.17249f);
					break;
				case 13:
					point = new Point3D(228.49147f + Rx, 259.14127f + Ry, 89.225716f);
					break;
				case 14:
					point = new Point3D(228.49147f + Rx, 259.14127f + Ry, 89.225716f);
					break;
				case 15:
					point = new Point3D(240.44017f + Rx, 234.15927f + Ry, 92.97302f);
					break;
				case 16:
					point = new Point3D(253.71873f + Rx, 247.44237f + Ry, 92.94253f);
					break;
				case 17:
					point = new Point3D(264.46152f + Rx, 223.30254f + Ry, 89.31f);
					break;
				case 18:
					point = new Point3D(290.363f + Rx, 234.34332f + Ry, 89.3f);
					break;
				case 19:
					point = new Point3D(299.15704f + Rx, 258.41733f + Ry, 89.27f);
					break;
				case 20:
					point = new Point3D(288.68448f + Rx, 283.96835f + Ry, 92.971634f);
					break;
				case 21:
					point = new Point3D(275.99603f + Rx, 270.95178f + Ry, 92.94253f);
					break;
				case 22:
					point = new Point3D(264.91425f + Rx, 294.6127f + Ry, 89.29f);
					break;
				case 23:
					point = new Point3D(240.26009f + Rx, 284.79178f + Ry, 89.3f);
					break;
				case 24:
					point = new Point3D(322.18576f + Rx, 258.4865f + Ry, 85.17249f);
					break;
				case 25:
					point = new Point3D(317.50922f + Rx, 274.21152f + Ry, 82.1668f);
					break;
				case 26:
					point = new Point3D(329.54337f + Rx, 274.05835f + Ry, 82.232315f);
					break;
				case 27:
					point = new Point3D(322.64337f + Rx, 290.91113f + Ry, 79.902466f);
					break;
				case 28:
					point = new Point3D(309.56665f + Rx, 307.76706f + Ry, 79.86219f);
					break;
				case 29:
					point = new Point3D(326.81918f + Rx, 323.3281f + Ry, 79.86219f);
					break;
			}
			Npc ide = (Npc) super.spawnEventObject(855008, point.getX(), point.getY(), point.getZ(), (byte) 1, 0, 0);
			ThreadPoolManager.getInstance().schedule(() -> { ide.getController().delete(); }, 20 * 1000);
		}, 20 * 1000, 20 * 1000); 
	}
	
	private void spawnChestTask() {
		int box1 = 702581;
		int box2 = 702582;
		int box3 = 702583;
		switch(Rnd.get(0, 4)) {
			case 1:
				box1 = 702583;
				box2 = 702582;
				box3 = 702581;
				break;
			case 2:
				box1 = 702583;
				box2 = 702581;
				box3 = 702582;
				break;
			case 3:
				box1 = 702581;
				box2 = 702583;
				box3 = 702582;
				break;
			case 4:
				box1 = 702582;
				box2 = 702581;
				box3 = 702583;
				break;
		}
		super.spawnEventObject(box1, 253.07826f, 246.24838f, 92.94253f, (byte) 75, 0, 0);
		super.spawnEventObject(box2, 276.37427f, 271.68332f, 92.94253f, (byte) 15, 0, 0);
		if (Rnd.get(0, 1) == 0)
			super.spawnEventObject(box3, 264.17575f, 268.68796f, 86.16104f, (byte) 10, 0, 0);
		else
			super.spawnEventObject(box3, 274.22916f, 249.03209f, 85.81963f, (byte) 45, 0, 0);
	}

	private void bossSpawn() {
		spawnBossTask = ThreadPoolManager.getInstance().schedule(() -> {
			super.spawnEventObject(234190, 264.4382f, 258.58527f, 88.452042f, (byte) 31); // Destroyer Kunax
			sendMsg(1402598);
			sendMsg(1402367);
		}, 10 * 60 * 1000);
	}

	public void stopInstance() {
		if (idgelDomeReward.isRewarded()) {
			return;
		}
		idgelDomeReward.setInstanceScoreType(InstanceScoreType.END_PROGRESS);
		final EventTeam winningrace = idgelDomeReward.getWinningTeamByScore();
		instance.doOnAllPlayers((Player) -> {
			IdgelDomePlayerReward reward = idgelDomeReward.getPlayerReward(Player.getObjectId());
			if (Player.getEventSettings().getEventTeam() == winningrace) {
				reward.setBaseReward(IdgelDomeReward.winningPoints);
				rewardWinner(Player);
			} 
			else {
				reward.setBaseReward(IdgelDomeReward.looserPoints);
				rewardLooser(Player);
			}
			sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 6, Player.getObjectId()), idgelDomeReward, getTime()));
			sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 7, Player.getObjectId(), instance.getPlayersInside()), idgelDomeReward, getTime()));
			sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 5, Player.getObjectId()), idgelDomeReward, getTime()));
		});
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
					TeleportService2.teleportFromEvent(player);
					
				}
				EventService.getInstance().destroyInstance(instance);
			}
		}, 5 * 1000);
	}
	
	@Override
	public void rewardWinner(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 7, ObjectStatus.WINNER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLooser(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 7, ObjectStatus.LOOSER);
		super.endEvent(player);
	}

	@Override
	public void onEventDestroy() {
		isInstanceDestroyed = true;
		if (instanceTask != null && !instanceTask.isDone()) {
			instanceTask.cancel(true);
		}
		if (timeCheckTask != null && !timeCheckTask.isDone()) {
			timeCheckTask.cancel(true);
		}
		if (spawnChestTask != null && !spawnChestTask.isDone()) {
			spawnChestTask.cancel(true);
		}
		if (spawnBossTask != null && !spawnBossTask.isDone()) {
			spawnBossTask.cancel(true);
		}
		if (spawnIdeEnergyTask != null && !spawnIdeEnergyTask.isDone()) {
			spawnIdeEnergyTask.cancel(true);
		}
	}

	private void updatePoints(int points, EventTeam race, boolean check, int nameId, Player player, boolean end) {
		if (check && !idgelDomeReward.isStartProgress()) {
			return;
		}
		if (nameId != 0){
			PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1400237, new DescriptionId(nameId * 2 + 1), points));
		}
		idgelDomeReward.addPointsByTeam(race, points);
		sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 11, race.equals(EventTeam.BLUE) ? 0 : 1), idgelDomeReward, getTime()));
		int diff = Math.abs(idgelDomeReward.getGreenTeamScore().intValue() - idgelDomeReward.getBlueTeamScore().intValue());
		if (diff >= 30000 || end) {
			stopInstance();
		}
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		Player player = npc.getAggroList().getMostPlayerDamage();
		EventTeam team = player.getEventSettings().getEventTeam();
		boolean end = false;
		int points = 0;
		switch (npc.getNpcId()) {
			case 234186:
			case 234187:
			case 234189:
			case 234188:
				points = 120;
				break;
			case 234751:
			case 234752:
			case 234753:
				points = 200;
				break;
			case 234190:
				points = 6000;
				end = true;
				break;
		}
		if (points > 0) {
			updatePoints(points, team, true, npc.getObjectTemplate().getNameId(), player, end);
		}
	}

	@Override
	public void onEventCreate(WorldMapInstance instance) {
		super.onEventCreate(instance);
		idgelDomeReward = new CustomIdgelDomeReward(mapId, instanceId);
		idgelDomeReward.setInstanceScoreType(InstanceScoreType.PREPARING);
		startInstanceTask();
	}

	@Override
	public boolean onRevive(Player player, int skillId) {
		PacketSendUtility.sendPacket(player, STR_REBIRTH_MASSAGE_ME);
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		player.getGameStats().updateStatsAndSpeedVisually();
		idgelDomeReward.portToPosition(player, player.getEventSettings().getEventTeam());
		idgelDomeReward.getPlayerReward(player.getObjectId()).endResurrectionBuff(player);
		idgelDomeReward.getPlayerReward(player.getObjectId()).applyResurrectionBuff(player);  
		sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 4, player.getObjectId()), idgelDomeReward, getTime()));
		return true;
	}

	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0, player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		boolean showPacket = player.hasResurrectBase() ? false : true;
		if (showPacket) {
			PacketSendUtility.sendPacket(player, new SM_DIE(player.canUseRebirthRevive(), false, 0, 8));
		}
		sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 4, player.getObjectId()), idgelDomeReward));
		sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 3, player.getObjectId()), idgelDomeReward));
		sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 7, 0, instance.getPlayersInside()), idgelDomeReward, getTime()));
		if (lastAttacker instanceof Player) {
			if (((Player) lastAttacker).getEventSettings().getEventTeam() != player.getEventSettings().getEventTeam()) {
				int killPoints = 200;
				if (idgelDomeReward.isStartProgress() && getTime() >= 600000) { // After 10 minutes increase reward point{
					killPoints = 300; // TODO: Check on retail
				}
				updatePoints(killPoints, ((Player) lastAttacker).getEventSettings().getEventTeam(), true, 0, (Player) lastAttacker, false);
				PacketSendUtility.sendPacket((Player) lastAttacker, new SM_SYSTEM_MESSAGE(1400277, killPoints));
//				idgelDomeReward.getKillsByRace(lastAttacker.getRace()).increment();
			}
		}
		updatePoints(-100, player.getEventSettings().getEventTeam(), true, 0, player, false);
		return true;
	}
	
	@Override
	public void onLeaveEvent(Player player) {
		super.onLeaveEvent(player);
		sendPacket(new SM_INSTANCE_SCORE(new IdgelDomeScoreInfo(idgelDomeReward, 8, player.getEventSettings().getEventTeam().equals(EventTeam.BLUE) ? 0 : 1), idgelDomeReward, getTime()));
		if (player.isInAlliance2())
			PlayerAllianceService.removePlayer(player);
		else if (player.isInGroup2())
			PlayerGroupService.removePlayer(player);
		super.cancelRoot(player);
	}
	
	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		switch(npc.getNpcId()) {
			case 802193: {
				Npc repelling = (Npc) super.spawnEventObject(855010, 234.4599f, 194.21619f, 79.589996f, (byte) 119);
				Npc fx = (Npc) super.spawnEventObject(702405, 232.19067f, 185.85762f, 80.199997f, (byte) 75);
				Npc fx2 = (Npc) super.spawnEventObject(702405, 238.54938f, 200.84813f, 80f, (byte) 15);
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402368));
				ThreadPoolManager.getInstance().schedule(() -> {
					repelling.getController().delete();
					fx.getController().delete();
					fx2.getController().delete();
				}, 60000);
				npc.getController().die();
				break;
			}
			case 802192: {
				Npc repelling = (Npc) super.spawnEventObject(855010, 294.62436f, 324.11783f, 79.790443f, (byte) 119);
				Npc fx = (Npc) super.spawnEventObject(702405, 290.67102f, 317.26324f, 80.099998f, (byte) 75);
				Npc fx2 = (Npc) super.spawnEventObject(702405, 297.08356f, 332.35382f, 80.099998f, (byte) 15);
				PacketSendUtility.sendPacket(player, new SM_SYSTEM_MESSAGE(1402369));
				ThreadPoolManager.getInstance().schedule(() -> {
					repelling.getController().delete();
					fx.getController().delete();
					fx2.getController().delete();
				}, 60000);
				npc.getController().die();
				break;
			}
		}
	}

	private int getTime() {
		long result = System.currentTimeMillis() - instanceTime;
		if (result < 120000) {
			return (int) (120000 - result);
		} else if (result < 1320000) {
			return (int) (1200000 - (result - 120000));
		}
		return 0;
	}
	
	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		if(skill.getSkillTemplate().getCooldownId() == 10 || skill.getSkillTemplate().getCooldownId() == 2040) {
			TranslationService.getInstance().sendBrightYellowMessage(player, "Не возможно использовать", "Cant use skill.");
			return false;
		}
		return true;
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
