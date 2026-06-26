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
package org.lightning.digital.game.handlers.events;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.model.templates.item.actions.SkillUseAction;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_LEGION_UPDATE_TITLE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * @author WeRn
 *
 */
@EventID(9000)
public class BattleOfGods_9000 extends GeneralEventHandler {

	private static final Logger log = LoggerFactory.getLogger("CUSTOM_EVENTS_LOG");

	protected static final long START_DELAY = 30 * 1000;
	protected final int ELYOS_GOD_ID = 219488;
	protected final int ASMOS_GOD_ID = 219491;

	protected final int[] ELYOS_GOD_SKILLS = new int[] { 18710, 18987, 18711, 18986, 18712, 18713, 18709, 18704 };
	protected final int[] ASMOS_GOD_SKILLS = new int[] { 18704, 18705, 18706, 18709, 18710, 18711, 18712, 18713, 18985,
			18986, 18987 };

	private Future<?> spawnTask;
	private long startTime;
	protected List<Integer> players = new ArrayList<Integer>();
	protected int playersPerTeam = 12;

	protected AtomicBoolean isStarted = new AtomicBoolean(false);
	protected AtomicBoolean isFinished = new AtomicBoolean(false);
	protected List<Integer> teams = new ArrayList<Integer>();

	@Override
	public void onEventCreate(WorldMapInstance inst) {
		super.onEventCreate(inst);
		startTime = System.currentTimeMillis();
		scheduleStart();
		this.playersPerTeam = eventTemplate.getRegProperties().getPlayersRequired()
				/ eventTemplate.getRegProperties().getTeamsRequired();
	}

	private void scheduleStart() {
		isStarted.set(false);
		ThreadPoolManager.getInstance().schedule(() -> {
			startTime = System.currentTimeMillis();
			startSpawnTask();
			for (Player player : instance.getPlayersInside()) {
				cancelRoot(player);
				sendTimerIfNotFinished(player);
			}
			isStarted.set(true);
		}, START_DELAY);
	}

	@Override
	public TribeClass getTribe(Player player) {
		if (isRedTeam(player)) {
			return TribeClass.PC_DARK;
		} else if (isBlueTeam(player)) {
			return TribeClass.PC;
		} else {
			return null;
		}
	}

	@Override
	public void onRegisterOnEvent(Player player) {
		if (player.isInTeam()) {
			if (player.isInGroup2())
				super.setGroupTypeIfNot(player.getPlayerGroup2(), TeamType.AUTO_GROUP);
			else
				super.setAllianceTypeIfNot(player.getPlayerAlliance2(), TeamType.AUTO_ALLIANCE);
			if (!teams.contains(player.getCurrentTeamId())) {
				teams.add(player.getCurrentTeamId());
			}
		}
	}

