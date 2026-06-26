/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.events.ffaDay;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Future;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.rating.EventRatingType;
import org.lightning.digital.game.engines.events.models.rating.RatingType;
import org.lightning.digital.game.engines.events.services.KillerSerisService;
import org.lightning.digital.game.engines.events.services.PlayerEventRatingService;
import org.lightning.digital.game.handlers.events.CustomEventInfoService;
import org.lightning.digital.game.handlers.events.PeriodicRewardEndEventService;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.calc.StatOwner;
import org.lightning.digital.game.model.stats.calc.functions.AbsoluteStatSetFunction;
import org.lightning.digital.game.model.stats.calc.functions.IStatFunction;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;


@EventID(6000)
public class FFAEventHandler_6000 extends GeneralEventHandler implements StatOwner {
   protected boolean HIDE_INFO = true;
   protected boolean HIDE_APPEARANCE = true;
   protected int INVUL_SKILL_ID = 19145;
   protected int INVUL_SKILL_DURATION = 5000;
   protected boolean PVP_STATS_ENABLED = true;
   protected Future<?> infoTask;
   protected Future<?> rewardTask;
   protected Future<?> clearTask;
   private ZeroPvpStats zeroPvpStats = new ZeroPvpStats();
   protected boolean gameZoneEnabled = false;
   protected PeriodicRewardEndEventService rewardEndEventService; 
   protected CustomEventInfoService eventInfoService;
   private KillerSerisService killerSeries;

   public void onEventCreate(WorldMapInstance instance) {
      super.onEventCreate(instance);
      super.openAllDoors();
      super.setRatingPoints(new PlayerEventRatingService(RatingType.PLAYER_CLASS, EventRatingType.PLAYER, instance));
      this.eventInfoService = new CustomEventInfoService(instance, this.eventTemplate);
      this.rewardEndEventService = new PeriodicRewardEndEventService(instance, this.eventTemplate, this, "FFA", 5);
      this.killerSeries = new KillerSerisService(instance);
   }
   
   public void onEventDestroy() {
	      this.infoTask.cancel(false);
	      this.rewardTask.cancel(false);
	      this.clearTask.cancel(false);
	      this.resPositionService.onDestroy();
	      Iterator<?> var1 = this.instance.getPlayersInside().iterator();

	      while(var1.hasNext()) {
	         Player p = (Player)var1.next();
	         TeleportService2.teleportFromEvent(p);
	         this.eventInfoService.sendTimer(p, true);
	      }

	      super.onEventDestroy();
	   }

	@Override
	public void onEnterEvent(Player player) {
		super.onEnterEvent(player);
		player.getEffectController().removeNoEventEffects();
		if(!PVP_STATS_ENABLED) {
			zeroPvpStats.apply(player);
			super.returnPremiumBuff(player);
			TranslationService.getInstance().sendWhiteMessage(player, 
				"Вы вошли в FFA локацию. В данной локации все остальные игроки враждебны вам. PvP статы отключены.",
				"You've entered FFA location. In this location all other players are your enemies. PvP stats disabled.");
		}
        this.eventInfoService.sendTimer(player, false);
	}
	
	   public void onPlayerLogOut(Player player) {
		      TeleportService2.teleportFromEvent(player);
		      this.eventInfoService.sendTimer(player, true);
		      this.killerSeries.resetKills(player);
		   }
	   
	   public void onLeaveEvent(Player player) {
		      super.onLeaveEvent(player);
		      this.eventInfoService.sendTimer(player, true);
		      this.killerSeries.resetKills(player);
		   }
	   
	   public void onAFK(Player player) {
		      super.onAFK(player);
		      TeleportService2.teleportFromEvent(player);
		      this.eventInfoService.sendTimer(player, true);
		      this.killerSeries.resetKills(player);
		   }

