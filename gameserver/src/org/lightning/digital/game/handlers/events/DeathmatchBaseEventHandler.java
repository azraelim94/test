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

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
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
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
public class DeathmatchBaseEventHandler extends GeneralEventHandler {

	private boolean HIDE_INFO = true;
	private long BATTLE_ROUND_DURATION = 5 * 60 * 1000;
	private long PREPARE_ROUND_DURATION = 30 * 1000;
	private long startTime = 0;
	private List<Player> players = new ArrayList<>();
	private Player winner;
	private int currentRound = 0;
	private Future<?> endTask;
	private Future<?> winnderTask;

	@Override
	public void onEventCreate(final WorldMapInstance instance) {
		super.onEventCreate(instance);
		this.startTime = System.currentTimeMillis();
		startEvent();
	}
	
	@Override
	public void onEventDestroy() {
		for(Player p : instance.getPlayersInside()) {
			TeleportService2.teleportFromEvent(p);
		}
		super.onEventDestroy();
	}
	
	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		this.players.add(player);	
		player.getLifeStats().increaseHp(TYPE.NATURAL_HP, player.getLifeStats().getMaxHp(), 0, LOG.HEAL);
		player.getLifeStats().increaseMp(TYPE.NATURAL_MP, player.getLifeStats().getMaxMp(), 0, LOG.MPHEAL);
		player.getCommonData().setDp(0);
		applyRoot(player);
		sendTimer(player);
		player.getEffectController().removeNoEventEffects();
	}
	
	private void startEvent() {
		ThreadPoolManager.getInstance().schedule(() -> {
			this.currentRound++;
			for (final Player player : instance.getPlayersInside()) {
				sendTimer(player);
				cancelRoot(player);
			}
			endEvent();
		}, PREPARE_ROUND_DURATION);
		this.winnderTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
			if (instance.getPlayersInside().size() == 1 && this.players.size() == 1) {
				if (this.winner == null) {
					canWinnerTask();
					canEndTask();
					this.winner = players.get(0);
					rewardWinner(this.winner);
					TranslationService.getInstance().sendColorMessage(this.winner, Color.SUCCESFULL, "Вы победили!", "You win!", "你赢了！");
					TeleportService2.teleportFromEvent(this.winner);
				}
			}
		}, 10 * 1000, 5 * 1000);
	}
	
	private void endEvent() {
		this.endTask = ThreadPoolManager.getInstance().schedule(() -> {
			for (Player player : instance.getPlayersInside()) {
				if (instance.getPlayersInside().size() > 1) {
					TranslationService.getInstance().sendColorMessage(player, Color.INFO, "Время вышло! Ничья.", "Time's up! Draw.", "时间到了！ 拔枪");
					rewardDraw(player);
					TeleportService2.teleportFromEvent(player);
				}
			}
		}, BATTLE_ROUND_DURATION);
	}
	
	private void canEndTask() {
		if (this.endTask != null) {
			this.endTask.cancel(true);
			this.endTask = null;
		}
	}

	private void canWinnerTask() {
		if (this.winnderTask != null) {
			this.winnderTask.cancel(true);
			this.winnderTask = null;
		}
	}
	
	protected void sendTimer(Player player) {
		if(currentRound == 0) {	//prepare round
			long restTime = (startTime + PREPARE_ROUND_DURATION) - System.currentTimeMillis();
			if(restTime > 0)
				super.sendTimer(player, (int) (restTime / 1000));
		}
		else if (currentRound == 1) {
			long restTime = (startTime + BATTLE_ROUND_DURATION) - System.currentTimeMillis();
			if(restTime > 0)
				super.sendTimer(player, (int) (restTime / 1000));
		}
	}

	@Override
	public boolean onDie(Player victim, Creature lastAttacker) {;
		PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0, victim.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		PvpService.getInstance().doReward(victim);
		this.players.remove(victim);
		TranslationService.getInstance().sendColorMessage(victim, Color.ERROR, "Вы проиграли...", "You lost...", "你输了..");
		rewardLooser(victim);
		onRevive(victim, 0);
		TeleportService2.teleportFromEvent(victim);
		return true;
	}
	
	@Override
	public boolean onRevive(Player player, int skillId) {
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
 		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
 		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
 		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
 		player.getKnownList().doUpdate();
		return true;
	}
	
	@Override
	public void rewardWinner(final Player player) {
	}
	
	@Override
	public void rewardLooser(final Player player) {
	}
	
	@Override
	public void rewardLeaver(final Player player) {
	}

	@Override
	public void rewardDraw(Player player) {
	}
	
	@Override
	public boolean isPlayerNameOverride(Player player) {
		return HIDE_INFO;
	}

	@Override
	public boolean isLegionNameOverride(Player player) {
		return HIDE_INFO;
	}

	@Override
	public boolean isTitleOverride(Player player) {
		return HIDE_INFO;
	}

	@Override
	public boolean isAbyssRankOverride(Player player) {
		return true;
	}

	@Override
	public String getPlayerName(Player player) {
		return "Player-" + player.getObjectId();
	}

	@Override
	public int getTitleId(Player player) {
		return 0;
	}

	@Override
	public int getAbyssRank(Player player) {
		return 1;
	}
	
	@Override
	public String getLegionName(Player player) {
		return player.getObjectId().toString();
	}
	
	@Override
	public boolean isSpeakingBetweenFactionsEnabled() {
		return false;
	}
	
	@Override
	public boolean canUseSkill(Player player, Skill skill) {
		if(!super.canUseSkill(player, skill))
			return false;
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
}