	@Override
	public void onEnterEvent(final Player player) {
		super.onEnterEvent(player);
		if (isRedTeam(player)) {
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Убейте Кайсинеля!",
					"Kill Kaisinel!");
		} else {
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Убейте Маркутана!",
					"Kill Marchutan!");
		}
		teleportToStartPoint(player);
		sendTimerIfNotFinished(player);
		removeCooldowns(player);
		if (!isStarted.get())
			applyRoot(player);
		else
			cancelRoot(player);

		if (!this.players.contains(player.getObjectId()))
			this.players.add(player.getObjectId());
		PacketSendUtility.broadcastPacketAndReceive(player,
				new SM_LEGION_UPDATE_TITLE(player.getObjectId(), 0, getLegionName(player), 0));
	}

	@Override
	public String getLegionName(Player player) {
		if (isRedTeam(player))
			return "Team: RED";
		else
			return "Team: BLUE";
	}

	@Override
	public void onDie(Npc npc, Creature lastAttacker) {
		switch (npc.getNpcId()) {
		case ELYOS_GOD_ID:
		case ASMOS_GOD_ID:
			if (this.isFinished.compareAndSet(false, true)) {
				cancelSpawnTask();
				finalReward(npc);
			}
			break;
		}
	}

	@Override
	public void handleUseItemFinish(Player player, Npc npc) {
		Npc god = isBlueTeam(player) ? instance.getNpc(ELYOS_GOD_ID) : instance.getNpc(ASMOS_GOD_ID);
		scheduleRandomSkill(god);

		switch (npc.getNpcId()) {
		case 255541:
			String bossName = god.getNpcId() == ELYOS_GOD_ID ? "Kaisinel" : "Marchutan";
			sendMsg(bossName + " использует умение", bossName + " uses skill");
			int skill = 18987;// god.getNpcId() == ELYOS_GOD_ID ? 20929 : 20933;

			if (Rnd.get(0, 100) < 10) {
				skill = god.getNpcId() == ELYOS_GOD_ID ? 20932 : 20936;
				sendMsg(bossName + " исцеляет защитников", bossName + " heals defenders");
				god.getLifeStats().increaseHp(1000000);
			} else if (Rnd.get(0, 100) < 5) {
				skill = 20939;
				sendMsg(bossName + " становится сильнее!", bossName + " getting stronger!");
			}
			if (skill == 20929 || skill == 20933)
				SkillEngine.getInstance().getSkill(god, skill, 60, god.getTarget()).useWithoutPropSkill();
			else if (skill == 20932 || skill == 20936) {
				for (Player p : instance.getPlayersInside()) {
					if (!p.isEnemy(god)) {
						SkillEngine.getInstance().applyEffectDirectly(skill, p, p, 0);
					}
				}
			} else
				SkillEngine.getInstance().applyEffectDirectly(skill, god, god, 0);
			npc.getController().onDelete();
			break;
		case 255542:
			if (god.getTarget() instanceof Npc) {
				((Npc) god.getTarget()).getLifeStats().reduceHp(2000000, god);
				npc.getController().scheduleRespawn();
				npc.getController().onDelete();
			}
			break;
		}
	}

	protected void scheduleRandomSkill(Npc god) {
		int[] skills = god.getRace() == Race.ELYOS ? ELYOS_GOD_SKILLS : ASMOS_GOD_SKILLS;
		ThreadPoolManager.getInstance().schedule(() -> {
			SkillEngine.getInstance().getSkill(god, skills[Rnd.get(0, skills.length - 1)], 60, god.getTarget())
					.useWithoutPropSkill();
		}, 1000);
	}

	@Override
	public boolean onDie(Player player, Creature lastAttacker) {
		if (player.getAggroList().getMostPlayerDamage() != null)
			lastAttacker = player.getAggroList().getMostPlayerDamage();
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.DIE, 0,
				player.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		if (lastAttacker instanceof Player) {
			Player killer = (Player) lastAttacker;
			if (PvpService.getInstance().getKillsFor(killer.getObjectId(), player.getObjectId()) < 50) {
				PvpService.getInstance().doReward(player);
				rewardForKill(killer, player);
			}
		} else if (lastAttacker.getMaster() instanceof Player) {
			Player killer = (Player) lastAttacker.getMaster();
			if (PvpService.getInstance().getKillsFor(killer.getObjectId(), player.getObjectId()) < 50) {
				PvpService.getInstance().doReward(player);
				rewardForKill(killer, player);
			}
		}
		boolean showPacket = player.hasResurrectBase() ? false : true;
		if (showPacket) {
			PacketSendUtility.sendPacket(player, new SM_DIE(player.canUseRebirthRevive(), player.haveSelfRezItem(), 0, 8));
		}
		return true;
	}

	private void rewardForKill(Player killer, Player victim) {
		Npc god = isBlueTeam(victim) ? instance.getNpc(ELYOS_GOD_ID) : instance.getNpc(ASMOS_GOD_ID);
		if (god != null) {
			int value = Math.round(god.getLifeStats().getMaxHp() / 100 * 0.5f);
			god.getLifeStats().reduceHp(value, god);
		}
	}

	@Override
	public boolean onRevive(Player player, int skillId) {
		try {
			PlayerReviveService.revive(player, 100, 100, false, skillId);
			PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
			PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
			PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
			teleportToStartPoint(player);
			player.getKnownList().doUpdate();
			sendTimerIfNotFinished(player);
			PacketSendUtility.broadcastPacketAndReceive(player,
					new SM_LEGION_UPDATE_TITLE(player.getObjectId(), 0, getLegionName(player), 0));
		} catch (Exception e) {
			log.error("Error in TwoGodsEvent location.", e);
		}
		return true;
	}

	private void startSpawnTask() {
		spawnTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			spawnGenerators();
		}, 60000, 120000);
	}

	private void spawnGenerators() {
		int point = Rnd.get(1, 9);
		sendMsg("Появился артефакт!", "An artifact has appeared!");
		switch (point) {
		case 1:
			spawnEventObject(255541, 1905.6599f, 2767.3481f, 529.84326f, (byte) 29, 0, 0);
			break;
		case 2:
			spawnEventObject(255541, 1884.8855f, 2711.5083f, 529.84326f, (byte) 95, 0, 0);
			break;
		case 3:
			spawnEventObject(255541, 1829.1722f, 2731.2776f, 529.84326f, (byte) 58, 0, 0);
			break;
		case 4:
			spawnEventObject(255541, 1776.8647f, 2755.5264f, 529.1886f, (byte) 12, 0, 0);
			break;
		case 5:
			spawnEventObject(255541, 1914.4036f, 2821.9343f, 529.1886f, (byte) 69, 0, 0);
			break;
		case 6:
			spawnEventObject(255541, 1820.5348f, 2819.8665f, 529.6043f, (byte) 104, 0, 0);
			break;
		case 7:
			spawnEventObject(255541, 1845.0106f, 2832.6006f, 529.69525f, (byte) 94, 0, 0);
			break;
		}
	}

	private void sendMsg(Object... msg) {
		for (Player p : instance.getPlayersInside()) {
			TranslationService.getInstance().sendYellowMessageOnCenter(p, msg);
		}
	}

	protected void cancelSpawnTask() {
		if (spawnTask != null && !spawnTask.isCancelled()) {
			spawnTask.cancel(true);
		}
	}

	@Override
	public void onEventDestroy() {
		cancelSpawnTask();
		super.onEventDestroy();
	}

	private boolean isEnemy(Npc npc, Player player) {
		if (isRedTeam(player) && npc.getNpcId() == ELYOS_GOD_ID) {
			return true;
		} else if (isBlueTeam(player) && npc.getNpcId() == ASMOS_GOD_ID) {
			return true;
		}
		return false;
	}

	protected void finalReward(Npc npc) {
		for (Player p : instance.getPlayersInside()) {
			if (isEnemy(npc, p)) {
				BattlegroundRewardsService.getInstance().onReward(p, 1, ObjectStatus.WINNER);
				this.players.remove(p.getObjectId());
				super.endEvent(p);
			}
		}
		for (Integer looserId : this.players) {
			final Player player = instance.getPlayer(looserId);
			BattlegroundRewardsService.getInstance().onReward(player, 1, ObjectStatus.LOOSER);
			super.endEvent(player);
		}
		this.players.clear();
	}

	protected void teleportToStartPoint(Player player) {
		try {
			List<Point> templatePoints = eventTemplate.getEntryPoints().getPoints();
			int racePoint = isRedTeam(player) ? 1 : 0;
			Point rndPoint = templatePoints.get(racePoint);
			TeleportService2.teleportTo(player, eventTemplate.getWorldId(),
					this.instance == null ? player.getInstanceId() : instance.getInstanceId(), rndPoint.getX(),
					rndPoint.getY(), rndPoint.getZ(), (byte) rndPoint.getH());
		} catch (Exception e) {
			log.error("Error in TwoGodsEvent location.", e);
		}
	}

	private boolean isRedTeam(Player player) {
		return player.getCurrentTeamId() == teams.get(0);
	}

	private boolean isBlueTeam(Player player) {
		return player.getCurrentTeamId() == teams.get(1);
	}

	private void sendTimerIfNotFinished(Player player) {
		if (!isStarted.get()) {
			long restTime = (startTime + START_DELAY) - System.currentTimeMillis();
			if (restTime > 0)
				super.sendTimer(player, (int) (restTime / 1000));
		}
		if (!isFinished.get()) {
			long time = System.currentTimeMillis() - startTime;
			if (time < 60000 * 28) {
				PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 60 * 28 - (int) time / 1000));
			}
		}
	}

	@Override
	public void onLeaveTeam(Player player) {
		super.onLeaveTeam(player);
		if (!this.isFinished.get()) {
			TeleportService2.teleportFromEvent(player);
			announce(player.getName() + " сбежал с позором!",
					player.getName() + " leaved the battle with shame");
		}
	}

	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		if (!super.canUseSkill(player, skill))
			return false;
		if (this.isFinished.get())
			return true;
		if (skill.getSkillTemplate().hasReturnEffect() || skill.getSkillTemplate().hasSummonGroupGate()
				|| skill.getSkillTemplate().hasResurrectEffect() || skill.getSkillTemplate().hasRebirthEffect()) {
			TranslationService.getInstance().sendMessage(player, "Нельзя покинуть ивент до его завершения",
					"Can't leave event before end");
			return false;
		}
		if (skill.getSkillTemplate().getStartconditions() != null
				&& skill.getSkillTemplate().getDpCondition() != null) {
			TranslationService.getInstance().sendMessage(player, "Использование DP скиллов запрещено",
					"Can't use DP skills here");
			return false;
		}
		if (skill.getSkillTemplate().hasRebirthEffect() || skill.getSkillTemplate().hasResurrectEffect()) {
			TranslationService.getInstance().sendMessage(player, "Использование воскрешающих скиллов запрещено",
					"Can't use ressurection skills here");
			return false;
		}
		return true;
	}

	@Override
	public boolean canUseItem(Player player, Item item) {
		if (this.isFinished.get())
			return true;
		switch (item.getItemId()) {
		case 164000010:
		case 161000004:
		case 161001004:
		case 160001274:
		case 160002273:
		case 160002274:
		case 162002024: // Запрет на предмет на бг #97
			return false;
		default: {
			ItemActions actions = item.getItemTemplate().getActions();
			if (actions == null)
				return true;
			SkillUseAction skillUse = actions.getSkillUseAction();
			if (skillUse == null)
				return true;
			SkillTemplate skillTemplate = DataManager.SKILL_DATA.getSkillTemplate(skillUse.getSkillid());
			if (skillTemplate.hasReturnEffect()) {
				TranslationService.getInstance().sendMessage(player, "Нельзя покинуть ивент до его завершения",
						"Can't leave event before end");
				return false;
			}
			if (skillTemplate.hasRebirthEffect() || skillTemplate.hasResurrectEffect()) {
				TranslationService.getInstance().sendMessage(player, "Использование воскрешающих скиллов запрещено",
						"Can't use ressurection skills here");
				return false;
			}
			return true;
		}
		}
	}
}
