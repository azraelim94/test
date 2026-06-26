/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-lightning is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.handlers.instances;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Future;

import org.lightning.digital.game.engines.instance.handler.GeneralInstanceHandler;
import org.lightning.digital.game.engines.instance.handler.InstanceID;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.services.teleport.TeleportService2;

/**
 * @author Cheatkiller
 * @modified Luzien
 *
 */
@InstanceID(300800000)
public class InfinityShardInstance extends GeneralInstanceHandler {

   private Future<?> ideResonatorTask, instanceFailTask;
   private List<Integer> resonators = Arrays.asList(231092, 231093, 231094, 231095);

   @Override
   public void onDie(Npc npc, Creature lastAttacker) {
	  switch (npc.getNpcId()) {
		 case 231083:
			instance.getNpc(231074).getEffectController().removeEffect(21371);
			break;
		 case 231087:
			instance.getNpc(231078).getEffectController().removeEffect(21371);
			break;
		 case 231079:
			instance.getNpc(231082).getEffectController().removeEffect(21371);
			break;
		 case 231075:
			instance.getNpc(231086).getEffectController().removeEffect(21371);
			break;
		 case 231074:
		 case 231078:
		 case 231082:
		 case 231086:
			checkDeadAllGenerators();
			break;
		 case 231092:
			ThreadPoolManager.getInstance().schedule(() -> {
				spawn(231102, 107.53553f, 142.51953f, 127.03997f, (byte) 0);
			}, 5000);
			break;
		 case 231093:
			ThreadPoolManager.getInstance().schedule(() -> {
				spawn(231102, 113.86417f, 154.06656f, 127.68255f, (byte) 110);
			}, 5000);
			break;
		 case 231094:
			ThreadPoolManager.getInstance().schedule(() -> {
				spawn(231102, 144.52719f, 122.26577f, 127.44639f, (byte) 45);
			}, 5000);
			break;
		 case 231095:
			ThreadPoolManager.getInstance().schedule(() -> {
				spawn(231102, 150.33377f, 132.67754f, 126.57981f, (byte) 50);
			}, 5000);
			break;
		 case 231073:
			cancelIdeResonatorTask();
			cancelFailTask();
			despawnAdds();
			rewardGP();
			break;
	  }
   }

   private boolean checkDeadAllGenerators() {
	  sendMsg(1401795);
	  Npc gen1 = getNpc(231074);
	  Npc gen2 = getNpc(231078);
	  Npc gen3 = getNpc(231082);
	  Npc gen4 = getNpc(231086);
	  if (isDead(gen1) && isDead(gen2) && isDead(gen3) && isDead(gen4)) {
		 sendMsg(1401796);
		 instance.getNpc(730741).getController().onDelete();
		 instance.getNpc(231073).getEffectController().removeEffect(21254);
		 startIdeResonatorTask();
		 startFailTimer();
		 sendMsg(1401790);
		 return true;
	  }
	  return false;
   }

   private void startIdeResonatorTask() {
	  ideResonatorTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
		  instanceFailCheck();
		  spawnResonators();
	  }, 5000, 45000);
   }

   private void startFailTimer() {
	  instanceFailTask = ThreadPoolManager.getInstance().schedule(() -> {
		Npc hyperion = instance.getNpc(231073);
		if (hyperion != null && !hyperion.getLifeStats().isAlreadyDead()) {
		   cancelIdeResonatorTask();
		   failInstance();
		}
	  }, 20 * 60 * 1000); //20 min
   }

   private void instanceFailCheck() {
	  Npc hyperion = instance.getNpc(231073);
	  if (hasBuff(hyperion, 21258) && hasBuff(hyperion, 21382) && hasBuff(hyperion, 21384) && hasBuff(hyperion, 21416)) {
		 cancelIdeResonatorTask();
		 cancelFailTask();
		 failInstance();
	  }
   }

   private void failInstance() {
	  final List<Npc> idePolls = instance.getNpcs(231104);
	  final Npc hyperion = instance.getNpc(231073);
	  ThreadPoolManager.getInstance().schedule(() -> {
			hyperion.getController().onDelete();
			sendMsg(1401909);
			for (Npc npc : idePolls) {
			   npc.getController().useSkill(21199);
			}
	  }, 20000);
   }

   private boolean hasBuff(Npc npc, int buff) {
	  return npc.getEffectController().hasAbnormalEffect(buff);
   }
   
   private void spawnResonators() {
	  int delay = 5000;
	  final Npc hyperion = instance.getNpc(231073);
	  for (final Integer npcid : resonators) {
		 ThreadPoolManager.getInstance().schedule(() -> {
		   if (hyperion != null && !hyperion.getLifeStats().isAlreadyDead())
			  spawnResonator(npcid);
		 },delay);
		 delay += 10000;
	  }
   }

   private void spawnResonator(int npcid) {
		 Npc resonator = null;
		 resonator = instance.getNpc(npcid);
		 if (isDead(resonator)) {
			switch (npcid) {
			   case 231092:
				  spawn(231092, 108.55013f, 138.96948f, 132.60164f, (byte) 0);
				  break;
			   case 231093:
				  spawn(231093, 126.5471f, 154.47961f, 131.47116f, (byte) 0);
				  break;
			   case 231094:
				  spawn(231094, 146.72455f, 139.12267f, 132.68515f, (byte) 0);
				  break;
			   case 231095:
				  spawn(231095, 129.41306f, 121.34766f, 131.47116f, (byte) 0);
				  break;
			}
		 }
   }

   private void despawnAdds() {
	  for (Integer npcid : resonators) {
		 deleteNpcs(instance.getNpcs(npcid));
	  }
	  deleteNpcs(instance.getNpcs(231104));
	  deleteNpcs(instance.getNpcs(231102));
	  deleteNpcs(instance.getNpcs(231096));
	  deleteNpcs(instance.getNpcs(231097));
	  deleteNpcs(instance.getNpcs(231098));
	  deleteNpcs(instance.getNpcs(231099));
	  deleteNpcs(instance.getNpcs(231103));
   }

   private void deleteNpcs(List<Npc> npcs) {
	  for (Npc npc : npcs) {
		 if (npc != null) {
			npc.getController().onDelete();
		 }
	  }
   }
   
   private void rewardGP() {
	  int reward = 600 / instance.getPlayersInside().size();
	 for (Player p : instance.getPlayersInside()) {
		if (p != null && p.isOnline())
			GloryPointsService.getInstance().increase(p, reward);
	 }
   }

   private void cancelIdeResonatorTask() {
	  if (ideResonatorTask != null && !ideResonatorTask.isCancelled()) {
		 ideResonatorTask.cancel(true);
	  }
   }

   private void cancelFailTask() {
	  if (instanceFailTask != null && !instanceFailTask.isDone()) {
		 instanceFailTask.cancel(true);
	  }
   }

   private boolean isDead(Npc npc) {
	  return (npc == null || npc.getLifeStats().isAlreadyDead());
   }

   @Override
   public void onPlayerLogOut(Player player) {
	  super.onPlayerLogOut(player);
	  if (player.getLifeStats().isAlreadyDead()) {
		 TeleportService2.moveToBindLocation(player, true);
	  }
   }

   @Override
   public void onInstanceDestroy() {
	  cancelIdeResonatorTask();
	  cancelFailTask();
   }
}
