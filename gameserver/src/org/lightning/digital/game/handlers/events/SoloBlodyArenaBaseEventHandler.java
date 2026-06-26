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
package org.lightning.digital.game.handlers.events;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.EventTeam;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.engines.events.services.EventDetailsService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.model.templates.item.actions.SkillUseAction;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_LEGION_UPDATE_TITLE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class SoloBlodyArenaBaseEventHandler extends GeneralEventHandler {
	
	protected long BATTLE_ROUND_DURATION = 3 * 60 * 1000;
	protected long PREPARE_ROUND_DURATION = 20 * 1000;
	
	protected long startTime = 0;
	protected int currentRound = 1;
	protected AtomicBoolean isStarted = new AtomicBoolean(false);
	protected AtomicBoolean isFinished = new AtomicBoolean(false);
	protected Map<Integer, Integer> kills = new HashMap<Integer, Integer>();
	protected Future<?> battleRoundTask = null;
	
	protected EventDetailsService eventDetailsService;
	protected AtomicBoolean eventDetailsSend = new AtomicBoolean(false);
	protected long DETAILS_EVENT_DURATION = 10 * 1000; //(PREPARE_ROUND_DURATION - 10 сек)
	private  Map<Integer, EventTeam> team = new HashMap<>();
	
	@Override
	public void onEventCreate(WorldMapInstance inst) {
		super.onEventCreate(inst);
		startPrepareRound();
		openAllDoors();
		this.eventDetailsService = new EventDetailsService(inst, eventTemplate);
		this.eventDetailsSend.set(false);
	}
	
	protected void startPrepareRound() {
		isStarted.set(false);
		this.currentRound++;
		this.startTime = System.currentTimeMillis();
		for(final Player p : instance.getPlayersInside()) {
			if(p.getLifeStats().isAlreadyDead()) {
				ThreadPoolManager.getInstance().schedule(() -> {
					onRevive(p, 0);
					p.getCommonData().setDp(0);
					p.getEffectController().removeAbnormalEffectsByTargetSlot(SkillTargetSlot.DEBUFF);
					applyRoot(p);
					sendTimer(p);
					TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, "Приготовьтесь к следующему раунду!", "Prepare to next round!");
				}, 7000);
			}
			else {
				super.onTeleportEventTeam(p);
				p.getCommonData().setDp(0);
				p.getEffectController().removeAbnormalEffectsByTargetSlot(SkillTargetSlot.DEBUFF);
				applyRoot(p);
				sendTimer(p);
				TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, "Приготовьтесь к следующему раунду!", "Prepare to next round!");
			}
		}
		if(isFinished.get() == false)
			scheduleBattleRoundStart();
	}
	
	private void scheduleBattleRoundStart() {
		ThreadPoolManager.getInstance().schedule(() -> {
			startBattleRound();
		}, PREPARE_ROUND_DURATION);
		
		if (this.eventDetailsSend.get() == false) {
			ThreadPoolManager.getInstance().schedule(() -> {
				this.eventDetailsService.sendDetails();
				this.eventDetailsSend.set(true);
			}, DETAILS_EVENT_DURATION);	
		}
	}
	
	protected void startBattleRound() {
		isStarted.set(true);
		if(this.isFinished.get())
			return;
		
		this.currentRound++;
		this.startTime = System.currentTimeMillis();
		for(Player p : instance.getPlayersInside()) {
			p.getLifeStats().increaseHp(TYPE.NATURAL_HP, p.getLifeStats().getMaxHp(), 0, LOG.HEAL);
			p.getLifeStats().increaseMp(TYPE.NATURAL_MP, p.getLifeStats().getMaxMp(), 0, LOG.MPHEAL);
			p.getCommonData().setDp(0);
			cancelRoot(p);
			sendTimer(p);
			if(p.isProtectionActive()) 
				p.getController().stopProtectionActiveTask();
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, "Раунд начался! Деритесь!", "Round begun! Fight!");
		}
		scheduleBattleRoundEnd();
	}
	
	private void scheduleBattleRoundEnd() {
		this.battleRoundTask = ThreadPoolManager.getInstance().schedule(() -> {
			endBattleRound();
		}, BATTLE_ROUND_DURATION);
	}
	
	protected void endBattleRound() {
		announce("Ничья!", "Draw!");
		if(!finish(true))
			startPrepareRound();
	}
	
	private void cancelBattleRoundTask() {
		if(this.battleRoundTask != null) {
			this.battleRoundTask.cancel(false);
			this.battleRoundTask = null;
		}
	}

	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		if(isStarted.get() == false) {
			super.onEventSoloTeam(player, team);
			super.onTeleportEventTeam(player);
			player.getLifeStats().increaseHp(TYPE.NATURAL_HP, player.getLifeStats().getMaxHp(), 0, LOG.HEAL);
			player.getLifeStats().increaseMp(TYPE.NATURAL_MP, player.getLifeStats().getMaxMp(), 0, LOG.MPHEAL);
			player.getCommonData().setDp(0);
			applyRoot(player);
			sendTimer(player);
			player.getEffectController().removeNoEventEffects();
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Приготовьтесь к кровавой битве!", "Get ready for a bloody battle!");
		}
		else if(isFinished.get() == false) {
			sendTimer(player);
		}
		if(!kills.containsKey(player.getObjectId()))
			kills.put(player.getObjectId(), 0);
		
		this.eventDetailsService.addPC(player);
	}
	
	@Override
	public void onPlayerLogOut(Player player) {
		super.onPlayerLogOut(player);
		
		if(!this.isFinished.get()) {
			TeleportService2.teleportFromEvent(player);
			ThreadPoolManager.getInstance().schedule(() -> {
				if(instance.getPlayersInside().size() == 1) {
					announce("Противник сбежал с кровавой арены..\",\"Opponent fled from the bloody arena ..");
					cancelBattleRoundTask();
					finish(false);
				}
			}, 1000);
		}
	}
	
	@Override
	public boolean onRevive(Player player, int skillId) {
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
 		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
 		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
 		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
 		super.onTeleportEventTeam(player);
		player.getKnownList().doUpdate();
		return true;
	}
	
	@Override
	public boolean onDie(Player victim, Creature lastAttacker) {
		if(victim.getAggroList().getMostPlayerDamage() != null)
			lastAttacker = victim.getAggroList().getMostPlayerDamage();
		PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0, victim.equals(lastAttacker) ? 0
			: lastAttacker.getObjectId()), true);
		if (lastAttacker instanceof Player) {
			Player killer = (Player) lastAttacker;
			onPvpKill(victim, killer);
		}
		else if(lastAttacker.getMaster() instanceof Player) {
			Player killer = (Player) lastAttacker.getMaster();
			onPvpKill(victim, killer);
		}
		PacketSendUtility.sendPacket(victim, new SM_DIE(false, false, 0, 8));
		return true;
	}
	
	private void onPvpKill(Player victim, Player killer) {
		if (killer.getObjectId() != victim.getObjectId()) {
			PvpService.getInstance().doReward(victim);
			increaseKills(killer);
			announce("Победу в раунде одержал " + killer.getName(), killer.getName() + " won this round!");
		}
		cancelBattleRoundTask();
		if (!finish(false)) {
			startPrepareRound();
		}
	}
	
	private void increaseKills(Player player) {
		if(!this.kills.containsKey(player.getObjectId()))
			this.kills.put(player.getObjectId(), 0);
		int oldKills = this.kills.get(player.getObjectId());
		int newKills = oldKills + 1;
		this.kills.put(player.getObjectId(), newKills);
		PacketSendUtility.broadcastPacketAndReceive(player, new SM_LEGION_UPDATE_TITLE(player.getObjectId(), 0, getLegionName(player), 0));
	}
	
	private int getKills(Player player) {
		if(!this.kills.containsKey(player.getObjectId()))
			return 0;
		return this.kills.get(player.getObjectId());
	}
	
	private boolean finish(boolean isDraw) {
		if(this.isFinished.get())
			return true;
		if(instance.getPlayersInside().size() == 0) {
			this.isFinished.set(true);
			for(Entry<Integer, Integer> e : kills.entrySet())
				rewardLooser(instance.getPlayer(e.getKey()));
			return true;
		}
		if(instance.getPlayersInside().size() == 1) {
			this.isFinished.set(true);
			Player winner = instance.getPlayersInside().get(0);
			boolean hasWins = kills.get(winner.getObjectId()) != null && this.kills.get(winner.getObjectId()) > 0;
			if(hasWins)
				rewardWinner(winner);
			
			kills.remove(winner.getObjectId());
			for(Entry<Integer, Integer> e : kills.entrySet())
				rewardLooser(instance.getPlayer(e.getKey()));
			return true;
		}
		if(instance.getPlayersInside().size() == 2) {
			Entry<Integer, Integer> pl1 = null;
			Entry<Integer, Integer> pl2 = null;
			for(Entry<Integer, Integer> e : kills.entrySet()) {
				if(pl1 == null) {
					pl1 = e;
					continue;
				}
				if(pl2 == null) {
					pl2 = e;
					continue;
				}
			}
			if(pl1.getValue() - pl2.getValue() >= 1 && currentRound >= 5 && !isDraw) {
				rewardWinner(instance.getPlayer(pl1.getKey()));
				rewardLooser(instance.getPlayer(pl2.getKey()));
				this.isFinished.set(true);
				return true;
			}
			else if(pl2.getValue() - pl1.getValue() >= 1 && currentRound >= 5 && !isDraw) {
				rewardWinner(instance.getPlayer(pl2.getKey()));
				rewardLooser(instance.getPlayer(pl1.getKey()));
				this.isFinished.set(true);
				return true;
			}
		}
		return false;
	}
	
	@Override
	public void rewardWinner(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 21, ObjectStatus.WINNER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLooser(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 21, ObjectStatus.LOOSER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLeaver(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 21, ObjectStatus.LEAVER);
		super.endEvent(player);
	}

	@Override
	public void rewardDraw(Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 21, ObjectStatus.DRAW);
		super.endEvent(player);
	}
	
	protected void sendTimer(Player player) {
		if(currentRound % 2 == 0) {	//prepare round
			long restTime = (startTime + PREPARE_ROUND_DURATION) - System.currentTimeMillis();
			if(restTime > 0)
				super.sendTimer(player, (int) (restTime / 1000));
		}
		else {
			long restTime = (startTime + BATTLE_ROUND_DURATION) - System.currentTimeMillis();
			if(restTime > 0)
				super.sendTimer(player, (int) (restTime / 1000));
		}
	}
	
	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		if(!super.canUseSkill(player, skill))
			return false;
		if(this.isFinished.get())
			return true;
		if(skill.getSkillTemplate().hasReturnEffect() || skill.getSkillTemplate().hasSummonGroupGate()
			||	skill.getSkillTemplate().hasEscape()) {
			TranslationService.getInstance().sendMessage(player, "Нельзя покинуть ивент до его завершения","Can't leave event before end");
			return false;
		}
		if(skill.getSkillTemplate().getStartconditions() != null && skill.getSkillTemplate().getDpCondition() != null) {
			TranslationService.getInstance().sendMessage(player, "Использование DP скиллов запрещено", "Can't use DP skills here");
			return false;
		}
		if(skill.getSkillTemplate().hasRebirthEffect() || skill.getSkillTemplate().hasResurrectEffect()) {
			TranslationService.getInstance().sendMessage(player, "Использование воскрешающих скиллов запрещено", "Can't use ressurection skills here");
			return false;
		}
		return true;
	}
	
	@Override
	public boolean canUseItem(Player player, Item item) {
		if(this.isFinished.get())
			return true;
		switch(item.getItemId()) {
		case 160001273:
		case 160001274:
		case 160002273:
		case 160002274:
		case 164000266:
		case 164000095:
		case 182212596:
		case 182212603:
		case 162002024: //Запрет на предмет на бг #97
		case 164000010:
		case 161000004:
		case 161001004:
				return false;
			default: {
					ItemActions actions = item.getItemTemplate().getActions();
					if(actions == null)
						return true;
					SkillUseAction skillUse = actions.getSkillUseAction();
					if(skillUse == null)
						return true;
					SkillTemplate skillTemplate = DataManager.SKILL_DATA.getSkillTemplate(skillUse.getSkillid());
					if(skillTemplate.hasReturnEffect()) {
						TranslationService.getInstance().sendMessage(player, "Нельзя покинуть ивент до его завершения","Can't leave event before end");
						return false;
					}
					if(skillTemplate.hasRebirthEffect() || skillTemplate.hasResurrectEffect()) {
						TranslationService.getInstance().sendMessage(player, "Использование воскрешающих скиллов запрещено", "Can't use ressurection skills here");
						return false;
					}
					return true;
				}
		}
	}
	
	@Override
	public boolean isLegionNameOverride(Player player) {
		return true;
	}
	
	@Override
	public String getLegionName(Player player) {
		if(this.isFinished.get())
			return "Event FINISHED";
		return "Wins: "+getKills(player);
	}
	
	public boolean isApRewardOverride(Player killer, Player victim) {
		return true;
	}
	
	public boolean isApLossOverride(Player killer, Player victim) {
		return true;
	}
	
	public int getApReward(Player killer, Player victim) {
		return 0;
	}
	
	public int getApLoss(Player killer, Player victim) {
		return 0;
	}
	
	@Override
	public boolean canSummonAttack(Player owner, Summon summon) {
		if(!this.isStarted.get()) {
			TranslationService.getInstance().sendMessage(owner, "Нельзя использовать суммона во время подготовки",
				"Cant use summons during prepare");
			return false;
		}
		return true;
	}

	@Override
	public boolean canSummonCastspell(Player owner, Summon summon) {
		if(!this.isStarted.get()) {
			TranslationService.getInstance().sendMessage(owner, "Нельзя использовать суммона во время подготовки",
				"Cant use summons during prepare");
			return false;
		}
		return true;
	}

	@Override
	public boolean canSummonCommand(Player owner, Summon summon) {
		if(!this.isStarted.get()) {
			TranslationService.getInstance().sendMessage(owner, "Нельзя использовать суммона во время подготовки",
				"Cant use summons during prepare");
			return false;
		}
		return true;
	}
	
	@Override
	public int getEffectDuration(Player player, Effect effect) {
		if(effect.getSkillId() == 948) {
			return effect.getDuration() / 5;
		}
		return effect.getDuration();
	}
}
