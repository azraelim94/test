/* Decompiler 98ms, total 1045ms, lines 544 */
package org.lightning.digital.game.handlers.events;

import java.util.HashMap;
import java.util.Iterator;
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
import org.lightning.digital.game.network.aion.serverpackets.SM_DIE;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_LEGION_UPDATE_TITLE;
import org.lightning.digital.game.network.aion.serverpackets.SM_PLAYER_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.services.PvpService;
import org.lightning.digital.game.services.custom.LadersService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.player.PlayerReviveService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

public class SoloBaseEventHandler extends GeneralEventHandler {
   protected long BATTLE_ROUND_DURATION = 180000L;
   protected long PREPARE_ROUND_DURATION = 20000L;
   protected long startTime = 0L;
   protected int currentRound = 1;
   protected AtomicBoolean isStarted = new AtomicBoolean(false);
   protected AtomicBoolean isFinished = new AtomicBoolean(false);
   protected Map<Integer, Integer> kills = new HashMap<Integer, Integer>();
   protected Future<?> battleRoundTask = null;
   protected EventDetailsService eventDetailsService;
   protected AtomicBoolean eventDetailsSend = new AtomicBoolean(false);
   protected long DETAILS_EVENT_DURATION = 10000L;
   private Map<Integer, EventTeam> team = new HashMap<Integer, EventTeam>();

   public void onEventCreate(WorldMapInstance inst) {
      super.onEventCreate(inst);
      this.startPrepareRound();
      super.openAllDoors();
      this.eventDetailsService = new EventDetailsService(this.instance, this.eventTemplate);
      this.eventDetailsSend.set(false);
   }

