package org.lightning.digital.game.handlers.events;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Future;
import org.lightning.digital.game.configs.main.RewardsConfig;
import org.lightning.digital.game.engines.events.handler.GeneralEventHandler;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Schedule;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.team2.group.PlayerGroupMember;
import org.lightning.digital.game.services.custom.LadersService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.world.WorldMapInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PeriodicRewardEndEventService {
   protected static final Logger log = LoggerFactory.getLogger(PeriodicRewardEndEventService.class);
   private WorldMapInstance instance;
   private CustomEvent eventTemplate;
   private long secondDuration;
   private GeneralEventHandler event;
   private Future<?> rewardTask;
   private String eventName;
   private int rewardsCount;
   private int currentRewardsCount;

   public PeriodicRewardEndEventService(WorldMapInstance instance, CustomEvent eventTemplate, GeneralEventHandler event, String eventName, int rewardsCount) {
      this.instance = instance;
      this.eventTemplate = eventTemplate;
      this.event = event;
      this.eventName = eventName;
      this.rewardsCount = rewardsCount;
      this.currentRewardsCount = 0;
      this.secondDuration = (long)((((Schedule)this.getEventTemplate().getSchedule().get(0)).getDuration() * 60 - 30) / rewardsCount);
      this.rewardTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
         this.doReward();
      }, this.secondDuration * 1000L, this.secondDuration * 1000L);
   }

   public void canRewardTask() {
      if (this.rewardTask != null) {
         this.rewardTask.cancel(true);
         this.rewardTask = null;
      }

   }

   private void doReward() {
      log.info(this.getEventName() + " event started players rewardin");
      if (this.getEventName() == "OW") {
         this.openWorldReward();
      } else if (this.getEventName() == "FFA") {
         this.ffaReward();
      } else if (this.getEventName() == "RVR") {
         this.RvrReward();
      } else if (this.getEventName() == "MIX_FIGHT") {
         this.mixFightReward();
      } else if (this.getEventName() == "MIX_NIGHT") {
          this.mixNightReward();
      } else if (this.getEventName() == "FFA_NIGHT") {
          this.ffaNightReward();
      } 
      

      this.getEvent().getRatingPoints().clear();
      ++this.currentRewardsCount;
      Player p;
      if (this.currentRewardsCount == this.rewardsCount) {
         for(Iterator<?> var1 = this.getInstance().getPlayersInside().iterator(); var1.hasNext(); TeleportService2.teleportFromEvent(p)) {
            p = (Player)var1.next();
            if (p.getLifeStats().isAlreadyDead()) {
               this.getEvent().onRevive(p, 0);
            }
         }
      }

   }

   private void openWorldReward() {
      List<Integer> sortedPlayerPoints = this.getEvent().getRatingPoints().getTopPlayers();
      if (sortedPlayerPoints.size() >= 1) {
         int i = 1;
         Iterator<Integer> var3 = sortedPlayerPoints.iterator();

         while(true) {
            Player player;
            do {
               if (!var3.hasNext()) {
                  return;
               }

               Integer pid = (Integer)var3.next();
               player = this.getInstance().getPlayer(pid);
            } while(player == null);

            log.info(this.getEventName() + " reward player " + player.getName() + " for " + i + " top.");
            if (i == 1) {
                ItemService.addItem(player, 186000143, (long)getCount(player, 160));
                ItemService.addItem(player, 186000177, (long)getCount(player, 80));
                ItemService.addItem(player, 188059221, (long)getCount(player, 1));
                AbyssPointsService.getInstance().increase(player, getCount(player, 160000));
                GloryPointsService.getInstance().increase(player, getCount(player, 160));
                LadersService.getInstance().increasesetRatingOwPoint(player, 5);
             } else if (i == 2) {
                 ItemService.addItem(player, 186000143, (long)getCount(player, 150));
                 ItemService.addItem(player, 186000177, (long)getCount(player, 75));
                 ItemService.addItem(player, 188059220, (long)getCount(player, 1));
                 AbyssPointsService.getInstance().increase(player, getCount(player, 150000));
                 GloryPointsService.getInstance().increase(player, getCount(player, 150));
                 LadersService.getInstance().increasesetRatingOwPoint(player, 4);
             } else if (i == 3) {
                 ItemService.addItem(player, 186000143, (long)getCount(player, 140));
                 ItemService.addItem(player, 186000177, (long)getCount(player, 70));
                 ItemService.addItem(player, 188059220, (long)getCount(player, 1));
                 AbyssPointsService.getInstance().increase(player, getCount(player, 140000));
                 GloryPointsService.getInstance().increase(player, getCount(player, 140));
                 LadersService.getInstance().increasesetRatingOwPoint(player, 3);
             } else if (i == 4) {
                 ItemService.addItem(player, 186000143, (long)getCount(player, 130));
                 ItemService.addItem(player, 186000177, (long)getCount(player, 65));
                 ItemService.addItem(player, 188059220, (long)getCount(player, 1));
                 AbyssPointsService.getInstance().increase(player, getCount(player, 130000));
                 GloryPointsService.getInstance().increase(player, getCount(player, 130));
                 LadersService.getInstance().increasesetRatingOwPoint(player, 2);
             } else if (i == 5) {
                 ItemService.addItem(player, 186000143, (long)getCount(player, 120));
                 ItemService.addItem(player, 186000177, (long)getCount(player, 60));
                 ItemService.addItem(player, 188059220, (long)getCount(player, 1));
                 AbyssPointsService.getInstance().increase(player, getCount(player, 120000));
                 GloryPointsService.getInstance().increase(player, getCount(player, 120));
                 LadersService.getInstance().increasesetRatingOwPoint(player, 1);
             } else if (i > 5 && i <= 10) {
                 ItemService.addItem(player, 186000143, (long)getCount(player, 100));
                 ItemService.addItem(player, 186000177, (long)getCount(player, 50));
                 ItemService.addItem(player, 188059219, (long)getCount(player, 1));
                 AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
                 GloryPointsService.getInstance().increase(player, getCount(player, 100));
            } else if (i > 10 && i <= 25) {
                ItemService.addItem(player, 186000143, (long)getCount(player, 80));
                ItemService.addItem(player, 186000177, (long)getCount(player, 40));
                ItemService.addItem(player, 188059218, (long)getCount(player, 1));
                AbyssPointsService.getInstance().increase(player, getCount(player, 80000));
                GloryPointsService.getInstance().increase(player, getCount(player, 80));
             } else if (i > 25 && i <= 100) {
                 ItemService.addItem(player, 186000143, (long)getCount(player, 50));
                 ItemService.addItem(player, 186000177, (long)getCount(player, 50));
                 ItemService.addItem(player, 188059217, (long)getCount(player, 1));
                 AbyssPointsService.getInstance().increase(player, getCount(player, 50000));
                 GloryPointsService.getInstance().increase(player, getCount(player, 50));
             }

            String[] args = new String[]{Integer.toString(i), this.getEventName()};
            TranslationService.getInstance().sendFormtTranslationMessage(player, 100019, 2, args);
            ++i;
         }
      }
   }

   private void ffaReward() {
      List<Integer> sortedPlayerPoints = this.getEvent().getRatingPoints().getTopPlayers();
      int i = 1;
      Iterator<Integer> var3 = sortedPlayerPoints.iterator();

      while(true) {
         Player player;
         do {
            if (!var3.hasNext()) {
               return;
            }

            Integer pid = (Integer)var3.next();
            player = this.getInstance().getPlayer(pid);
         } while(player == null);

         log.info(this.getEventName() + " reward player " + player.getName() + " for " + i + " top.");
         if (i == 1) {
             ItemService.addItem(player, 186000143, (long)getCount(player, 160));
             ItemService.addItem(player, 186000177, (long)getCount(player, 80));
             ItemService.addItem(player, 188059221, (long)getCount(player, 1));
             AbyssPointsService.getInstance().increase(player, getCount(player, 160000));
             GloryPointsService.getInstance().increase(player, getCount(player, 160));
             LadersService.getInstance().increaseRatingFfaPoint(player, 5);
          } else if (i == 2) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 150));
              ItemService.addItem(player, 186000177, (long)getCount(player, 75));
              ItemService.addItem(player, 188059220, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 150000));
              GloryPointsService.getInstance().increase(player, getCount(player, 150));
              LadersService.getInstance().increaseRatingFfaPoint(player, 4);
          } else if (i == 3) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 140));
              ItemService.addItem(player, 186000177, (long)getCount(player, 70));
              ItemService.addItem(player, 188059220, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 140000));
              GloryPointsService.getInstance().increase(player, getCount(player, 140));
              LadersService.getInstance().increaseRatingFfaPoint(player, 3);
          } else if (i == 4) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 130));
              ItemService.addItem(player, 186000177, (long)getCount(player, 65));
              ItemService.addItem(player, 188059220, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 130000));
              GloryPointsService.getInstance().increase(player, getCount(player, 130));
              LadersService.getInstance().increaseRatingFfaPoint(player, 2);
          } else if (i == 5) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 120));
              ItemService.addItem(player, 186000177, (long)getCount(player, 60));
              ItemService.addItem(player, 188059220, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 120000));
              GloryPointsService.getInstance().increase(player, getCount(player, 120));
              LadersService.getInstance().increaseRatingFfaPoint(player, 1);
          } else if (i > 5 && i <= 10) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 100));
              ItemService.addItem(player, 186000177, (long)getCount(player, 50));
              ItemService.addItem(player, 188059219, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
              GloryPointsService.getInstance().increase(player, getCount(player, 100));
         } else if (i > 10 && i <= 25) {
             ItemService.addItem(player, 186000143, (long)getCount(player, 80));
             ItemService.addItem(player, 186000177, (long)getCount(player, 40));
             ItemService.addItem(player, 188059218, (long)getCount(player, 1));
             AbyssPointsService.getInstance().increase(player, getCount(player, 80000));
             GloryPointsService.getInstance().increase(player, getCount(player, 80));
          } else if (i > 25 && i <= 100) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 50));
              ItemService.addItem(player, 186000177, (long)getCount(player, 25));
              ItemService.addItem(player, 188059217, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 50000));
              GloryPointsService.getInstance().increase(player, getCount(player, 50));
          }

         String[] args = new String[]{Integer.toString(i), this.getEventName()};
         TranslationService.getInstance().sendFormtTranslationMessage(player, 100019, 2, args);
         ++i;
      }
   }
   
   private void ffaNightReward() {
	      List<Integer> sortedPlayerPoints = this.getEvent().getRatingPoints().getTopPlayers();
	      int i = 1;
	      Iterator<Integer> var3 = sortedPlayerPoints.iterator();

	      while(true) {
	         Player player;
	         do {
	            if (!var3.hasNext()) {
	               return;
	            }

	            Integer pid = (Integer)var3.next();
	            player = this.getInstance().getPlayer(pid);
	         } while(player == null);

	         log.info(this.getEventName() + " reward player " + player.getName() + " for " + i + " top.");
	         if (i == 1) {
	             ItemService.addItem(player, 186000143, (long)getCount(player, 160));
	             ItemService.addItem(player, 186000177, (long)getCount(player, 80));
	        	 ItemService.addItem(player, 188059220, (long)getCount(player, 1));
	             AbyssPointsService.getInstance().increase(player, getCount(player, 160000));
	             GloryPointsService.getInstance().increase(player, getCount(player, 160));
	          } else if (i == 2) {
		             ItemService.addItem(player, 186000143, (long)getCount(player, 150));
		             ItemService.addItem(player, 186000177, (long)getCount(player, 75));
		        	 ItemService.addItem(player, 188059220, (long)getCount(player, 1));
		             AbyssPointsService.getInstance().increase(player, getCount(player, 150000));
		             GloryPointsService.getInstance().increase(player, getCount(player, 150));
	          } else if (i == 3) {
		             ItemService.addItem(player, 186000143, (long)getCount(player, 140));
		             ItemService.addItem(player, 186000177, (long)getCount(player, 70));
		        	 ItemService.addItem(player, 188059220, (long)getCount(player, 1));
		             AbyssPointsService.getInstance().increase(player, getCount(player, 140000));
		             GloryPointsService.getInstance().increase(player, getCount(player, 140));
	          } else if (i > 3 && i <= 10) {
		             ItemService.addItem(player, 186000143, (long)getCount(player, 100));
		             ItemService.addItem(player, 186000177, (long)getCount(player, 50));
		        	 ItemService.addItem(player, 188059219, (long)getCount(player, 1));
		             AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
		             GloryPointsService.getInstance().increase(player, getCount(player, 100));
	         } else if (i > 10 && i <= 100) {
	             	 ItemService.addItem(player, 186000143, (long)getCount(player, 50));
	             	 ItemService.addItem(player, 186000177, (long)getCount(player, 25));
	             	 ItemService.addItem(player, 188059217, (long)getCount(player, 1));
	             	 AbyssPointsService.getInstance().increase(player, getCount(player, 50000));
	             	 GloryPointsService.getInstance().increase(player, getCount(player, 50));
	          }

	         String[] args = new String[]{Integer.toString(i), this.getEventName()};
	         TranslationService.getInstance().sendFormtTranslationMessage(player, 100019, 2, args);
	         ++i;
	      }
	   }

   private void RvrReward() {
      List<Integer> sortedPlayerPoints = this.getEvent().getRatingPoints().getTopPlayers();
      int i = 1;
      Iterator<Integer> var3 = sortedPlayerPoints.iterator();

      while(true) {
         Player player;
         do {
            if (!var3.hasNext()) {
               return;
            }

            Integer pid = (Integer)var3.next();
            player = this.getInstance().getPlayer(pid);
         } while(player == null);

         log.info(this.getEventName() + " reward player " + player.getName() + " for " + i + " top.");
         if (i == 1) {
             ItemService.addItem(player, 186000143, (long)getCount(player, 160));
             ItemService.addItem(player, 186000177, (long)getCount(player, 80));
             ItemService.addItem(player, 188059221, (long)getCount(player, 1));
             AbyssPointsService.getInstance().increase(player, getCount(player, 160000));
             GloryPointsService.getInstance().increase(player, getCount(player, 160));
             LadersService.getInstance().increasesetRatingOwPoint(player, 5);
          } else if (i == 2) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 150));
              ItemService.addItem(player, 186000177, (long)getCount(player, 75));
              ItemService.addItem(player, 188059220, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 150000));
              GloryPointsService.getInstance().increase(player, getCount(player, 150));
              LadersService.getInstance().increasesetRatingOwPoint(player, 4);
          } else if (i == 3) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 140));
              ItemService.addItem(player, 186000177, (long)getCount(player, 70));
              ItemService.addItem(player, 188059220, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 140000));
              GloryPointsService.getInstance().increase(player, getCount(player, 140));
              LadersService.getInstance().increasesetRatingOwPoint(player, 3);
          } else if (i == 4) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 130));
              ItemService.addItem(player, 186000177, (long)getCount(player, 65));
              ItemService.addItem(player, 188059220, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 130000));
              GloryPointsService.getInstance().increase(player, getCount(player, 130));
              LadersService.getInstance().increasesetRatingOwPoint(player, 2);
          } else if (i == 5) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 120));
              ItemService.addItem(player, 186000177, (long)getCount(player, 60));
              ItemService.addItem(player, 188059220, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 120000));
              GloryPointsService.getInstance().increase(player, getCount(player, 120));
              LadersService.getInstance().increasesetRatingOwPoint(player, 1);
          } else if (i > 5 && i <= 10) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 100));
              ItemService.addItem(player, 186000177, (long)getCount(player, 50));
              ItemService.addItem(player, 188059219, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 100000));
              GloryPointsService.getInstance().increase(player, getCount(player, 100));
         } else if (i > 10 && i <= 25) {
             ItemService.addItem(player, 186000143, (long)getCount(player, 80));
             ItemService.addItem(player, 186000177, (long)getCount(player, 40));
             ItemService.addItem(player, 188059218, (long)getCount(player, 1));
             AbyssPointsService.getInstance().increase(player, getCount(player, 80000));
             GloryPointsService.getInstance().increase(player, getCount(player, 80));
          } else if (i > 25 && i <= 100) {
              ItemService.addItem(player, 186000143, (long)getCount(player, 50));
              ItemService.addItem(player, 186000177, (long)getCount(player, 25));
              ItemService.addItem(player, 188059217, (long)getCount(player, 1));
              AbyssPointsService.getInstance().increase(player, getCount(player, 50000));
              GloryPointsService.getInstance().increase(player, getCount(player, 50));
          }

         String[] args = new String[]{Integer.toString(i), this.getEventName()};
         TranslationService.getInstance().sendFormtTranslationMessage(player, 100019, 2, args);
         ++i;
      }
   }

   private void mixFightReward() {
      List<Integer> sortedGroupPoints = this.getEvent().getRatingPoints().getTopGroups();
      int i = 1;
      Iterator<Integer> var3 = sortedGroupPoints.iterator();

      while(true) {
         PlayerGroup pg;
         do {
            if (!var3.hasNext()) {
               return;
            }

            int pgId = (Integer)var3.next();
            pg = this.getInstance().getPlayer(pgId).getPlayerGroup2();
         } while(pg == null);

         log.info(this.getEventName() + " reward player, Leader: " + ((PlayerGroupMember)pg.getLeader()).getName() + " for " + i + " top.");
         Iterator<?> var6 = pg.getOnlineMembers().iterator();

         while(var6.hasNext()) {
            Player member = (Player)var6.next();
            if (i == 1) {
               ItemService.addItem(member, 186000143, (long)getCount(member, 220));
               ItemService.addItem(member, 186000177, (long)getCount(member, 110));
               ItemService.addItem(member, 188059221, (long)getCount(member, 1));
               AbyssPointsService.getInstance().increase(member, getCount(member, 220000));
               GloryPointsService.getInstance().increase(member, getCount(member, 220));
               LadersService.getInstance().increaseRatingMixPoint(member, 5);
            } else if (i == 2) {
                ItemService.addItem(member, 186000143, (long)getCount(member, 200));
                ItemService.addItem(member, 186000177, (long)getCount(member, 100));
                ItemService.addItem(member, 188059221, (long)getCount(member, 1));
                AbyssPointsService.getInstance().increase(member, getCount(member, 200000));
                GloryPointsService.getInstance().increase(member, getCount(member, 200));
                LadersService.getInstance().increaseRatingMixPoint(member, 4);
            } else if (i == 3) {
                ItemService.addItem(member, 186000143, (long)getCount(member, 180));
                ItemService.addItem(member, 186000177, (long)getCount(member, 90));
                ItemService.addItem(member, 188059221, (long)getCount(member, 1));
                AbyssPointsService.getInstance().increase(member, getCount(member, 180000));
                GloryPointsService.getInstance().increase(member, getCount(member, 180));
                LadersService.getInstance().increaseRatingMixPoint(member, 3);
            } else if (i == 4) {
                ItemService.addItem(member, 186000143, (long)getCount(member, 160));
                ItemService.addItem(member, 186000177, (long)getCount(member, 80));
                ItemService.addItem(member, 188059220, (long)getCount(member, 1));
                AbyssPointsService.getInstance().increase(member, getCount(member, 160000));
                GloryPointsService.getInstance().increase(member, getCount(member, 160));
                LadersService.getInstance().increaseRatingMixPoint(member, 2);
            } else if (i == 5) {
                ItemService.addItem(member, 186000143, (long)getCount(member, 140));
                ItemService.addItem(member, 186000177, (long)getCount(member, 70));
                ItemService.addItem(member, 188059220, (long)getCount(member, 1));
                AbyssPointsService.getInstance().increase(member, getCount(member, 140000));
                GloryPointsService.getInstance().increase(member, getCount(member, 140));
                LadersService.getInstance().increaseRatingMixPoint(member, 1);
            } else if (i > 5 && i <= 10) {
                ItemService.addItem(member, 186000143, (long)getCount(member, 120));
                ItemService.addItem(member, 186000177, (long)getCount(member, 60));
                ItemService.addItem(member, 188059219, (long)getCount(member, 1));
                AbyssPointsService.getInstance().increase(member, getCount(member, 120000));
                GloryPointsService.getInstance().increase(member, getCount(member, 120));
            } else if (i > 10 && i <= 100) {
                ItemService.addItem(member, 186000143, (long)getCount(member, 50));
                ItemService.addItem(member, 186000177, (long)getCount(member, 25));
                ItemService.addItem(member, 188059217, (long)getCount(member, 1));
                AbyssPointsService.getInstance().increase(member, getCount(member, 50000));
                GloryPointsService.getInstance().increase(member, getCount(member, 50));
            }

            String[] args = new String[]{Integer.toString(i), this.getEventName()};
            TranslationService.getInstance().sendFormtTranslationMessage(member, 100019, 2, args);
         }

         ++i;
      }
   }
   
   private void mixNightReward() {
	      List<Integer> sortedGroupPoints = this.getEvent().getRatingPoints().getTopGroups();
	      int i = 1;
	      Iterator<Integer> var3 = sortedGroupPoints.iterator();

	      while(true) {
	         PlayerGroup pg;
	         do {
	            if (!var3.hasNext()) {
	               return;
	            }

	            int pgId = (Integer)var3.next();
	            pg = this.getInstance().getPlayer(pgId).getPlayerGroup2();
	         } while(pg == null);

	         log.info(this.getEventName() + " reward player, Leader: " + ((PlayerGroupMember)pg.getLeader()).getName() + " for " + i + " top.");
	         Iterator<?> var6 = pg.getOnlineMembers().iterator();

	         while(var6.hasNext()) {
	            Player member = (Player)var6.next();
	            if (i == 1) {
	               ItemService.addItem(member, 186000143, (long)getCount(member, 200));
	               ItemService.addItem(member, 186000177, (long)getCount(member, 100));
	               ItemService.addItem(member, 188059220, (long)getCount(member, 1));
	               AbyssPointsService.getInstance().increase(member, getCount(member, 200000));
	               GloryPointsService.getInstance().increase(member, getCount(member, 200));
	            } else if (i == 2) {
	                ItemService.addItem(member, 186000143, (long)getCount(member, 180));
	                ItemService.addItem(member, 186000177, (long)getCount(member, 90));
	                ItemService.addItem(member, 188059220, (long)getCount(member, 1));
	                AbyssPointsService.getInstance().increase(member, getCount(member, 180000));
	                GloryPointsService.getInstance().increase(member, getCount(member, 180));
	            } else if (i == 3) {
	                ItemService.addItem(member, 186000143, (long)getCount(member, 150));
	                ItemService.addItem(member, 186000177, (long)getCount(member, 75));
	                ItemService.addItem(member, 188059220, (long)getCount(member, 1));
	                AbyssPointsService.getInstance().increase(member, getCount(member, 150000));
	                GloryPointsService.getInstance().increase(member, getCount(member, 150));
	            } else if (i > 3 && i <= 10) {
	                ItemService.addItem(member, 186000143, (long)getCount(member, 100));
	                ItemService.addItem(member, 186000177, (long)getCount(member, 50));
	                ItemService.addItem(member, 188059219, (long)getCount(member, 1));
	                AbyssPointsService.getInstance().increase(member, getCount(member, 100000));
	                GloryPointsService.getInstance().increase(member, getCount(member, 100));
	            } else if (i > 10 && i <= 100) {
	                ItemService.addItem(member, 186000143, (long)getCount(member, 50));
	                ItemService.addItem(member, 186000177, (long)getCount(member, 25));
	                ItemService.addItem(member, 188059217, (long)getCount(member, 1));
	                AbyssPointsService.getInstance().increase(member, getCount(member, 50000));
	                GloryPointsService.getInstance().increase(member, getCount(member, 25));
	            }

	            String[] args = new String[]{Integer.toString(i), this.getEventName()};
	            TranslationService.getInstance().sendFormtTranslationMessage(member, 100019, 2, args);
	         }

	         ++i;
	      }
	   }


   public WorldMapInstance getInstance() {
      return this.instance;
   }

   public CustomEvent getEventTemplate() {
      return this.eventTemplate;
   }

   public Future<?> getRewardTask() {
      return this.rewardTask;
   }

   public GeneralEventHandler getEvent() {
      return this.event;
   }

   public long getSecondDuration() {
      return this.secondDuration;
   }

   public String getEventName() {
      return this.eventName;
   }

   private static int getCount(Player player, int base) {
      if (player.isPremium()) {
         return RewardsConfig.ENABLE_PREMONIUM_EVENT_BONUS ? Math.round((float)base * RewardsConfig.RATE_PREMONIUM_EVENT_BONUS) : base;
      } else {
         return RewardsConfig.ENABLE_EVENT_BONUS ? Math.round((float)base * RewardsConfig.RATE_EVENT_BONUS) : base;
      }
   }
}