	@Override
	public boolean onDie(Player victim, Creature lastAttacker) {
		if(victim.getAggroList().getMostPlayerDamage() != null)
			lastAttacker = victim.getAggroList().getMostPlayerDamage();
		PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0, victim.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
		Player killer = null;
		
		if (lastAttacker instanceof Player) {
			killer = (Player) lastAttacker;
			onPvpKillAction(victim, killer);
		}
		else if(lastAttacker.getMaster() instanceof Player) {
			killer = (Player) lastAttacker.getMaster();
			onPvpKillAction(victim, killer);
		}
		boolean showPacket = victim.hasResurrectBase() ? false : true;
		if (showPacket) {
			PacketSendUtility.sendPacket(victim, new SM_DIE(false, false, 0, 8));
		}
		if (lastAttacker instanceof Player || lastAttacker.getMaster() instanceof Player) {
			this.killerSeries.killedSuperKiller(killer, victim);
			this.killerSeries.resetKills(victim);
			super.getRatingPoints().increasePoints(killer, victim, false);
		}
		return true;
	}

	@Override
	public boolean onRevive(Player player, int skillId) {
		PlayerReviveService.revive(player, 100, 100, false, skillId);
		PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
		PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
		PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
		PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
		SkillEngine.getInstance().applyEffectDirectly(INVUL_SKILL_ID, player, player, INVUL_SKILL_DURATION);
		super.teleportToEventStart(player);
        this.eventInfoService.sendTimer(player, false);
		player.getKnownList().doUpdate();
		return true;
	}
	
	@Override
	public void onPvpKillAction(Player victim, Player killer) {
 	if(killer.getObjectId() != victim.getObjectId()) {
 		PvpService.getInstance().doReward(victim);
 			this.killerSeries.increaseKills(killer);
			healAfterKill(killer);
		}
	}
	
	private void healAfterKill(Player killer) {
		if(killer.getLifeStats().isAlreadyDead())
			return;
		killer.getLifeStats().increaseHp(TYPE.NATURAL_HP, 1500, 0, LOG.HEAL);
		killer.getLifeStats().increaseMp(TYPE.NATURAL_MP, 1500, 0, LOG.MPHEAL);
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
	public boolean isMorphOverride(Player player) {
		return HIDE_APPEARANCE;
	}

	@Override
	public String getPlayerName(Player player) {
		return "Player-" + player.getObjectId();
	}

	@Override
	public String getLegionName(Player player) {
		return "\ue06e FFA \ue06e";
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
	public int getMorphId(Player player) {
		return player.getRace() == Race.ELYOS ? 202619 : 202620;
	}
	
	@Override
	public boolean handleChatMessage(Player player, String message) {
		if (message.equalsIgnoreCase(".sets")) {
			TranslationService.getInstance().sendColorMessage(player, Color.ERROR, 
					"Использование команды запрещено.",
					"Use of the command is prohibited.",
					"禁止使用该命令。");
			return true;
		}
		return false;
	}
	
	class ZeroPvpStats implements StatOwner {
		
		private static final int STAT_VALUE = 0;
		private List<IStatFunction> functions = new ArrayList<IStatFunction>();
		
		ZeroPvpStats() {
			this.functions.add(new AbsoluteStatSetFunction(StatEnum.PVP_ATTACK_RATIO, STAT_VALUE));
			this.functions.add(new AbsoluteStatSetFunction(StatEnum.PVP_ATTACK_RATIO_PHYSICAL, STAT_VALUE));
			this.functions.add(new AbsoluteStatSetFunction(StatEnum.PVP_ATTACK_RATIO_MAGICAL, STAT_VALUE));
			this.functions.add(new AbsoluteStatSetFunction(StatEnum.PVP_DEFEND_RATIO, STAT_VALUE));
		}
		
		public void apply(Player p) {
			p.getGameStats().addEffect(this, functions);
		}
		
		public void cancel(Player p) {
			p.getGameStats().endEffect(this);
		}

	}
}