   protected void startPrepareRound() {
      this.isStarted.set(false);
      ++this.currentRound;
      this.startTime = System.currentTimeMillis();
      Iterator<?> var1 = this.instance.getPlayersInside().iterator();

      while(var1.hasNext()) {
         Player p = (Player)var1.next();
         if (p.getLifeStats().isAlreadyDead()) {
            ThreadPoolManager.getInstance().schedule(() -> {
               this.onRevive(p, 0);
               p.getCommonData().setDp(0);
               p.getEffectController().removeAbnormalEffectsByTargetSlot(SkillTargetSlot.DEBUFF);
               this.applyRoot(p);
               this.sendTimer(p);
               TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, new Object[]{"Приготовьтесь к следующему раунду!", "Prepare to next round!"});
            }, 7000L);
         } else {
            super.onTeleportEventTeam(p);
            p.getCommonData().setDp(0);
            p.getEffectController().removeAbnormalEffectsByTargetSlot(SkillTargetSlot.DEBUFF);
            this.applyRoot(p);
            this.sendTimer(p);
            TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, new Object[]{"Приготовьтесь к следующему раунду!", "Prepare to next round!"});
         }
      }

      if (!this.isFinished.get()) {
         this.scheduleBattleRoundStart();
      }

   }

   private void scheduleBattleRoundStart() {
      ThreadPoolManager.getInstance().schedule(() -> {
         this.startBattleRound();
      }, this.PREPARE_ROUND_DURATION);
      if (!this.eventDetailsSend.get()) {
         ThreadPoolManager.getInstance().schedule(() -> {
            this.eventDetailsService.sendDetails();
            this.eventDetailsSend.set(true);
         }, this.DETAILS_EVENT_DURATION);
      }

   }

   protected void startBattleRound() {
      this.isStarted.set(true);
      if (!this.isFinished.get()) {
         ++this.currentRound;
         this.startTime = System.currentTimeMillis();

         Player p;
         for(Iterator<?> var1 = this.instance.getPlayersInside().iterator(); var1.hasNext(); TranslationService.getInstance().sendBrightYellowMessageOnCenter(p, new Object[]{"Раунд начался! Деритесь!", "Round begun! Fight!"})) {
            p = (Player)var1.next();
            p.getLifeStats().increaseHp(TYPE.NATURAL_HP, p.getLifeStats().getMaxHp(), 0, LOG.HEAL);
            p.getLifeStats().increaseMp(TYPE.NATURAL_MP, p.getLifeStats().getMaxMp(), 0, LOG.MPHEAL);
            p.getCommonData().setDp(0);
            this.cancelRoot(p);
            this.sendTimer(p);
            if (p.isProtectionActive()) {
               p.getController().stopProtectionActiveTask();
            }
         }

         this.scheduleBattleRoundEnd();
      }
   }

   private void scheduleBattleRoundEnd() {
      this.battleRoundTask = ThreadPoolManager.getInstance().schedule(() -> {
         this.endBattleRound();
      }, this.BATTLE_ROUND_DURATION);
   }

   protected void endBattleRound() {
      this.announce(new Object[]{"Ничья!", "Draw!"});
      if (!this.finish(true)) {
         this.startPrepareRound();
      }

   }

   private void cancelBattleRoundTask() {
      if (this.battleRoundTask != null) {
         this.battleRoundTask.cancel(false);
         this.battleRoundTask = null;
      }

   }

   public void onEnterEvent(Player player) {
      super.onEnterEvent(player);
      if (!this.isStarted.get()) {
         super.onEventSoloTeam(player, this.team);
         super.onTeleportEventTeam(player);
         player.getLifeStats().increaseHp(TYPE.NATURAL_HP, player.getLifeStats().getMaxHp(), 0, LOG.HEAL);
         player.getLifeStats().increaseMp(TYPE.NATURAL_MP, player.getLifeStats().getMaxMp(), 0, LOG.MPHEAL);
         player.getCommonData().setDp(0);
         this.applyRoot(player);
         this.sendTimer(player);
         player.getEffectController().removeNoEventEffects();
         TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, new Object[]{"Приготовьтесь к поединку!", "Prepare to battle!"});
      } else if (!this.isFinished.get()) {
         this.sendTimer(player);
      }

      if (!this.kills.containsKey(player.getObjectId())) {
         this.kills.put(player.getObjectId(), 0);
      }

      this.eventDetailsService.addPC(player);
   }

   public void onPlayerLogOut(Player player) {
      TeleportService2.teleportFromEvent(player);
      ThreadPoolManager.getInstance().schedule(() -> {
         if (this.instance.getPlayersInside().size() == 1) {
            Iterator<?> var1 = this.instance.getPlayersInside().iterator();

            while(var1.hasNext()) {
               Player p = (Player)var1.next();
               this.announce(new Object[]{"Противник покинул бой! ", "The enemy has left the battle!"});
               this.cancelBattleRoundTask();
               TeleportService2.teleportFromEvent(p);
            }
         }

      }, 5000L);
   }

   public boolean onDie(Player victim, Creature lastAttacker) {
      if (victim.getAggroList().getMostPlayerDamage() != null) {
         lastAttacker = victim.getAggroList().getMostPlayerDamage();
      }

      PacketSendUtility.broadcastPacket(victim, new SM_EMOTION(victim, EmotionType.DIE, 0, victim.equals(lastAttacker) ? 0 : ((Creature)lastAttacker).getObjectId()), true);
      Player killer;
      if (lastAttacker instanceof Player) {
         killer = (Player)lastAttacker;
         this.onPvpKill(victim, killer);
      } else if (((Creature)lastAttacker).getMaster() instanceof Player) {
         killer = (Player)((Creature)lastAttacker).getMaster();
         this.onPvpKill(victim, killer);
      }

      PacketSendUtility.sendPacket(victim, new SM_DIE(false, false, 0, 8));
      return true;
   }

   private void onPvpKill(Player victim, Player killer) {
      if (killer.getObjectId() != victim.getObjectId()) {
         PvpService.getInstance().doReward(victim);
         this.increaseKills(killer);
         this.announce(new Object[]{"Победу в раунде одержал " + killer.getName(), killer.getName() + " won this round!"});
      }

      this.cancelBattleRoundTask();
      if (!this.finish(false)) {
         this.startPrepareRound();
      }

   }

   public boolean onRevive(Player player, int skillId) {
      PlayerReviveService.revive(player, 100, 100, false, skillId);
      PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
      PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
      PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
      PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
      player.getGameStats().updateStatsAndSpeedVisually();
      player.setIsFlyingBeforeDeath(false);
      player.getKnownList().doUpdate();
      super.onTeleportEventTeam(player);
      return true;
   }

   private void increaseKills(Player player) {
      if (!this.kills.containsKey(player.getObjectId())) {
         this.kills.put(player.getObjectId(), 0);
      }

      int oldKills = (Integer)this.kills.get(player.getObjectId());
      int newKills = oldKills + 1;
      this.kills.put(player.getObjectId(), newKills);
      PacketSendUtility.broadcastPacketAndReceive(player, new SM_LEGION_UPDATE_TITLE(player.getObjectId(), 0, this.getLegionName(player), 0));
   }

   private int getKills(Player player) {
      return !this.kills.containsKey(player.getObjectId()) ? 0 : (Integer)this.kills.get(player.getObjectId());
   }

   @SuppressWarnings("unchecked")
