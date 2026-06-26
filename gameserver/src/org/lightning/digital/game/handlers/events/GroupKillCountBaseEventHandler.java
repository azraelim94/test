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
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.ObjectStatus;
import org.lightning.digital.game.engines.events.services.BattlegroundRewardsService;
import org.lightning.digital.game.engines.events.services.EventDetailsService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamMember;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.model.templates.item.actions.SkillUseAction;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class GroupKillCountBaseEventHandler extends GeneralEventHandler {

	protected long RES_INTERVAL = 30 * 1000;
	protected long PREPARE_ROUND_DURATION = 30 * 1000;
	protected long EVENT_DURATION = 5 * 60 * 1000;
	
	protected long startTime = 0;
	protected long lastRessurectTime = 0;
	protected int currentRound = 0;
	protected AtomicBoolean isStarted = new AtomicBoolean(false);
	protected AtomicBoolean isFinished = new AtomicBoolean(false);
	protected Map<Integer, Integer> kills = new HashMap<Integer, Integer>();
	protected List<Integer> players = new ArrayList<Integer>();
	protected List<Integer> deadPlayers = new LinkedList<Integer>();
	private List<TemporaryPlayerTeam<? extends TeamMember<Player>>> pg = new ArrayList<>();
    private Future<?> boardTask;


	protected int playersPerTeam = 2;
	protected Future<?> ressurectTask = null;
	protected EventDetailsService eventDetailsService;
	protected AtomicBoolean eventDetailsSend = new AtomicBoolean(false);
	
	@Override
	public void onEventCreate(WorldMapInstance inst) {
		super.onEventCreate(inst);
		startPrepareRound();
		scheduleEvenStart();
        startboardTask();
		startRessurectTask();
		this.playersPerTeam = eventTemplate.getRegProperties().getPlayersRequired() / eventTemplate.getRegProperties().getTeamsRequired();
		this.eventDetailsService = new EventDetailsService(inst, eventTemplate);
		this.eventDetailsSend.set(false);
	}
	
	@Override
	public void onEventDestroy() {
		super.onEventDestroy();
		cancelRessurectTask();
        cancelboardTask();
        }
	
	protected void startPrepareRound() {
		isStarted.set(false);
		this.startTime = System.currentTimeMillis();
		for(final Player p : instance.getPlayersInside()) {
			if(p.getLifeStats().isAlreadyDead()) {
				ThreadPoolManager.getInstance().schedule(() -> {
					onRevive(p, 0);
					p.getCommonData().setDp(0);
					applyRoot(p);
					sendTimer(p);
					TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, "Приготовьтесь к поединку!", "Prepare to battle!");
				}, 7000);
			}
			else {
				super.onTeleportEventTeam(p);
				p.getLifeStats().increaseHp(TYPE.HP, p.getLifeStats().getMaxHp(), 0, LOG.REGULAR);
				p.getLifeStats().increaseMp(TYPE.MP, p.getLifeStats().getMaxMp(), 0, LOG.REGULAR);
				applyRoot(p);
				sendTimer(p);
				TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, "Приготовьтесь к поединку!", "Prepare to battle!");
			}
		}
	}
	
	private void scheduleEvenStart() {
		ThreadPoolManager.getInstance().schedule(() -> {
			startEvent();
		}, PREPARE_ROUND_DURATION);
		ThreadPoolManager.getInstance().schedule(() -> {
			this.eventDetailsService.sendDetailsGroup();
			this.eventDetailsSend.set(true);
		}, PREPARE_ROUND_DURATION - (10 * 1000));	
	}
	
	protected void startEvent() {
		isStarted.set(true);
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
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, "Ивент начался! Деритесь!", "Event begun! Fight!");
		}
		scheduleEventEnd();
	}
	
	private void scheduleEventEnd() {
		ThreadPoolManager.getInstance().schedule(() -> {
			finishEvent();
		}, EVENT_DURATION);
	}
	
	private void startRessurectTask() {
		this.ressurectTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			deadPlayers.clear();
			lastRessurectTime = System.currentTimeMillis();
			for(Player p : instance.getPlayersInside()) {
				if(p.getLifeStats().isAlreadyDead()) {
					onRevive(p, 0);
					sendTimer(p);
					if(p.isProtectionActive()) 
						p.getController().stopProtectionActiveTask();
				}
			}
		}, 0, RES_INTERVAL);
	}
	
	private void cancelRessurectTask() {
		if(this.ressurectTask != null) {
			this.ressurectTask.cancel(false);
			this.ressurectTask = null;
		}
	}
	
	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		if(isStarted.get() == false) {
			super.onEnterEventTeam(player);
			super.onTeleportEventTeam(player);
			this.eventDetailsService.addPG(player.getCurrentGroup());
			this.addPG(player.getCurrentGroup());
			player.getEffectController().removeNoEventEffects();
			
			if(player.isInGroup2())
				super.setGroupTypeIfNot(player.getPlayerGroup2(), TeamType.AUTO_GROUP);
			
			player.getLifeStats().increaseHp(TYPE.NATURAL_HP, player.getLifeStats().getMaxHp(), 0, LOG.HEAL);
			player.getLifeStats().increaseMp(TYPE.NATURAL_MP, player.getLifeStats().getMaxMp(), 0, LOG.MPHEAL);
			player.getCommonData().setDp(0);
			applyRoot(player);
			sendTimer(player);
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Приготовьтесь к поединку!", "Prepare to battle!");
		}
		else if(isFinished.get() == false) {
			sendTimer(player);
		}
		if(player.isInGroup2() && !this.kills.containsKey(player.getPlayerGroup2().getObjectId()))
			this.kills.put(player.getPlayerGroup2().getObjectId(), 0);
		if(!this.players.contains(player.getObjectId()))
				this.players.add(player.getObjectId());	
	}
	
	
	public void killPoints() {
		if (pg.size() == 2) {
			for (Player members1 : pg.get(0).getOnlineMembers()) {
				TranslationService.getInstance().sendColorMessage(members1, Color.INFO, "Your Points: " + this.kills.get(pg.get(0).getObjectId())+" | Enemy Points: " + this.kills.get(pg.get(1).getObjectId()));
			}
			for (Player members2 : pg.get(1).getOnlineMembers()) {
				TranslationService.getInstance().sendColorMessage(members2, Color.INFO, "Your Points: " + this.kills.get(pg.get(1).getObjectId())+" | Enemy Points: " + this.kills.get(pg.get(0).getObjectId()));

			}
		}
	}
	
	private void startboardTask() {
		boardTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			killPoints();
		}, 60000, 60000);
	}
	
	protected void cancelboardTask() {
		if (boardTask != null && !boardTask.isCancelled()) {
			boardTask.cancel(true);
		}
	}
	
	
	public List<TemporaryPlayerTeam<? extends TeamMember<Player>>> getPg(){
		return pg;
	}
	
	public void addPG(TemporaryPlayerTeam<? extends TeamMember<Player>> playerGroup) {
		if (!pg.contains(playerGroup)) {
			this.pg.add(playerGroup);
		}
	}
	
	@Override
	public boolean onDie(Player victim, Creature lastAttacker) {
		this.deadPlayers.add(victim.getObjectId());
		if(victim.getAggroList().getMostPlayerDamage() != null)
			lastAttacker = victim.getAggroList().getMostPlayerDamage();
		PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0, victim.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		if (lastAttacker instanceof Player) {
			Player killer = (Player) lastAttacker;
			onPvpKill(victim, killer);
		}
		else if(lastAttacker.getMaster() instanceof Player) {
			Player killer = (Player) lastAttacker.getMaster();
			onPvpKill(victim, killer);
		}
		sendResTimer(victim);
		//PacketSendUtility.sendPacket(victim, new SM_DIE(false, false, 0, 8));
		return true;
	}
	
	private void onPvpKill(Player victim, Player killer) {
  	if(killer.getObjectId() != victim.getObjectId()) {
  		PvpService.getInstance().doReward(victim);
			increaseKills(killer);
		}
	}
	
	private void increaseKills(Player player) {
		if(!player.isInGroup2())
			return;
		int groupId = player.getPlayerGroup2().getObjectId();
		if(!this.kills.containsKey(groupId))
			this.kills.put(groupId, 0);
		int oldKills = this.kills.get(groupId);
		int newKills = oldKills + 1;
		this.kills.put(groupId, newKills);
		if (newKills == 12) {
			finishEvent();
		}
	}
	

	
	private boolean finishEvent() {
		if (!this.isFinished.compareAndSet(false, true))
			return false;
		announce("Ивент завершен!", "Event finished!");
		this.deadPlayers.clear();
		Entry<Integer, Integer> pl1 = null;
		Entry<Integer, Integer> pl2 = null;
		for(Player p : instance.getPlayersInside()) {
			if(p.isInGroup2())
				super.setGroupTypeIfNot(p.getPlayerGroup2(), TeamType.GROUP);
		}
		for (Entry<Integer, Integer> e : kills.entrySet()) {
			if (pl1 == null) {
				pl1 = e;
				continue;
			}
			if (pl2 == null) {
				pl2 = e;
				continue;
			}
		}
		if (pl1.getValue() - pl2.getValue() >= 1) {
			for (Player p : instance.getPlayersInside()) {
				if(!p.isInGroup2())
					continue;
				if(p.getPlayerGroup2().getObjectId() == pl1.getKey()) {
					rewardWinner(p);
					this.players.remove(p.getObjectId());
				}
			}
			for (Player p : instance.getPlayersInside()) {
				if (players.contains(p.getObjectId())) {
					rewardLooser(p);
					this.players.remove(p.getObjectId());
				}
			}
			return true;
		}
		else if (pl2.getValue() - pl1.getValue() >= 1) {
			for(Player p : instance.getPlayersInside()) {
				if(!p.isInGroup2())
					continue;
				if(p.getPlayerGroup2().getObjectId() == pl2.getKey()) {
					rewardWinner(p);
					this.players.remove(p.getObjectId());
				}
			}
			for (Player p : instance.getPlayersInside()) {
				if (players.contains(p.getObjectId())) {
					rewardLooser(p);
					this.players.remove(p.getObjectId());
				}
			}
			return true;
		}
		else {
			for(Player p : instance.getPlayersInside()) {
				if(!p.isInGroup2())
					continue;
				rewardDraw(p);
				this.players.remove(p.getObjectId());
			}
		}
		return false;
	}
	
	@Override
	public void rewardWinner(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 14, ObjectStatus.WINNER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLooser(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 14, ObjectStatus.LOOSER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLeaver(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 14, ObjectStatus.LEAVER);
		super.endEvent(player);
	}

	@Override
	public void rewardDraw(Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 14, ObjectStatus.DRAW);
		super.endEvent(player);
	}
	
	protected void sendTimer(Player player) {
		if(currentRound == 0) {	//prepare round
			long restTime = (startTime + PREPARE_ROUND_DURATION) - System.currentTimeMillis();
			if(restTime > 0)
				super.sendTimer(player, (int) (restTime / 1000));
		}
		else {
			long restTime = (startTime + EVENT_DURATION) - System.currentTimeMillis();
			if(restTime > 0)
				super.sendTimer(player, (int) (restTime / 1000));
		}
	}
	
	protected void sendResTimer(Player player) {
		long restTime = (lastRessurectTime + RES_INTERVAL) - System.currentTimeMillis();
		if(restTime > 0)
			super.sendTimer(player, (int) (restTime / 1000));
		TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Вы будете воскрешены через "+(restTime/1000)+" секунд",
			"You'll be ressurected in "+(restTime/1000)+" seconds");
	}
	
	@Override
	public boolean onRevive(Player player, int skillId) {
		if(this.deadPlayers.contains(player.getObjectId())) {
			TranslationService.getInstance().sendMessage(player, "Дождитесь времени воскрешения"," You should wait until you'll be ressurected");
			sendResTimer(player);
			return true;
		}
		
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
			case 164000010:
			case 161000004:
			case 161001004:
			case 160001274:
			case 160002273:
			case 160002274:
			case 162002024: //Запрет на предмет на бг #97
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
