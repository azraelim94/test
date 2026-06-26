/* Decompiler 79ms, total 293ms, lines 491 */
package org.lightning.digital.game.engines.events.services;

import com.aionemu.commons.utils.GenericValidator;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;
import org.lightning.digital.game.configs.main.GroupConfig;
import org.lightning.digital.game.engines.events.models.rating.EventRatingType;
import org.lightning.digital.game.engines.events.models.rating.RatingGroup;
import org.lightning.digital.game.engines.events.models.rating.RatingPlayer;
import org.lightning.digital.game.engines.events.models.rating.RatingType;
import org.lightning.digital.game.managers.LoggerManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.LoggerType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.group.PlayerGroupMember;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.world.WorldMapInstance;

public class PlayerEventRatingService {
   private Map<Integer, RatingPlayer> playerPoints = new HashMap();
   private Map<Integer, RatingGroup> groupPoints = new HashMap();
   private RatingType type;
   private EventRatingType eventType;
   private WorldMapInstance instance;
   private Future<?> ratingTask;

   public PlayerEventRatingService(RatingType type, EventRatingType eventType, WorldMapInstance instance) {
      this.type = type;
      this.eventType = eventType;
      this.instance = instance;
      LoggerManager.info("[PlayerEventRatingService]: Create new player rating event. RatingType: " + type + " RatingEventType: " + eventType, LoggerType.EVENT_SYSTEM);
      switch(eventType) {
      case PLAYER:
         this.startPlayerRatingTask();
         break;
      case GROUP:
         this.startGroupRatingTask();
      }

   }

   public void increasePoints(Player killer, Player target, boolean updateFullTeam) {
      switch(this.eventType) {
      case PLAYER:
         this.increasePlayerPoints(killer, target, updateFullTeam);
         break;
      case GROUP:
         if (!killer.isInGroup2()) {
            return;
         }

         this.increaseGroupPoints(killer, target);
      }

   }

   private void increasePlayerPoints(Player killer, Player target, boolean updateFullTeam) {
      if (killer.isInGroup2() && updateFullTeam) {
         Iterator var4 = killer.getPlayerGroup2().getOnlineMembers().iterator();

         while(var4.hasNext()) {
            Player member = (Player)var4.next();
            if (MathUtil.getDistance(killer, member) <= (double)GroupConfig.GROUP_MAX_DISTANCE) {
               if (!this.playerPoints.containsKey(member.getObjectId())) {
                  this.playerPoints.put(member.getObjectId(), new RatingPlayer(member));
               }

               switch(this.type) {
               case ABYSS:
                  if (member.getCurrentGroup().isLeader(member)) {
                     this.sendPlayerPointsForAbyss(member.getObjectId(), target, true);
                  } else {
                     this.sendPlayerPointsForAbyss(member.getObjectId(), target, false);
                  }
                  break;
               case PLAYER_CLASS:
                  if (member.getCurrentGroup().isLeader(member)) {
                     this.sendPlayerPointsForPlayerClass(member.getObjectId(), target, true);
                  } else {
                     this.sendPlayerPointsForPlayerClass(member.getObjectId(), target, true);
                  }
               }
            }
         }
      } else {
         if (!this.playerPoints.containsKey(killer.getObjectId())) {
            this.playerPoints.put(killer.getObjectId(), new RatingPlayer(killer));
         }

         switch(this.type) {
         case ABYSS:
            this.sendPlayerPointsForAbyss(killer.getObjectId(), target, false);
            break;
         case PLAYER_CLASS:
            this.sendPlayerPointsForPlayerClass(killer.getObjectId(), target, false);
         }
      }

   }

   private void increaseGroupPoints(Player killer, Player target) {
      int objectId = ((PlayerGroupMember)killer.getPlayerGroup2().getLeader()).getObject().getObjectId();
      Player leader = ((PlayerGroupMember)killer.getPlayerGroup2().getLeader()).getObject();
      if (!this.groupPoints.containsKey(objectId)) {
         this.groupPoints.put(objectId, new RatingGroup(leader));
      }

      switch(this.type) {
      case ABYSS:
         this.sendGroupPointsForAbyss(objectId, target);
         break;
      case PLAYER_CLASS:
         this.sendGroupPointsForPlayerClass(objectId, target);
      }

   }

