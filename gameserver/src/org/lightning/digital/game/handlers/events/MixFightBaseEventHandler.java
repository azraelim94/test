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

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.Future;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.rating.EventRatingType;
import org.lightning.digital.game.engines.events.models.rating.RatingType;
import org.lightning.digital.game.engines.events.services.PlayerEventRatingService;
import org.lightning.digital.game.engines.events.services.ResPlayerPositionService;
import org.lightning.digital.game.engines.events.services.TeamKillerSerisService;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Point;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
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
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author Interlude
 *
 */
public class MixFightBaseEventHandler extends GeneralEventHandler {
	   protected int INVUL_SKILL_ID = 19145;
	   protected int INVUL_SKILL_DURATION = 10000;
	   protected int HIDE_SKILL_ID = 11571;
	   protected int HIDE_SKILL_DURATION = 10000;
	   private Map<Integer, Integer> teamDeaths = new HashMap<Integer, Integer>();
	   protected Map<Integer, Integer> teamStructure = new HashMap<Integer, Integer>();
	   protected Map<Integer, PlayerGroup> instanceGroups;
	   protected Future<?> infoTask;
	   protected Future<?> rewardTask;
	   protected Future<?> clearTask;
	   protected ResPlayerPositionService resPositionService;
	   protected PeriodicRewardEndEventService rewardEndEventService;
	   protected TeamKillerSerisService teamKillersSeries;
	   protected CustomEventInfoService eventInfoService;
	   CustomEvent customEvent;
	   Point point;

	   public MixFightBaseEventHandler() {
	      this.customEvent = DataManager.CUSTOM_EVENTS_DATA.getCustomEvent(5200);
	      this.point = null;
	   }

	   public void onEventCreate(WorldMapInstance inst) {
	      super.onEventCreate(inst);
	      super.openAllDoors();
	      super.setRatingPoints(new PlayerEventRatingService(RatingType.PLAYER_CLASS, EventRatingType.GROUP, this.instance));
	      this.eventInfoService = new CustomEventInfoService(this.instance, this.eventTemplate);
	      this.instanceGroups = new HashMap<Integer, PlayerGroup>();
	      this.resPositionService = new ResPlayerPositionService(this.instance, this.eventTemplate);
	      this.rewardEndEventService = new PeriodicRewardEndEventService(this.instance, this.eventTemplate, this, "MIX_FIGHT", 5);
	      this.teamKillersSeries = new TeamKillerSerisService(this.instance);
	   }

	   public void onEventDestroy() {
	      this.infoTask.cancel(false);
	      this.rewardTask.cancel(false);
	      this.clearTask.cancel(false);
	      this.teamStructure.clear();
	      this.resPositionService.onDestroy();
	      Iterator<?> var1 = this.instance.getPlayersInside().iterator();

	      while(var1.hasNext()) {
	         Player p = (Player)var1.next();
	         TeleportService2.teleportFromEvent(p);
	         this.eventInfoService.sendTimer(p, true);
	      }

	      super.onEventDestroy();
	   }

	   public void onEnterEvent(Player player) {
	      super.onEnterEvent(player);
	      if (!player.isInTeam()) {
	         TeleportService2.teleportFromEvent(player);
	      } else {
	         if (!this.instanceGroups.containsKey(player.getPlayerGroup2().getObjectId())) {
	            this.instanceGroups.put(player.getPlayerGroup2().getObjectId(), player.getPlayerGroup2());
	            player.getPlayerGroup2().setLookGroup(true);
	         }

	         if (!this.teamStructure.containsKey(player.getObjectId())) {
	            Iterator<?> var2 = player.getCurrentTeam().getOnlineMembers().iterator();

	            while(var2.hasNext()) {
	               Player member = (Player)var2.next();
	               this.teamStructure.put(member.getObjectId(), player.getCurrentTeam().getObjectId());
	            }
	         }
	         TranslationService.getInstance().sendWhiteMessage(player, new Object[]{"Вы вошли в Mix Fight локацию. В данной локации все остальные игроки враждебны вам.", "You've entered Mix Fight location. In this location all other players are your enemies."});
	         this.applyRoot(player);
	         this.sendTimer(player, 10);
	         ThreadPoolManager.getInstance().schedule(() -> {
	            this.eventInfoService.sendTimer(player, false);
	            this.cancelRoot(player);
	         }, 10000L);
	      }
	   }

