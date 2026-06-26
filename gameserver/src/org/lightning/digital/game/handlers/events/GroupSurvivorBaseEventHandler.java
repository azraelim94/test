/* Decompiler 137ms, total 1208ms, lines 783 */
package org.lightning.digital.game.handlers.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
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
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.group.PlayerGroupService;
import org.lightning.digital.game.model.templates.item.actions.ItemActions;
import org.lightning.digital.game.model.templates.item.actions.SkillUseAction;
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

public class GroupSurvivorBaseEventHandler extends GeneralEventHandler {
   protected long BATTLE_ROUND_DURATION = 180000L;
   protected long PREPARE_ROUND_DURATION = 30000L;
   protected long startTime = 0L;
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

   public void onEventCreate(WorldMapInstance inst) {
      super.onEventCreate(inst);
      this.startPrepareRound();
      this.playersPerTeam = this.eventTemplate.getRegProperties().getPlayersRequired() / this.eventTemplate.getRegProperties().getTeamsRequired();
      this.eventDetailsService = new EventDetailsService(inst, this.eventTemplate);
      this.eventDetailsSend.set(false);
   }

   protected void startPrepareRound() {
      this.isStarted.set(false);
      ++this.currentRound;
      this.startTime = System.currentTimeMillis();
      this.deadPlayers.clear();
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
            p.getLifeStats().increaseHp(TYPE.HP, p.getLifeStats().getMaxHp(), 0, LOG.REGULAR);
            p.getLifeStats().increaseMp(TYPE.MP, p.getLifeStats().getMaxMp(), 0, LOG.REGULAR);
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
            this.eventDetailsService.sendDetailsGroup();
            this.eventDetailsSend.set(true);
         }, this.PREPARE_ROUND_DURATION - 10000L);
      }
   }

   protected void startBattleRound() {
      this.isStarted.set(true);
      ++this.currentRound;
      this.startTime = System.currentTimeMillis();
      this.resetKills();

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

   private void scheduleBattleRoundEnd() {
      this.battleRoundTask = ThreadPoolManager.getInstance().schedule(() -> {
         this.battleRoundTimeout();
      }, this.BATTLE_ROUND_DURATION);
   }

   protected void battleRoundTimeout() {
      PlayerGroup winner = this.getRoundWinner();
      if (winner != null) {
         this.increaseWins(winner);
      }

      this.announceRoundWinner(winner);
      if (!this.finish()) {
         this.startPrepareRound();
      }

   }

   private PlayerGroup getRoundWinner() {
      if (this.instance.getGroupsInside().size() == 2) {
         Entry<Integer, Integer> pg1 = null;
         Entry<Integer, Integer> pg2 = null;
         Iterator<?> var3 = this.kills.entrySet().iterator();

         while(var3.hasNext()) {
            @SuppressWarnings("unchecked")
			Entry<Integer, Integer> e = (Entry<Integer, Integer>)var3.next();
            if (pg1 == null) {
               pg1 = e;
            } else if (pg2 == null) {
               pg2 = e;
            }
         }

         Integer winnerGroupId;
         PlayerGroup pg;
         if ((Integer)pg1.getValue() > (Integer)pg2.getValue()) {
            winnerGroupId = (Integer)pg1.getKey();
            pg = this.instance.getPlayerGroup(winnerGroupId);
            return pg;
         }

         if ((Integer)pg1.getValue() < (Integer)pg2.getValue()) {
            winnerGroupId = (Integer)pg2.getKey();
            pg = this.instance.getPlayerGroup(winnerGroupId);
            return pg;
         }

         if (pg1.getValue() == pg2.getValue()) {
            return null;
         }
      }

      return null;
   }

   private void announceRoundWinner(PlayerGroup pg) {
      if (pg != null) {
         String leaderName = ((Player)pg.getLeaderObject()).getName();
         this.announce(new Object[]{"Победу в раунде одержала группа " + leaderName + "!", leaderName + " group won this round!"});
      } else {
         this.announce(new Object[]{"Раунд завершился ничьей!", "Draw!"});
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
         super.onEnterEventTeam(player);
         super.onTeleportEventTeam(player);
         this.eventDetailsService.addPG(player.getCurrentGroup());
         player.getLifeStats().increaseHp(TYPE.NATURAL_HP, player.getLifeStats().getMaxHp(), 0, LOG.HEAL);
         player.getLifeStats().increaseMp(TYPE.NATURAL_MP, player.getLifeStats().getMaxMp(), 0, LOG.MPHEAL);
         player.getCommonData().setDp(0);
         this.applyRoot(player);
         this.sendTimer(player);
         player.getEffectController().removeNoEventEffects();
         if (player.isInGroup2()) {
            super.setGroupTypeIfNot(player.getPlayerGroup2(), TeamType.AUTO_GROUP);
         }

         TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, new Object[]{"Приготовьтесь к поединку!", "Prepare to battle!"});
      } else if (!this.isFinished.get()) {
         this.sendTimer(player);
      }

      if (player.isInGroup2() && !this.kills.containsKey(player.getPlayerGroup2().getObjectId())) {
         this.kills.put(player.getPlayerGroup2().getObjectId(), 0);
      }

      if (player.isInGroup2() && !this.winsCount.containsKey(player.getPlayerGroup2().getObjectId())) {
         this.winsCount.put(player.getPlayerGroup2().getObjectId(), 0);
      }

      if (!this.players.contains(player.getObjectId())) {
         this.players.add(player.getObjectId());
      }

      this.Announce2x2(player);
      this.Announce3x3(player);
      this.Announce6x6(player);
   }

   protected void Announce2x2(Player player) {
   }

   protected void Announce3x3(Player player) {
   }

   protected void Announce6x6(Player player) {
   }

   public void onPlayerLogOut(Player player) {
      TeleportService2.teleportFromEvent(player);
      PlayerGroupService.removePlayer(player);
      ThreadPoolManager.getInstance().schedule(() -> {
         if (this.instance.getGroupsInside().size() == 1) {
            Iterator<?> var1 = this.instance.getPlayersInside().iterator();

            while(var1.hasNext()) {
               Player p = (Player)var1.next();
               this.announce(new Object[]{"Все противники покинули бой! ", "All opponents have left the battle!"});
               TeleportService2.teleportFromEvent(p);
               this.cancelBattleRoundTask();
            }
         }

      }, 5000L);
   }

   public boolean onDie(Player victim, Creature lastAttacker) {
      this.deadPlayers.add(victim.getObjectId());
	  victim.getEffectController().removeToogleSkills();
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

      TranslationService.getInstance().sendMessage(victim, new Object[]{"Вы будете воскрешены в конце раунда", "You'll be ressurected at round end"});
      return true;
   }

   private void onPvpKill(Player victim, Player killer) {
      if (victim.isInGroup2() && killer.isInGroup2()) {
         Iterator<?> var3;
         Player member;
         if (killer.getObjectId() != victim.getObjectId()) {
            PvpService.getInstance().doReward(victim);
            this.increaseKills(killer, victim);
         } else {
            var3 = this.instance.getPlayersInside().iterator();

            while(var3.hasNext()) {
               member = (Player)var3.next();
               if (member.getPlayerGroup2().getObjectId() != victim.getPlayerGroup2().getObjectId()) {
                  this.increaseKills(member, victim);
                  break;
               }
            }
         }

         var3 = victim.getPlayerGroup2().getMembers().iterator();

         while(var3.hasNext()) {
            member = (Player)var3.next();
            if (!member.getLifeStats().isAlreadyDead() && this.instance.getPlayer(member.getObjectId()) != null) {
               return;
            }
         }

         if (killer.getObjectId() != victim.getObjectId()) {
            this.increaseWins(killer.getPlayerGroup2());
            this.announceRoundWinner(killer.getPlayerGroup2());
         } else {
            var3 = this.instance.getGroupsInside().iterator();

            while(var3.hasNext()) {
               PlayerGroup pg = (PlayerGroup)var3.next();
               if (pg.getObjectId() != victim.getPlayerGroup2().getObjectId()) {
                  this.increaseWins(pg);
                  this.announceRoundWinner(pg);
                  break;
               }
            }
         }

         this.cancelBattleRoundTask();
         if (!this.finish()) {
            this.startPrepareRound();
         }

      }
   }

   private void increaseKills(Player killer, Player victim) {
      if (killer.isInGroup2() && victim.isInGroup2()) {
         if (!this.kills.containsKey(killer.getPlayerGroup2().getObjectId())) {
            this.kills.put(killer.getPlayerGroup2().getObjectId(), 0);
         }

         int oldKills = (Integer)this.kills.get(killer.getPlayerGroup2().getObjectId());
         int newKills = oldKills + 1;
         this.kills.put(killer.getPlayerGroup2().getObjectId(), newKills);
      }
   }

   private void resetKills() {
      this.kills.clear();
      Iterator<?> var1 = this.instance.getGroupsInside().iterator();

      while(var1.hasNext()) {
         PlayerGroup pg = (PlayerGroup)var1.next();
         this.kills.put(pg.getObjectId(), 0);
      }

   }

   private void increaseWins(PlayerGroup pg) {
      if (!this.winsCount.containsKey(pg.getObjectId())) {
         this.winsCount.put(pg.getObjectId(), 0);
      }

      int oldWins = (Integer)this.winsCount.get(pg.getObjectId());
      int newWins = oldWins + 1;
      this.winsCount.put(pg.getObjectId(), newWins);
      Iterator<?> var4 = pg.getOnlineMembers().iterator();

      while(var4.hasNext()) {
         Player member = (Player)var4.next();
         if (this.instance.getPlayer(member.getObjectId()) != null) {
            PacketSendUtility.broadcastPacketAndReceive(member, new SM_LEGION_UPDATE_TITLE(member.getPlayerGroup2().getObjectId(), 0, this.getLegionName(member), 0));
         }
      }

   }

   private int getWins(Player player) {
      if (!player.isInGroup2()) {
         return 0;
      } else {
         return !this.winsCount.containsKey(player.getPlayerGroup2().getObjectId()) ? 0 : (Integer)this.winsCount.get(player.getPlayerGroup2().getObjectId());
      }
   }

   @SuppressWarnings("unchecked")