   private void sendPlayerPointsForAbyss(int objectId, Player target, boolean isLeader) {
      switch(target.getAbyssRank().getRank()) {
      case GRADE9_SOLDIER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 20 : 10);
         break;
      case GRADE8_SOLDIER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 30 : 20);
         break;
      case GRADE7_SOLDIER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 40 : 30);
         break;
      case GRADE6_SOLDIER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 50 : 40);
         break;
      case GRADE5_SOLDIER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 60 : 50);
         break;
      case GRADE4_SOLDIER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 70 : 60);
         break;
      case GRADE3_SOLDIER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 80 : 70);
         break;
      case GRADE2_SOLDIER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 90 : 80);
         break;
      case GRADE1_SOLDIER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 100 : 90);
         break;
      case STAR1_OFFICER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 110 : 100);
         break;
      case STAR2_OFFICER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 120 : 110);
         break;
      case STAR3_OFFICER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 130 : 120);
         break;
      case STAR4_OFFICER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 140 : 130);
         break;
      case STAR5_OFFICER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 150 : 140);
         break;
      case GENERAL:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 160 : 150);
         break;
      case GREAT_GENERAL:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 170 : 160);
         break;
      case COMMANDER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 180 : 170);
         break;
      case SUPREME_COMMANDER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 190 : 180);
      }

   }

   private void sendGroupPointsForAbyss(int leaderObjectId, Player target) {
      switch(target.getAbyssRank().getRank()) {
      case GRADE9_SOLDIER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(10);
         break;
      case GRADE8_SOLDIER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(20);
         break;
      case GRADE7_SOLDIER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(30);
         break;
      case GRADE6_SOLDIER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(40);
         break;
      case GRADE5_SOLDIER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(50);
         break;
      case GRADE4_SOLDIER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(60);
         break;
      case GRADE3_SOLDIER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(70);
         break;
      case GRADE2_SOLDIER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(80);
         break;
      case GRADE1_SOLDIER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(90);
         break;
      case STAR1_OFFICER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(100);
         break;
      case STAR2_OFFICER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(110);
         break;
      case STAR3_OFFICER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(120);
         break;
      case STAR4_OFFICER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(130);
         break;
      case STAR5_OFFICER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(140);
         break;
      case GENERAL:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(150);
         break;
      case GREAT_GENERAL:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(160);
         break;
      case COMMANDER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(170);
         break;
      case SUPREME_COMMANDER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(180);
      }

   }

   private void sendPlayerPointsForPlayerClass(int objectId, Player target, boolean isLeader) {
      switch(target.getPlayerClass()) {
      case TEMPLAR:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 210 : 200);
         break;
      case ASSASSIN:
      case BARD:
      case SORCERER:
      case GUNNER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 110 : 100);
         break;
      case SPIRIT_MASTER:
      case RANGER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 90 : 80);
         break;
      case CHANTER:
      case CLERIC:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 150 : 140);
         break;
      case GLADIATOR:
      case RIDER:
         ((RatingPlayer)this.playerPoints.get(objectId)).increasePoints(isLeader ? 190 : 180);
      }

   }

   private void sendGroupPointsForPlayerClass(int leaderObjectId, Player target) {
      switch(target.getPlayerClass()) {
      case TEMPLAR:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(200);
         break;
      case ASSASSIN:
      case BARD:
      case SORCERER:
      case GUNNER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(80);
         break;
      case SPIRIT_MASTER:
      case RANGER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(80);
         break;
      case CHANTER:
      case CLERIC:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(140);
         break;
      case GLADIATOR:
      case RIDER:
         ((RatingGroup)this.groupPoints.get(leaderObjectId)).increasePoints(180);
      }

   }

   private void startPlayerRatingTask() {
      this.ratingTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
         List<Integer> topPlayers = this.getTopPlayers();
         StringBuilder tmp = new StringBuilder();
         StringBuilder top5 = new StringBuilder();

         int i;
         for(i = 0; i < topPlayers.size(); ++i) {
            if (i < 5) {
               RatingPlayer rg = this.getPlayer((Integer)topPlayers.get(i));
               top5.append(Color.getColoredText(i + 1 + ". ", Color.GYAN)).append(rg.getName()).append(" ").append(rg.getPoints()).append(" очков рейтинга.\n");
            }
         }

         for(i = 0; i < topPlayers.size(); ++i) {
            Player player = this.getInstance().getPlayer((Integer)topPlayers.get(i));
            if (player != null) {
               tmp.append(player.getName()).append(" место в рейтинге:").append(Color.getColoredText(" " + (i + 1), Color.GYAN)).append("\n");
               tmp.append(player.getName()).append(" очки в локации:").append(Color.getColoredText(" " + this.getPlayerPoints((Integer)topPlayers.get(i)), Color.GYAN)).append("\n");
               TranslationService.getInstance().sendMessage(player, new Object[]{tmp.toString()});
               TranslationService.getInstance().sendMessage(player, new Object[]{top5.toString()});
            }
         }

      }, 120000L, 120000L);
   }

   private void startGroupRatingTask() {
      this.ratingTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
         List<Integer> topGroups = this.getTopGroups();
         StringBuilder tmp = new StringBuilder();
         StringBuilder top5 = new StringBuilder();

         int i;
         RatingGroup rg2;
         for(i = 0; i < topGroups.size(); ++i) {
            if (i < 5) {
               rg2 = this.getGroup((Integer)topGroups.get(i));
               top5.append(Color.getColoredText(i + 1 + ". Группа ", Color.GYAN)).append(rg2.getName()).append(" ").append(rg2.getPoints()).append(" очков рейтинга.\n");
            }
         }

         for(i = 0; i < topGroups.size(); ++i) {
            rg2 = (RatingGroup)this.getGroupPoints().get(topGroups.get(i));
            if (rg2.getLeader().getPlayerGroup2() != null) {
               Iterator var6 = rg2.getGroup().getMembers().iterator();

               while(var6.hasNext()) {
                  Player member = (Player)var6.next();
                  tmp.append("Место вашей группы в рейтинге:").append(Color.getColoredText(" " + (i + 1), Color.GYAN)).append("\n");
                  tmp.append("Очки вашей группы в локации:").append(Color.getColoredText(" " + this.getGroupPoints((Integer)topGroups.get(i)), Color.GYAN)).append("\n");
                  TranslationService.getInstance().sendMessage(member, new Object[]{tmp.toString()});
                  TranslationService.getInstance().sendMessage(member, new Object[]{top5.toString()});
               }
            }
         }

      }, 120000L, 120000L);
   }

	public Map<Integer, Long> getOrderedPlayerCounterMap(Map<Integer, RatingPlayer> map) {
		if (GenericValidator.isBlankOrNull(map)) {
			return Collections.emptyMap();
		}

		LinkedList<Map.Entry<Integer, RatingPlayer>> tempList = Lists.newLinkedList(map.entrySet());
		Collections.sort(tempList, new Comparator<Map.Entry<Integer, RatingPlayer>>() {
			@Override
			public int compare(Map.Entry<Integer, RatingPlayer> o1, Map.Entry<Integer, RatingPlayer> o2) {
				return new Long(o2.getValue().getPoints().get()).compareTo(o1.getValue().getPoints().get());
			}
		});

		Map<Integer, Long> result = Maps.newLinkedHashMap();
		for (Map.Entry<Integer, RatingPlayer> entry : tempList) {
			if (entry.getValue().getPoints().get() > 0) {
				result.put(entry.getKey(), entry.getValue().getPoints().get());
			}
		}
		return result;
	}
	
	public Map<Integer, Long> getOrderedGroupCounterMap(Map<Integer, RatingGroup> map) {
		if (GenericValidator.isBlankOrNull(map)) {
			return Collections.emptyMap();
		}

		LinkedList<Map.Entry<Integer, RatingGroup>> tempList = Lists.newLinkedList(map.entrySet());
		Collections.sort(tempList, new Comparator<Map.Entry<Integer, RatingGroup>>() {
			@Override
			public int compare(Map.Entry<Integer, RatingGroup> o1, Map.Entry<Integer, RatingGroup> o2) {
				return new Long(o2.getValue().getPoints().get()).compareTo(o1.getValue().getPoints().get());
			}
		});

		Map<Integer, Long> result = Maps.newLinkedHashMap();
		for (Map.Entry<Integer, RatingGroup> entry : tempList) {
			if (entry.getValue().getPoints().get() > 0) {
				result.put(entry.getKey(), entry.getValue().getPoints().get());
			}
		}
		return result;
	}

   public Map<Integer, Long> getPlayerTop() {
      return Maps.newHashMap(this.getOrderedPlayerCounterMap(this.playerPoints));
   }

   public Map<Integer, Long> getGroupTop() {
      return Maps.newHashMap(this.getOrderedGroupCounterMap(this.groupPoints));
   }

   public List<Integer> getPlayerTop(int playersNumber) {
      ArrayList<Integer> players = Lists.newArrayList(this.getOrderedPlayerCounterMap(this.playerPoints).keySet());
      return (List)(players.size() >= playersNumber ? players.subList(0, playersNumber) : players);
   }

   public List<Integer> getGroupTop(int groupNumber) {
      ArrayList<Integer> groups = Lists.newArrayList(this.getOrderedGroupCounterMap(this.groupPoints).keySet());
      return (List)(groups.size() >= groupNumber ? groups.subList(0, groupNumber) : groups);
   }

   public List<Integer> getTopPlayers() {
      return Lists.newArrayList(this.getOrderedPlayerCounterMap(this.playerPoints).keySet());
   }

   public List<Integer> getTopGroups() {
      return Lists.newArrayList(this.getOrderedGroupCounterMap(this.groupPoints).keySet());
   }

   public int getPlayerPoints(int playerId) {
      return (int)((RatingPlayer)this.playerPoints.get(playerId)).getPoints().get();
   }

   public int getGroupPoints(int groupId) {
      return (int)((RatingGroup)this.groupPoints.get(groupId)).getPoints().get();
   }

   public Map<Integer, RatingPlayer> getPlayerPoints() {
      return this.playerPoints;
   }

   public Map<Integer, RatingGroup> getGroupPoints() {
      return this.groupPoints;
   }

   public RatingPlayer getPlayer(int objectId) {
      return (RatingPlayer)this.playerPoints.get(objectId);
   }

   public RatingGroup getGroup(int groupObjectId) {
      return (RatingGroup)this.groupPoints.get(groupObjectId);
   }

   public EventRatingType getEventType() {
      return this.eventType;
   }

   public WorldMapInstance getInstance() {
      return this.instance;
   }

   public void clear() {
      this.playerPoints.clear();
      this.groupPoints.clear();
   }

   public void onDestroy() {
      if (this.ratingTask != null && this.ratingTask.isDone()) {
         this.ratingTask.cancel(true);
         this.ratingTask = null;
      }

   }
}