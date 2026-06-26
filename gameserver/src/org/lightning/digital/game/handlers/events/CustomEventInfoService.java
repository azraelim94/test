package org.lightning.digital.game.handlers.events;

import java.util.Iterator;
import java.util.concurrent.Future;
import org.lightning.digital.game.engines.events.templates.CustomEvent;
import org.lightning.digital.game.engines.events.templates.Schedule;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_QUEST_ACTION;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.services.teleport.TeleportService2;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.WorldMapInstance;

public class CustomEventInfoService {
   private WorldMapInstance instance;
   private CustomEvent eventTemplate;
   private long startTime;
   private int secondDuration;
   private int sendTimerForNewEvent;
   private Future<?> endTask;

   public CustomEventInfoService(WorldMapInstance instance, CustomEvent eventTemplate) {
      this.instance = instance;
      this.eventTemplate = eventTemplate;
      this.startTime = System.currentTimeMillis();
      this.secondDuration = ((Schedule)eventTemplate.getSchedule().get(0)).getDuration() * 60;
      this.sendTimerForNewEvent = ((Schedule)eventTemplate.getSchedule().get(0)).getDuration() * 60 / 24;
      this.endTask = ThreadPoolManager.getInstance().schedule(() -> {
         Iterator<?> var1 = instance.getPlayersInside().iterator();

         while(var1.hasNext()) {
            Player player = (Player)var1.next();
            TeleportService2.teleportFromEvent(player);
            TranslationService.getInstance().sendTranslationMessage(player, 100037);
         }

      }, (long)(((Schedule)eventTemplate.getSchedule().get(0)).getDuration() * 60 * 1000));
   }

   public void sendTimer(Player player, boolean closeTimer) {
      int restTime = (int)((long)this.secondDuration - (System.currentTimeMillis() - this.startTime) / 1000L);
      if (closeTimer) {
         PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 0));
      } else {
         PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, restTime));
      }

   }

   public void sendTimerForNewEvent(Player player, boolean closeTimer) {
      int restTime = (int)((long)this.sendTimerForNewEvent - (System.currentTimeMillis() - this.startTime) / 1000L);
      if (closeTimer) {
         PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, 0));
      } else {
         PacketSendUtility.sendPacket(player, new SM_QUEST_ACTION(0, restTime));
      }

   }

   public void canEndTask() {
      if (this.endTask != null) {
         this.endTask.cancel(true);
         this.endTask = null;
      }

   }

   public WorldMapInstance getInstance() {
      return this.instance;
   }

   public CustomEvent getEventTemplate() {
      return this.eventTemplate;
   }
}