private boolean finish() {
      if (this.isFinished.get()) {
         return true;
      } else if (this.instance.getGroupsInside().size() == 0) {
         this.isFinished.set(true);
         this.deadPlayers.clear();
         return true;
      } else {
         @SuppressWarnings("rawtypes")
		Iterator var3;
         Player p;
         Integer playerId;
         if (this.instance.getGroupsInside().size() == 1) {
            this.isFinished.set(true);
            this.deadPlayers.clear();
            PlayerGroup winner = (PlayerGroup)this.instance.getGroupsInside().get(0);
            boolean hasWins = this.winsCount.get(winner.getObjectId()) != null && (Integer)this.winsCount.get(winner.getObjectId()) > 0;
            if (!hasWins) {
               hasWins = this.kills.get(winner.getObjectId()) != null && (Integer)this.kills.get(winner.getObjectId()) > 0;
            }

            for(var3 = winner.getOnlineMembers().iterator(); var3.hasNext(); this.players.remove(p.getObjectId())) {
               p = (Player)var3.next();
               if (hasWins) {
                  this.rewardWinner(p);
               }
            }

            var3 = this.players.iterator();

            while(var3.hasNext()) {
               playerId = (Integer)var3.next();
               if (this.instance.getPlayer(playerId) == null) {
                  this.rewardLeaver(playerId);
               } else if (hasWins) {
                  this.rewardLooser(playerId);
               }
            }

            var3 = this.instance.getPlayersInside().iterator();

            while(var3.hasNext()) {
               p = (Player)var3.next();
               if (p.isInGroup2()) {
                  super.setGroupTypeIfNot(p.getPlayerGroup2(), TeamType.GROUP);
               }
            }

            return true;
         } else {
            if (this.instance.getGroupsInside().size() == 2) {
               Entry<Integer, Integer> pl1 = null;
               Entry<Integer, Integer> pl2 = null;
               var3 = this.winsCount.entrySet().iterator();

               while(var3.hasNext()) {
                  Entry<Integer, Integer> e = (Entry<Integer, Integer>)var3.next();
                  if (pl1 == null) {
                     pl1 = e;
                  } else if (pl2 == null) {
                     pl2 = e;
                  }
               }

               Iterator<?> var5;
               Player member;
               PlayerGroup pg;
               if ((Integer)pl1.getValue() - (Integer)pl2.getValue() >= 1 && this.currentRound >= 1) {
                  this.deadPlayers.clear();
                  var3 = this.instance.getGroupsInside().iterator();

                  while(true) {
                     do {
                        if (!var3.hasNext()) {
                           var3 = this.players.iterator();

                           while(var3.hasNext()) {
                              playerId = (Integer)var3.next();
                              this.rewardLooser(playerId);
                           }

                           var3 = this.instance.getPlayersInside().iterator();

                           while(var3.hasNext()) {
                              p = (Player)var3.next();
                              if (p.isInGroup2()) {
                                 super.setGroupTypeIfNot(p.getPlayerGroup2(), TeamType.GROUP);
                              }
                           }

                           this.isFinished.set(true);
                           return true;
                        }

                        pg = (PlayerGroup)var3.next();
                     } while(pg.getObjectId() != pl1.getKey());

                     var5 = pg.getOnlineMembers().iterator();

                     while(var5.hasNext()) {
                        member = (Player)var5.next();
                        this.rewardWinner(member);
                        this.players.remove(member.getObjectId());
                     }
                  }
               }

               if ((Integer)pl2.getValue() - (Integer)pl1.getValue() >= 1 && this.currentRound >= 1) {
                  this.deadPlayers.clear();
                  var3 = this.instance.getGroupsInside().iterator();

                  while(true) {
                     do {
                        if (!var3.hasNext()) {
                           var3 = this.players.iterator();

                           while(var3.hasNext()) {
                              playerId = (Integer)var3.next();
                              this.rewardLooser(playerId);
                           }

                           var3 = this.instance.getPlayersInside().iterator();

                           while(var3.hasNext()) {
                              p = (Player)var3.next();
                              if (p.isInGroup2()) {
                                 super.setGroupTypeIfNot(p.getPlayerGroup2(), TeamType.GROUP);
                              }
                           }

                           this.isFinished.set(true);
                           return true;
                        }

                        pg = (PlayerGroup)var3.next();
                     } while(pg.getObjectId() != pl2.getKey());

                     var5 = pg.getOnlineMembers().iterator();

                     while(var5.hasNext()) {
                        member = (Player)var5.next();
                        this.rewardWinner(member);
                        this.players.remove(member.getObjectId());
                     }
                  }
               }

               if ((Integer)pl2.getValue() - (Integer)pl1.getValue() == 0 && this.currentRound >= 1) {
                  this.deadPlayers.clear();
                  var3 = this.instance.getPlayersInside().iterator();

                  while(var3.hasNext()) {
                     p = (Player)var3.next();
                     this.rewardDraw(p);
                  }

                  this.isFinished.set(true);
                  return true;
               }
            }

            return false;
         }
      }
   }

   public void rewardWinner(Player player) {
      if (player != null) {
         log.info(player.getName() + " got group pvp win reward.");
         TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, new Object[]{"Победа! Хорошо сработали!", "Victory! Well done!"});
         BattlegroundRewardsService.getInstance().onReward(player, 16, ObjectStatus.WINNER);
         LadersService.getInstance().increaseRatingBgGroupPoint(player);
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
      if (player != null) {
         log.info(player.getName() + " got group pvp loose reward.");
         TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, new Object[]{"Поражение... Вы сражались как звери! Примерно как хомячки.", "Defeat ... you fought like beasts! Like hamsters."});
         BattlegroundRewardsService.getInstance().onReward(player, 16, ObjectStatus.LOOSER);
         LadersService.getInstance().descreaseRatingBgGroupPoint(player);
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

   protected void rewardLeaver(int playerId) {
   }

   public void rewardDraw(Player player) {
      log.info(player.getName() + " got group pvp draw reward.");
      TranslationService.getInstance().sendBrightYellowMessageOnCenter(player, new Object[]{"Ничья! Достойные противники, правда?", "Draw! A worthy opponent, right?"});
      BattlegroundRewardsService.getInstance().onReward(player, 16, ObjectStatus.DRAW);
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

   public boolean onRevive(Player player, int skillId) {
      if (this.deadPlayers.contains(player.getObjectId())) {
         TranslationService.getInstance().sendMessage(player, new Object[]{"Дождитесь завершения раунда", " You should wait until you'll be ressurected"});
         return true;
      } else {
         PlayerReviveService.revive(player, 100, 100, false, skillId);
         PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.RESURRECT), true);
         PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_REBIRTH_MASSAGE_ME);
         PacketSendUtility.sendPacket(player, new SM_STATS_INFO(player));
         PacketSendUtility.sendPacket(player, new SM_PLAYER_INFO(player, false));
         super.onTeleportEventTeam(player);
         player.getKnownList().doUpdate();
         return true;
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
         case 160001274:
         case 160002273:
         case 160002274:
         case 161000004:
         case 161001004:
         case 162002024:
         case 164000010:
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
                  } else {
                     return true;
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
      return this.isFinished.get() ? "Event FINISHED" : "Wins: " + this.getWins(player);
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

   public float getSkillUseCooldownRate(Player player, SkillTemplate template) {
      switch(template.getSkillId()) {
      case 2975:
      case 2976:
      case 2977:
      case 2978:
      case 2979:
      case 2980:
         return 2.5F;
      default:
         return 1.0F;
      }
   }

   public int getEffectDuration(Player player, Effect effect) {
      return effect.getSkillId() == 948 ? effect.getDuration() / 5 : effect.getDuration();
   }

   public boolean canLeaveGroup() {
      return true;
   }

   public boolean canInviteGroup(Player inviter, Player invited) {
      return true;
   }
}