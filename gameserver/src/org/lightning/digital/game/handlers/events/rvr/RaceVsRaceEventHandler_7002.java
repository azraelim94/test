/*
s * This file is part of Lightning Digital <lightning-digital.ru>.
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
package org.lightning.digital.game.handlers.events.rvr;

import java.util.Iterator;
import java.util.concurrent.Future;

import org.lightning.digital.game.engines.events.annotations.EventID;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.models.rating.EventRatingType;
import org.lightning.digital.game.engines.events.models.rating.RatingType;
import org.lightning.digital.game.engines.events.services.KillerSerisService;
import org.lightning.digital.game.engines.events.services.PlayerEventRatingService;
import org.lightning.digital.game.engines.events.services.TeamKillerSerisService;
import org.lightning.digital.game.handlers.events.CustomEventInfoService;
import org.lightning.digital.game.handlers.events.PeriodicRewardEndEventService;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

/**
 * @author WeRn
 *
 */
@EventID(7002)
public class RaceVsRaceEventHandler_7002 extends GeneralEventHandler {
   protected int RATING_SHOW_INTERVAL = 120000;
   protected int INVUL_SKILL_ID = 19145;
   protected int INVUL_SKILL_DURATION = 5000;
   private Future<?> ratingInfoTask = null;
   protected CustomEventInfoService eventInfoService;
   protected PeriodicRewardEndEventService rewardEndEventService;
   private KillerSerisService killerSeries;
   private TeamKillerSerisService teamKillersSeries;
   private int deadNpcs = 0;

   public void onEventCreate(WorldMapInstance instance) {
      super.onEventCreate(instance);
      super.openAllDoors();
      super.setRatingPoints(new PlayerEventRatingService(RatingType.ABYSS, EventRatingType.PLAYER, instance));
      this.eventInfoService = new CustomEventInfoService(instance, this.eventTemplate);
      this.rewardEndEventService = new PeriodicRewardEndEventService(instance, this.eventTemplate, this, "RVR", 5);
      this.killerSeries = new KillerSerisService(instance);
      this.teamKillersSeries = new TeamKillerSerisService(instance);
      ThreadPoolManager.getInstance().schedule(() -> {
         Iterator<?> var2 = instance.getPlayersInside().iterator();

         while(var2.hasNext()) {
            Player player = (Player)var2.next();
            TranslationService.getInstance().sendTranslationMessage(player, 100023);
         }

         super.spawnEventObject(219367, 636.5812F, 767.0171F, 293.0038F, (byte)1, 0, 0);
         super.spawnEventObject(219368, 836.9579F, 936.90375F, 298.00793F, (byte)68, 0, 0);
         super.spawnEventObject(219365, 858.5402F, 594.7421F, 297.2529F, (byte)52, 0, 0);
         super.spawnEventObject(219366, 1119.609F, 767.3806F, 301.32376F, (byte)60, 0, 0);
      }, 300000L);
   }

   private void stopRatingTask() {
      if (this.ratingInfoTask != null) {
         this.ratingInfoTask.cancel(false);
         this.ratingInfoTask = null;
      }

   }

   public void onEventDestroy() {
      this.stopRatingTask();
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
      this.eventInfoService.sendTimer(player, false);
   }

   public void onLeaveEvent(Player player) {
      super.onLeaveEvent(player);
      this.eventInfoService.sendTimer(player, true);
      this.killerSeries.resetKills(player);
      this.teamKillersSeries.resetKills(player);
   }

