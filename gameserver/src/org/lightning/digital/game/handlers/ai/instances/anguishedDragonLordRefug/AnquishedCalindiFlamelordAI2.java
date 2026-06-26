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
package org.lightning.digital.game.handlers.ai.instances.anguishedDragonLordRefug;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AI2Actions;
import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.spawn.SpawnEngine;
import org.lightning.digital.game.handlers.ai.AggressiveNpcAI2;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.actions.PlayerActions;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Cheatkiller
 *
 */
@AIName("calindiflamelord65")
public class AnquishedCalindiFlamelordAI2 extends AggressiveNpcAI2 {

   private AtomicBoolean isHome = new AtomicBoolean(true);
   private Future<?> trapTask;
   private boolean isFinalBuff;

   @Override
   protected void handleAttack(Creature creature) {
	  super.handleAttack(creature);
	  if (isHome.compareAndSet(true, false))
		 startSkillTask();
	  if (!isFinalBuff) {
		 blazeEngraving();
		 if (getOwner().getLifeStats().getHpPercentage() <= 12) {
			isFinalBuff = true;
			cancelTask();
			AI2Actions.useSkill(this, 20915);
		 }
	  }
   }

   private void startSkillTask() {
	  trapTask = ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
		if (isAlreadyDead())
		   cancelTask();
		else {
		   startHallucinatoryVictoryEvent();
		}
	  }, 5000, 80000);
   }

   private void cancelTask() {
	  if (trapTask != null && !trapTask.isCancelled()) {
		 trapTask.cancel(true);
	  }
   }

   private void startHallucinatoryVictoryEvent() {
	  if (getPosition().getWorldMapInstance().getNpc(731629) == null
			  && getPosition().getWorldMapInstance().getNpc(731630) == null) {
		 AI2Actions.useSkill(this, 20911);
		 SkillEngine.getInstance().applyEffectDirectly(20590, getOwner(), getOwner(), 0);
		 SkillEngine.getInstance().applyEffectDirectly(20591, getOwner(), getOwner(), 0);
		 spawn(731629, 482.21f, 458.06f, 427.42f, (byte) 98);
		 spawn(731630, 482.21f, 571.16f, 427.42f, (byte) 22);
		 rndSpawn(856298, 10);
	  }
   }

   private void blazeEngraving() {
	  if (Rnd.get(0, 100) < 2 && getPosition().getWorldMapInstance().getNpc(856299) == null) {
		 SkillEngine.getInstance().getSkill(getOwner(), 20913, 60, getOwner().getTarget()).useNoAnimationSkill();
		 Player target = getRandomTarget();
		 if (target == null)
			return;
		 spawn(856299, target.getX(), target.getY(), target.getZ(), (byte) 0);
	  }
   }

   private void rndSpawn(int npcId, int count) {
	  for (int i = 0; i < count; i++) {
		 SpawnTemplate template = rndSpawnInRange(npcId);
		 SpawnEngine.spawnObject(template, getPosition().getInstanceId());
	  }
   }

   private SpawnTemplate rndSpawnInRange(int npcId) {
	  float direction = Rnd.get(0, 199) / 100f;
	  int range = Rnd.get(5, 20);
	  float x1 = (float) (Math.cos(Math.PI * direction) * range);
	  float y1 = (float) (Math.sin(Math.PI * direction) * range);
	  return SpawnEngine.addNewSingleTimeSpawn(getPosition().getMapId(), npcId, getPosition().getX() + x1, getPosition().getY()
			  + y1, getPosition().getZ(), getPosition().getHeading());
   }

   private Player getRandomTarget() {
	  List<Player> players = new ArrayList<Player>();
	  for (Player player : getKnownList().getKnownPlayers().values()) {
		 if (!PlayerActions.isAlreadyDead(player) && MathUtil.isIn3dRange(player, getOwner(), 50)) {
			players.add(player);
		 }
	  }
	  if (players.isEmpty())
		 return null;
	  return players.get(Rnd.get(players.size()));
   }

   @Override
   protected void handleDied() {
	  super.handleDied();
	  cancelTask();
   }

   @Override
   protected void handleDespawned() {
	  super.handleDespawned();
	  cancelTask();
   }

   @Override
   protected void handleBackHome() {
	  super.handleBackHome();
	  cancelTask();
	  isFinalBuff = false;
	  isHome.set(true);
   }
}
