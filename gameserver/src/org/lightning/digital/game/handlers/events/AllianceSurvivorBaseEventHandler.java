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
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.TeamType;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceService;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.model.templates.item.actions.SkillUseAction;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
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
public class AllianceSurvivorBaseEventHandler extends GeneralEventHandler {

	protected long BATTLE_ROUND_DURATION = 3 * 60 * 1000;
	protected long PREPARE_ROUND_DURATION = 30 * 1000;
	
	protected long startTime = 0;
	protected int currentRound = 1;
	protected AtomicBoolean isStarted = new AtomicBoolean(false);
	protected AtomicBoolean isFinished = new AtomicBoolean(false);
	protected Map<Integer, Integer> winsCount = new HashMap<Integer, Integer>();
	protected Map<Integer, Integer> kills = new HashMap<Integer, Integer>();
	protected List<Integer> players = new ArrayList<Integer>();
	protected List<Integer> deadPlayers = new LinkedList<Integer>();
	protected int playersPerTeam = 2;
	protected Future<?> battleRoundTask = null;
	protected EventDetailsService eventDetailsService;
	protected AtomicBoolean eventDetailsSend = new AtomicBoolean(false);
	
	@Override
	public void onEventCreate(WorldMapInstance inst) {
		super.onEventCreate(inst);
		startPrepareRound();
		this.playersPerTeam = eventTemplate.getRegProperties().getPlayersRequired() / eventTemplate.getRegProperties().getTeamsRequired();
		this.eventDetailsService = new EventDetailsService(inst, eventTemplate);
		this.eventDetailsSend.set(false);
	}
	
	protected void startPrepareRound() {
		isStarted.set(false);
		this.currentRound++;
		this.startTime = System.currentTimeMillis();
		this.deadPlayers.clear();
		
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
				p.getLifeStats().increaseHp(TYPE.HP, p.getLifeStats().getMaxHp(), 0, LOG.REGULAR);
				p.getLifeStats().increaseMp(TYPE.MP, p.getLifeStats().getMaxMp(), 0, LOG.REGULAR);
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
		
		if (this.eventDetailsSend.get() == true) {
			return;
		}
		ThreadPoolManager.getInstance().schedule(() -> {
			this.eventDetailsService.sendDetailsGroup();
			this.eventDetailsSend.set(true);
		}, PREPARE_ROUND_DURATION - (10 * 1000));	
	}
	