   public void onDie(Npc npc, Creature lastAttacker) {
      Iterator<?> var3;
      Player player;
      switch(npc.getNpcId()) {
      case 219311:
         var3 = this.instance.getPlayersInside().iterator();

         while(var3.hasNext()) {
            player = (Player)var3.next();
            TranslationService.getInstance().sendTranslationMessage(player, 100030);
         }

         int eRace = npc.getAggroList().getDamageForRace(Race.ELYOS);
         int aRace = npc.getAggroList().getDamageForRace(Race.ASMODIANS);
         Race winnerRace = null;
         if (eRace > aRace) {
            winnerRace = Race.ELYOS;
         } else if (aRace > eRace) {
            winnerRace = Race.ASMODIANS;
         }

         if (winnerRace == null) {
            return;
         }

         Iterator<Player> var6 = (winnerRace == Race.ELYOS ? this.instance.getElyPlayersInside() : this.instance.getAsmoPlayersInside()).iterator();

         while(var6.hasNext()) {
        	 Player p = (Player)var6.next();
            if (p.getRace() == winnerRace && MathUtil.getDistance(p, npc) <= 100.0D) {
               log.info(p.getName() + " got reward for RvR RAID Boss");
               ItemService.addItem(p, 188053897, 1L);
               AbyssPointsService.getInstance().increase(p, 500000);
               GloryPointsService.getInstance().increase(p, 500);
            }
         }

         return;
      case 219365:
         var3 = this.instance.getPlayersInside().iterator();

         while(var3.hasNext()) {
            player = (Player)var3.next();
            TranslationService.getInstance().sendTranslationMessage(player, 100026);
         }

         this.spawnBossUpdate();
         break;
      case 219366:
         var3 = this.instance.getPlayersInside().iterator();

         while(var3.hasNext()) {
            player = (Player)var3.next();
            TranslationService.getInstance().sendTranslationMessage(player, 100027);
         }

         this.spawnBossUpdate();
         break;
      case 219367:
         var3 = this.instance.getPlayersInside().iterator();

         while(var3.hasNext()) {
            player = (Player)var3.next();
            TranslationService.getInstance().sendTranslationMessage(player, 100024);
         }

         this.spawnBossUpdate();
         break;
      case 219368:
         var3 = this.instance.getPlayersInside().iterator();

         while(var3.hasNext()) {
            player = (Player)var3.next();
            TranslationService.getInstance().sendTranslationMessage(player, 100025);
         }

         this.spawnBossUpdate();
      }

   }

   private void spawnBossUpdate() {
      ++this.deadNpcs;
      if (this.deadNpcs == 4) {
         ThreadPoolManager.getInstance().schedule(() -> {
            Iterator<?> var1 = this.instance.getPlayersInside().iterator();

            while(var1.hasNext()) {
               Player player = (Player)var1.next();
               TranslationService.getInstance().sendTranslationMessage(player, 100028);
            }

         }, 30000L);
         ThreadPoolManager.getInstance().schedule(() -> {
            Iterator<?> var1 = this.instance.getPlayersInside().iterator();

            while(var1.hasNext()) {
               Player player = (Player)var1.next();
               TranslationService.getInstance().sendTranslationMessage(player, 100029);
            }

            super.spawnEventObject(832819, 1285.8555F, 767.5698F, 304.3182F, (byte)60, 0, 0);
            super.spawnEventObject(219311, 1285.8555F, 767.5698F, 304.3182F, (byte)60, 0, 0);
         }, 60000L);
      }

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
			this.killerSeries.killedSuperKiller(killer, victim);
			this.killerSeries.resetKills(victim);
			this.teamKillersSeries.killedSuperKiller(killer, victim);
			this.teamKillersSeries.resetKills(victim);
			super.getRatingPoints().increasePoints(killer, victim, true);
		}
		return true;
	}

	private void onPvpKill(Player victim, Player killer) {
	  	if(killer.getObjectId() != victim.getObjectId()) {
	  		PvpService.getInstance().doReward(victim);
			this.killerSeries.increaseKills(killer);
			this.teamKillersSeries.increaseKills(killer);
		}
	}

   public boolean onRevive(Player player, int skillId) {
      PlayerReviveService.revive(player, 100, 100, false, skillId);
      PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
      PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
      PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
      PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
      SkillEngine.getInstance().applyEffectDirectly(this.INVUL_SKILL_ID, player, player, this.INVUL_SKILL_DURATION);
      super.teleportToEventStart(player);
      player.getKnownList().doUpdate();
      return true;
   }
}