private boolean finish(boolean isDraw) {
      if (this.isFinished.get()) {
         return true;
      } else {
         Entry<Integer, Integer> pl2;
         if (this.instance.getPlayersInside().size() == 0) {
            this.isFinished.set(true);
            Iterator<?> var7 = this.kills.entrySet().iterator();

            while(var7.hasNext()) {
               pl2 = (Entry<Integer, Integer>)var7.next();
               this.rewardLooser((Integer)pl2.getKey());
            }

            return true;
         } else {
            Iterator<?> var4;
            Entry<Integer, Integer> e;
            if (this.instance.getPlayersInside().size() == 1) {
               this.isFinished.set(true);
               Player winner = (Player)this.instance.getPlayersInside().get(0);
               boolean hasWins = this.kills.get(winner.getObjectId()) != null && (Integer)this.kills.get(winner.getObjectId()) > 0;
               if (hasWins) {
                  this.rewardWinner(winner);
               } else {
                  TeleportService2.teleportFromEvent(winner);
               }

               this.kills.remove(winner.getObjectId());
               var4 = this.kills.entrySet().iterator();

               while(var4.hasNext()) {
                  e = (Entry<Integer, Integer>)var4.next();
                  this.rewardLooser((Integer)e.getKey());
               }

               return true;
            } else {
               if (this.instance.getPlayersInside().size() == 2) {
                  Entry<Integer, Integer> pl1 = null;
                  pl2 = null;
                  var4 = this.kills.entrySet().iterator();

                  while(var4.hasNext()) {
                     e = (Entry<Integer, Integer>)var4.next();
                     if (pl1 == null) {
                        pl1 = e;
                     } else if (pl2 == null) {
                        pl2 = e;
                     }
                  }

                  if ((Integer)pl1.getValue() - (Integer)pl2.getValue() >= 1 && this.currentRound >= 5 && !isDraw) {
                     this.rewardWinner(this.instance.getPlayer((Integer)pl1.getKey()));
                     this.rewardLooser((Integer)pl2.getKey());
                     this.isFinished.set(true);
                     return true;
                  }

                  if ((Integer)pl2.getValue() - (Integer)pl1.getValue() >= 1 && this.currentRound >= 5 && !isDraw) {
                     this.rewardWinner(this.instance.getPlayer((Integer)pl2.getKey()));
                     this.rewardLooser((Integer)pl1.getKey());
                     this.isFinished.set(true);
                     return true;
                  }
               }

               return false;
            }
         }
      }
   }

   public void rewardWinner(Player player) {
      if (player != null) {
         log.info(player.getName() + " got 1x1 win reward.");
         TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, new Object[]{"Победа! Хорошо сработано!", "Victory! Well done!"});
         BattlegroundRewardsService.getInstance().onReward(player, 20, ObjectStatus.WINNER);
         LadersService.getInstance().increaseRatingBgSoloPoint(player);
         ThreadPoolManager.getInstance().schedule(() -> {
            if (player.getLifeStats().isAlreadyDead()) {
               this.onRevive(player, 0);
            }

            this.cancelRoot(player);
    		super.returnPremiumBuff(player);
            TeleportService2.teleportFromEvent(player);
         }, 5000L);
      }
   }

   protected void rewardLooser(int playerId) {
      Player player = this.instance.getPlayer(playerId);
      log.info(player.getName() + " got 1x1 loose reward.");
      TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, new Object[]{"Поражение... Ты сражался как зверь! Примерно как хомячок.", "Defeat ... You fought like a beast! Like a hamster."});
      BattlegroundRewardsService.getInstance().onReward(player, 20, ObjectStatus.LOOSER);
      LadersService.getInstance().descreaseRatingBgSoloPoint(player);
      ThreadPoolManager.getInstance().schedule(() -> {
         if (player.getLifeStats().isAlreadyDead()) {
            this.onRevive(player, 0);
         }

         this.cancelRoot(player);
 		super.returnPremiumBuff(player);
         TeleportService2.teleportFromEvent(player);
      }, 5000L);
   }

   protected void rewardSurrender(Player player) {
      log.info(player.getName() + " got 1x1 surrender reward.");
      TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, new Object[]{"Ничья! Достойный противник, правда?", "Draw! A worthy opponent, right?"});
      BattlegroundRewardsService.getInstance().onReward(player, 20, ObjectStatus.DRAW);
      ThreadPoolManager.getInstance().schedule(() -> {
         if (player.getLifeStats().isAlreadyDead()) {
            this.onRevive(player, 0);
         }

 		super.returnPremiumBuff(player);
         TeleportService2.teleportFromEvent(player);
      }, 5000L);
   }

   protected void sendTimer(Player player) {
      long restTime;
      if (this.currentRound % 2 == 0) {
         restTime = this.startTime + this.PREPARE_ROUND_DURATION - System.currentTimeMillis();
         if (restTime > 0L) {
            super.sendTimer(player, (int)(restTime / 1000L));
         }
      } else {
         restTime = this.startTime + this.BATTLE_ROUND_DURATION - System.currentTimeMillis();
         if (restTime > 0L) {
            super.sendTimer(player, (int)(restTime / 1000L));
         }
      }

   }

   public boolean canUseSkill(Player player, Skill skill) {
      if (!super.canUseSkill(player, skill)) {
         return false;
      } else if (this.isFinished.get()) {
         return true;
      } else if (!skill.getSkillTemplate().hasReturnEffect() && !skill.getSkillTemplate().hasSummonGroupGate() && !skill.getSkillTemplate().hasEscape()) {
         if (skill.getSkillTemplate().getStartconditions() != null && skill.getSkillTemplate().getDpCondition() != null) {
            TranslationService.getInstance().sendMessage(player, new Object[]{"Использование DP скиллов запрещено", "Can't use DP skills here"});
            return false;
         } else if (!skill.getSkillTemplate().hasRebirthEffect() && !skill.getSkillTemplate().hasResurrectEffect()) {
            return true;
         } else {
            TranslationService.getInstance().sendMessage(player, new Object[]{"Использование воскрешающих скиллов запрещено", "Can't use ressurection skills here"});
            return false;
         }
      } else {
         TranslationService.getInstance().sendMessage(player, new Object[]{"Нельзя покинуть ивент до его завершения", "Can't leave event before end"});
         return false;
      }
   }

   public boolean canUseItem(Player player, Item item) {
      if (this.isFinished.get()) {
         return true;
      } else {
         switch(item.getItemId()) {
         case 160001273:
         case 160001274:
         case 160002273:
         case 160002274:
         case 161000004:
         case 161001004:
         case 162002024:
         case 164000010:
         case 164000095:
         case 164000266:
         case 182212596:
         case 182212603:
            return false;
         default:
            ItemActions actions = item.getItemTemplate().getActions();
            if (actions == null) {
               return true;
            } else {
               SkillUseAction skillUse = actions.getSkillUseAction();
               if (skillUse == null) {
                  return true;
               } else {
                  SkillTemplate skillTemplate = DataManager.SKILL_DATA.getSkillTemplate(skillUse.getSkillid());
                  if (skillTemplate.hasReturnEffect()) {
                     TranslationService.getInstance().sendMessage(player, new Object[]{"Нельзя покинуть ивент до его завершения", "Can't leave event before end"});
                     return false;
                  } else if (!skillTemplate.hasRebirthEffect() && !skillTemplate.hasResurrectEffect()) {
                     return true;
                  } else {
                     TranslationService.getInstance().sendMessage(player, new Object[]{"Использование воскрешающих скиллов запрещено", "Can't use ressurection skills here"});
                     return false;
                  }
               }
            }
         }
      }
   }

   public boolean isLegionNameOverride(Player player) {
      return true;
   }

   public String getLegionName(Player player) {
      return this.isFinished.get() ? "Event FINISHED" : "Wins: " + this.getKills(player);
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

   public boolean canSummonAttack(Player owner, Summon summon) {
      if (!this.isStarted.get()) {
         TranslationService.getInstance().sendMessage(owner, new Object[]{"Нельзя использовать суммона во время подготовки", "Cant use summons during prepare"});
         return false;
      } else {
         return true;
      }
   }

   public boolean canSummonCastspell(Player owner, Summon summon) {
      if (!this.isStarted.get()) {
         TranslationService.getInstance().sendMessage(owner, new Object[]{"Нельзя использовать суммона во время подготовки", "Cant use summons during prepare"});
         return false;
      } else {
         return true;
      }
   }

   public boolean canSummonCommand(Player owner, Summon summon) {
      if (!this.isStarted.get()) {
         TranslationService.getInstance().sendMessage(owner, new Object[]{"Нельзя использовать суммона во время подготовки", "Cant use summons during prepare"});
         return false;
      } else {
         return true;
      }
   }

   public int getEffectDuration(Player player, Effect effect) {
      return effect.getSkillId() == 948 ? effect.getDuration() / 5 : effect.getDuration();
   }

   public boolean canInviteGroup(Player inviter, Player invited) {
      return true;
   }

   public boolean canInviteAlliance(Player inviter, Player invited) {
      return true;
   }
}