	   protected void sendTimer(Player player, int timeSeconds) {
	      PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, timeSeconds));
	   }

	   public void endTimer(Player player) {
	      PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 0));
	   }


		@Override
		public boolean onDie(Player victim, Creature lastAttacker) {
			if(victim.getAggroList().getMostPlayerDamage() != null)
				lastAttacker = victim.getAggroList().getMostPlayerDamage();
			PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0, victim.equals(lastAttacker) ? 0 : lastAttacker.getObjectId()), true);
			Player killer = null;
			if (lastAttacker instanceof Player) {
				killer = (Player) lastAttacker;
				onPvpKill(victim, killer);
			}
			else if(lastAttacker.getMaster() instanceof Player) {
				killer = (Player) lastAttacker.getMaster();
				onPvpKill(victim, killer);
			}
			boolean showPacket = victim.hasResurrectBase() ? false : true;
			if (showPacket) {
				PacketSendUtility.sendPacket(victim, new SM_DIE(victim.canUseRebirthRevive(), victim.haveSelfRezItem(), 0, 8));
			}
			if (lastAttacker instanceof Player || lastAttacker.getMaster() instanceof Player) {
				this.teamKillersSeries.killedSuperKiller(killer, victim);
				this.teamKillersSeries.resetKills(victim);
				super.getRatingPoints().increasePoints(killer, victim, false);
			}
			return true;
		}

		public void onPvpKill(Player victim, Player killer) {
			if (PvpService.getInstance().getKillsFor(killer.getObjectId(), victim.getObjectId()) < 30) {
				PvpService.getInstance().doReward(victim);
				increaseTeamDeaths(victim);
				
				this.teamKillersSeries.increaseKills(killer);
				healAfterKill(killer);
			}
		}

	   private void increaseTeamDeaths(Player player) {
	      if (player.isInGroup2()) {
	         if (!this.teamDeaths.containsKey(player.getPlayerGroup2().getObjectId())) {
	            this.teamDeaths.put(player.getPlayerGroup2().getObjectId(), 0);
	         }

	         int oldValue = (Integer)this.teamDeaths.get(player.getPlayerGroup2().getObjectId());
	         int newValue = oldValue + 1;
	         this.teamDeaths.put(player.getPlayerGroup2().getObjectId(), newValue);
	      }
	   }

	   public int getTeamDeaths(Player player) {
	      if (!player.isInGroup2()) {
	         return 0;
	      } else {
	         return !this.teamDeaths.containsKey(player.getPlayerGroup2().getObjectId()) ? 0 : (Integer)this.teamDeaths.get(player.getPlayerGroup2().getObjectId());
	      }
	   }

	   public boolean onRevive(Player player, int skillId) {
	      PlayerReviveService.revive(player, 100, 100, false, skillId);
	      PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
	      PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
	      PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
	      PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
	      SkillEngine.getInstance().applyEffectDirectly(this.HIDE_SKILL_ID, player, player, this.HIDE_SKILL_DURATION);
	      SkillEngine.getInstance().applyEffectDirectly(this.INVUL_SKILL_ID, player, player, this.INVUL_SKILL_DURATION);
	      this.newResPositionTeam(player);
	      player.getKnownList().doUpdate();
	      return true;
	   }

	   private void newResPositionTeam(Player player) {
	      Iterator<?> var2 = player.getCurrentGroup().getMembers().iterator();

	      while(var2.hasNext()) {
	         Player member = (Player)var2.next();
	         if (!member.getLifeStats().isAlreadyDead()) {
	            if (member.isOnline()) {
	               TeleportService2.teleportToEvent(player, member.getWorldId(), member.getInstanceId(), member.getX(), member.getY(), member.getZ(), member.getHeading());
	               this.applyRoot(player);
	               this.eventInfoService.sendTimer(player, true);
	               this.sendTimer(player, 10);
	               ThreadPoolManager.getInstance().schedule(() -> {
	                  this.eventInfoService.sendTimer(player, false);
	                  this.cancelRoot(player);
	               }, 10000L);
	            }
	         } else if (member.isOnline()) {
	            this.teleportToEventStart(player);
	            this.applyRoot(player);
	            this.eventInfoService.sendTimer(player, true);
	            this.sendTimer(player, 10);
	            ThreadPoolManager.getInstance().schedule(() -> {
	               this.eventInfoService.sendTimer(player, false);
	               this.cancelRoot(player);
	            }, 10000L);
	         } else {
	            this.eventInfoService.sendTimer(player, true);
	            this.cancelRoot(player);
	            TeleportService2.teleportFromEvent(player);
	         }
	      }

	   }

	   private void healAfterKill(Player killer) {
	      if (!killer.getLifeStats().isAlreadyDead()) {
	         killer.getLifeStats().increaseHp(TYPE.NATURAL_HP, 2500, 0, LOG.HEAL);
	         killer.getLifeStats().increaseMp(TYPE.NATURAL_MP, 2500, 0, LOG.MPHEAL);
	         TranslationService.getInstance().sendWhiteMessage(killer, new Object[]{"Вы восстанавливаете НР, убивая врагов!", "You fill your HP by killing enemies!"});
	      }
	   }

	   public boolean isLegionNameOverride(Player player) {
	      return true;
	   }

	   public boolean isAbyssRankOverride(Player player) {
	      return true;
	   }

	   public String getLegionName(Player player) {
	      return "\ue06e MIX-FIGHT \ue06e";
	   }

	   public int getTitleId(Player player) {
	      return 0;
	   }

	   public int getAbyssRank(Player player) {
	      return 1;
	   }

	   public int getMorphId(Player player) {
	      return player.getRace() == Race.ELYOS ? 202619 : 202620;
	   }

	   public void onLeaveTeam(Player player) {
	      super.onLeaveTeam(player);
	      if (player.isInGroup2()) {
	         player.getPlayerGroup2().setLookGroup(false);
	         Iterator<?> var2 = player.getPlayerGroup2().getOnlineMembers().iterator();

	         while(var2.hasNext()) {
	            Player member = (Player)var2.next();
	            TranslationService.getInstance().sendBrightYellowMessage(member, new Object[]{"Напарник вышел из группы. Вы перенесены на респавн расы!"});
	            TeleportService2.teleportFromEvent(member);
	         }
	      } else {
	         TeleportService2.teleportFromEvent(player);
	      }

	   }

	   public void onPlayerLogOut(Player player) {
	      TeleportService2.teleportFromEvent(player);
	      this.eventInfoService.sendTimer(player, true);
	      this.teamKillersSeries.resetKills(player);
	   }

	   public void onLeaveEvent(Player player) {
	      super.onLeaveEvent(player);
	      this.eventInfoService.sendTimer(player, true);
	      this.teamKillersSeries.resetKills(player);
	   }

	   public void onAFK(Player player) {
	      super.onAFK(player);
	      TeleportService2.teleportFromEvent(player);
	      this.eventInfoService.sendTimer(player, true);
	      this.teamKillersSeries.resetKills(player);
	   }

	   public boolean isGroupChatEnabled() {
	      return true;
	   }

	   public boolean isInSameTeamOverriden() {
	      return true;
	   }

	   public boolean isInSameTeam(Player p1, Player p2) {
	      return p1.isInTeam() && p2.isInTeam() && p1.getCurrentTeam().getTeamId() == p2.getCurrentTeam().getTeamId();
	   }

	   public boolean canUseItem(Player player, Item item) {
	      if (!super.canUseItem(player, item)) {
	         return true;
	      } else {
	         switch(item.getItemId()) {
	         case 161000003:
	         case 161000004:
	         case 161000005:
	         case 161001004:
	         case 164000010:
	            return false;
	         default:
	            return true;
	         }
	      }
	   }

	   public boolean canUseSkill(Player player, Skill skill) {
	      if (!super.canUseSkill(player, skill)) {
	         return false;
	      } else if (!skill.getSkillTemplate().hasRebirthEffect() && !skill.getSkillTemplate().hasResurrectEffect()) {
	         return true;
	      } else {
	         TranslationService.getInstance().sendMessage(player, new Object[]{"Использование воскрешающих скиллов запрещено", "Can't use ressurection skills here"});
	         return false;
	      }
	   }
	}