	protected void startBattleRound() {
		isStarted.set(true);
		this.currentRound++;
		this.startTime = System.currentTimeMillis();
		resetKills();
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
			battleRoundTimeout();
		}, BATTLE_ROUND_DURATION);
	}
	
	protected void battleRoundTimeout() {
		PlayerAlliance winner = getRoundWinner();
		if(winner != null)
			increaseWins(winner);
		announceRoundWinner(winner);
		
		if(!finish())
			startPrepareRound();
	}
	
	private PlayerAlliance getRoundWinner() {
		if(instance.getAllianceInside().size() == 2) {
			Entry<Integer, Integer> pa1 = null;
			Entry<Integer, Integer> pa2 = null;
			int ac1 = 0;
			int ac2 = 0;
			for(Entry<Integer, Integer> e : this.kills.entrySet()) {
				if(pa1 == null) {
					pa1 = e;
					ac1 = instance.getPlayerAlliance(e.getKey()).getOnlineMembers().size();
					continue;
				}
				if(pa2 == null) {
					pa2 = e;
					ac2 = instance.getPlayerAlliance(e.getKey()).getOnlineMembers().size();
					continue;
				}
			}
			
			if(ac2 == pa1.getValue() && pa1.getValue() > pa2.getValue()) {
				Integer winnerAllianceId = pa1.getKey();
				PlayerAlliance pa = instance.getPlayerAlliance(winnerAllianceId);
				return pa;
			}
			else if(ac1 == pa2.getValue() && pa1.getValue() < pa2.getValue()) {
				Integer winnerAllianceId = pa2.getKey();
				PlayerAlliance pa = instance.getPlayerAlliance(winnerAllianceId);
				return pa;
			}
			else if(pa1.getValue() == pa2.getValue()) {
				return null;
			}
		}
		return null;
	}
	
	private void announceRoundWinner(PlayerAlliance pa) {
		if(pa != null) {
			String leaderName = pa.getLeaderObject().getName();
			announce("Победу в раунде одержал алианс "+leaderName+"!", leaderName+" alliance won this round!");
		}
		else 
			announce("Раунд завершился ничьей!", "Draw!");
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
			super.onEnterEventTeam(player);
			super.onTeleportEventTeam(player);
			this.eventDetailsService.addPG(player.getCurrentTeam());
			player.getLifeStats().increaseHp(TYPE.NATURAL_HP, player.getLifeStats().getMaxHp(), 0, LOG.HEAL);
			player.getLifeStats().increaseMp(TYPE.NATURAL_MP, player.getLifeStats().getMaxMp(), 0, LOG.MPHEAL);
			player.getCommonData().setDp(0);
			applyRoot(player);
			sendTimer(player);
			player.getEffectController().removeNoEventEffects();
			
			if(player.isInAlliance2())
				super.setGroupTypeIfNot(player.getPlayerGroup2(), TeamType.AUTO_ALLIANCE);
			
			TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, "Приготовьтесь к поединку!", "Prepare to battle!");
		}
		else if(isFinished.get() == false) {
			sendTimer(player);
		}
		
		if(player.isInAlliance2() && !kills.containsKey(player.getPlayerAlliance2().getObjectId()))
			kills.put(player.getPlayerAlliance2().getObjectId(), 0);
		if(player.isInAlliance2() && !winsCount.containsKey(player.getPlayerAlliance2().getObjectId()))
			winsCount.put(player.getPlayerAlliance2().getObjectId(), 0);
		if(!this.players.contains(player.getObjectId()))
			this.players.add(player.getObjectId());	
	}
	
	@Override
	public void onPlayerLogOut(Player player) {
		super.onPlayerLogOut(player);
		if(!this.isFinished.get()) {
			TeleportService2.teleportFromEvent(player);
			PlayerAllianceService.removePlayer(player);
			ThreadPoolManager.getInstance().schedule(() -> {
				if(instance.getGroupsInside().size() == 1) {
					announce("Противники с позором сбежали, ФУУУУ!","Enemy leaved the battle with shame");
					cancelBattleRoundTask();
					finish();
				}
			}, 1000);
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
		TranslationService.getInstance().sendMessage(victim, "Вы будете воскрешены в конце раунда", "You'll be ressurected at round end");
		//PacketSendUtility.sendPacket(victim, new SM_DIE(false, false, 0, 8));
		return true;
	}
	
	private void onPvpKill(Player victim, Player killer) {
		if(!victim.isInAlliance2() || !killer.isInAlliance2())
			return;
		
		if (killer.getObjectId() != victim.getObjectId()) {
			PvpService.getInstance().doReward(victim);
			increaseKills(killer, victim);
		}
		else { // suicide
			for(Player player : instance.getPlayersInside()) {
				if(player.getPlayerAlliance2().getObjectId() != victim.getPlayerAlliance2().getObjectId()) {
					increaseKills(player, victim);
					break;
				}
			}
		}
		
	  	for(Player member : victim.getPlayerAlliance2().getMembers())
	  		if(!member.getLifeStats().isAlreadyDead() && instance.getPlayer(member.getObjectId()) != null)
	  			return;
	  	
		if (killer.getObjectId() != victim.getObjectId()) {
			increaseWins(killer.getPlayerAlliance2());
		  	announceRoundWinner(killer.getPlayerAlliance2());
		}
		else { //suicide
			for(PlayerAlliance pa : instance.getAllianceInside()) {
				if(pa.getObjectId() != victim.getPlayerAlliance2().getObjectId()) {
					increaseWins(pa);
				  	announceRoundWinner(pa);
				  	break;
				}
			}
		}
	  	
	  	cancelBattleRoundTask();
	  	if(!finish()) {
	  		startPrepareRound();
	  	}
	}
	
	private void increaseKills(Player killer, Player victim) {
		if(!killer.isInAlliance2() || !victim.isInAlliance2())
			return;
		if(!this.kills.containsKey(killer.getPlayerAlliance2().getObjectId()))
			this.kills.put(killer.getPlayerAlliance2().getObjectId(), 0);
		
		int oldKills = this.kills.get(killer.getPlayerAlliance2().getObjectId());
		int newKills = oldKills + 1;
		this.kills.put(killer.getPlayerAlliance2().getObjectId(), newKills);
	}
	
	private void resetKills() {
		this.kills.clear();
		for(PlayerAlliance pa : instance.getAllianceInside())
			this.kills.put(pa.getObjectId(), 0);
	}
	
	private void increaseWins(PlayerAlliance pa) {
		if(!this.winsCount.containsKey(pa.getObjectId()))
			this.winsCount.put(pa.getObjectId(), 0);
		
		int oldWins = this.winsCount.get(pa.getObjectId());
		int newWins = oldWins + 1;
		this.winsCount.put(pa.getObjectId(), newWins);
		
		for(Player member : pa.getOnlineMembers()) {
			if(instance.getPlayer(member.getObjectId()) == null)
				continue;
			
			PacketSendUtility.broadcastPacketAndReceive(member, new SM_LEGION_UPDATE_TITLE(member.getPlayerAlliance2().getObjectId(), 0, getLegionName(member), 0));
		}
	}
	
	private int getWins(Player player) {
		if(!player.isInAlliance2())
			return 0;
		if(!this.winsCount.containsKey(player.getPlayerAlliance2().getObjectId()))
			return 0;
		return this.winsCount.get(player.getPlayerAlliance2().getObjectId());
	}
	
	private boolean finish() {
		if(this.isFinished.get())
			return true;
		
		if(instance.getAllianceInside().size() == 0) {
			this.isFinished.set(true);
			this.deadPlayers.clear();
			return true;
		}
		
		if(instance.getAllianceInside().size() == 1) {
			this.isFinished.set(true);
			this.deadPlayers.clear();
			
			PlayerAlliance winner = instance.getAllianceInside().get(0);
			boolean hasWins = winsCount.get(winner.getObjectId()) != null && winsCount.get(winner.getObjectId()) > 0;
			if(!hasWins)
				hasWins = this.kills.get(winner.getObjectId()) != null && this.kills.get(winner.getObjectId()) > 0;
			for(Player member : winner.getOnlineMembers()) {
				if(hasWins)
					rewardWinner(member);
				players.remove(member.getObjectId());
			}
			
			for(Integer playerId : players) {
				if(instance.getPlayer(playerId) == null) {
					final Player player = instance.getPlayer(playerId);
					rewardLeaver(player);
				}
				else if(hasWins) {
					final Player player = instance.getPlayer(playerId);
					rewardLooser(player);
				}
			}
				
			
			for(Player p : instance.getPlayersInside()) {
				if(p.isInAlliance2())
					super.setAllianceTypeIfNot(p.getPlayerAlliance2(), TeamType.ALLIANCE);
			}
			return true;
		}
		
		if(instance.getAllianceInside().size() == 2) {
			Entry<Integer, Integer> pl1 = null;
			Entry<Integer, Integer> pl2 = null;
			for(Entry<Integer, Integer> e : winsCount.entrySet()) {
				if(pl1 == null) {
					pl1 = e;
					continue;
				}
				if(pl2 == null) {
					pl2 = e;
					continue;
				}
			}
			if(pl1.getValue() - pl2.getValue() >= 1 && currentRound >= 1) {
				this.deadPlayers.clear();
				
				for(PlayerAlliance pa : instance.getAllianceInside()) {
					if(pa.getObjectId() == pl1.getKey()) {
						for(Player member : pa.getOnlineMembers()) {
							rewardWinner(member);
							players.remove(member.getObjectId());
						}
					}
				}
				
				for(Integer playerId : players) {
					final Player player = instance.getPlayer(playerId);
					rewardLooser(player);
				}
				
				for(Player p : instance.getPlayersInside()) {
					if(p.isInAlliance2())
						super.setAllianceTypeIfNot(p.getPlayerAlliance2(), TeamType.ALLIANCE);
				}
				this.isFinished.set(true);
				return true;
			}
			else if(pl2.getValue() - pl1.getValue() >= 1 && currentRound >= 1) {
				this.deadPlayers.clear();
				
				for(PlayerAlliance pa : instance.getAllianceInside()) {
					if(pa.getObjectId() == pl2.getKey()) {
						for(Player member : pa.getOnlineMembers()) {
							rewardWinner(member);
							players.remove(member.getObjectId());
						}
					}
				}
				
				for(Integer playerId : players) {
					final Player player = instance.getPlayer(playerId);
					rewardLooser(player);
				}
				
				for(Player p : instance.getPlayersInside()) {
					if(p.isInAlliance2())
						super.setAllianceTypeIfNot(p.getPlayerAlliance2(), TeamType.ALLIANCE);
				}
				this.isFinished.set(true);
				return true;
			}
			else if(pl2.getValue() - pl1.getValue() == 0 && currentRound >= 1) {
				this.deadPlayers.clear();
				
				for(Player player : instance.getPlayersInside()) {
					rewardDraw(player);
				}
				this.isFinished.set(true);
				return true;
			}
		}
		return false;
	}
	
	@Override
	public void rewardWinner(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 5, ObjectStatus.WINNER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLooser(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 5, ObjectStatus.LOOSER);
		super.endEvent(player);
	}
	
	@Override
	public void rewardLeaver(final Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 5, ObjectStatus.LEAVER);
		super.endEvent(player);
	}

	@Override
	public void rewardDraw(Player player) {
		BattlegroundRewardsService.getInstance().onReward(player, 5, ObjectStatus.DRAW);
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
	public boolean onRevive(Player player, int skillId) {
		if(this.deadPlayers.contains(player.getObjectId())) {
			TranslationService.getInstance().sendMessage(player, "Дождитесь завершения раунда"," You should wait until you'll be ressurected");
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
		return "Wins: "+getWins(player);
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
	public float getSkillUseCooldownRate(Player player, SkillTemplate template) {
		switch(template.getSkillId()) {
			case 2975:
			case 2976:
			case 2977:
			case 2978:
			case 2979:
			case 2980:
				return 2.5f; //bodyguard
		}
		return 1f;
	}
	
	@Override
	public int getEffectDuration(Player player, Effect effect) {
		if(effect.getSkillId() == 948) {
			return effect.getDuration() / 5;
		}

		return effect.getDuration();
	}
}
