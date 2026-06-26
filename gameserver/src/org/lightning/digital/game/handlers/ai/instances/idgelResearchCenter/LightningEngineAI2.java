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
package org.lightning.digital.game.handlers.ai.instances.idgelResearchCenter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.engines.ai.NpcAI2;
import org.lightning.digital.game.handlers.ai.NoActionAI2;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.utils.MathUtil;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Ritsu
 * @rework Luzien
 *
 */
@AIName("lightningengine")
public class LightningEngineAI2 extends NoActionAI2 {

   private AtomicBoolean isHome = new AtomicBoolean(true);
   private AtomicBoolean isSpawned = new AtomicBoolean(false);
   private List<Integer> percents = new ArrayList<>();

   @Override
   protected void handleBackHome() {
	  super.handleBackHome();
	  isHome.set(true);
	  percents.clear();
   }
	@Override
	protected void handleDespawned() {
		super.handleDespawned();
		percents.clear();
	}

	@Override
	protected void handleDied() {
		super.handleDied();
		percents.clear();
	}

   @Override
   protected void handleSpawned() {
	  super.handleSpawned();
	  addPercent();
	  SkillEngine.getInstance().getSkill(getOwner(), 21121, 30, getOwner()).useWithoutPropSkill();
   }

   @Override
   protected void handleAttack(Creature creature) {
	  super.handleAttack(creature);
	  if (!isHome.get() || isHome.compareAndSet(true, false))
		 checkPercentage(getLifeStats().getHpPercentage());
   }

   private void checkPercentage(int hpPercentage) {
	  for (Integer percent : percents) {
		 if (hpPercentage <= percent) {
			percents.remove(percent);
			switch (percent) {
			   case 90:
				  SkillEngine.getInstance().getSkill(getOwner(), 21125, 5, getOwner()).useNoAnimationSkill();
				  rndSpawn(284310, 1);
				  break;
			   case 40:
				  SkillEngine.getInstance().getSkill(getOwner(), 21125, 5, getOwner()).useNoAnimationSkill();
				  rndSpawn(284310, 2);
				  break;
			   case 30:
				  SkillEngine.getInstance().getSkill(getOwner(), 21125, 5, getOwner()).useNoAnimationSkill();
				  rndSpawn(284310, 1);
				  rndSpawn(284308, 1);
				  break;
			   case 20:
				  SkillEngine.getInstance().getSkill(getOwner(), 21125, 5, getOwner()).useNoAnimationSkill();
				  rndSpawn(284308, 2);
				  break;
			}
			
			break;
		 }
	  }
   }

   private void rndSpawn(int npcId, int count) {
	  float direction = Rnd.get(0, 199) / 100f;
	  int distance = Rnd.get(1, 3);
	  float x1 = (float) (Math.cos(Math.PI * direction) * distance);
	  float y1 = (float) (Math.sin(Math.PI * direction) * distance);
	  for (int i = 0; i < count; i++) {
		 spawn(npcId, getOwner().getX() + x1, getOwner().getY() + y1, getOwner().getZ(), (byte) 0);
	  }
   }

   @Override
   protected void handleCreatureSee(Creature creature) {
	  checkDistance(this, creature);
   }

   @Override
   protected void handleCreatureMoved(Creature creature) {
	  checkDistance(this, creature);
   }

   private void checkDistance(NpcAI2 ai, Creature creature) {
	  Npc unmaker = getPosition().getWorldMapInstance().getNpc(230110);
	  if (creature instanceof Npc) {
		 if (unmaker != null && MathUtil.isIn3dRange(getOwner(), unmaker, 8) && unmaker.getEffectController().hasAbnormalEffect(21121) && isSpawned.compareAndSet(false, true)) {
			SkillEngine.getInstance().getSkill(unmaker, 21122, 30, unmaker).useSkill();
			SkillEngine.getInstance().getSkill(getOwner(), 21122, 30, getOwner()).useSkill();
			rndSpawn(284310, 1);
			SkillEngine.getInstance().getSkill(getOwner(), 21125, 5, getOwner()).useNoAnimationSkill();
		 }
	  }
   }

   private void addPercent() {
	  percents.clear();
	  Collections.addAll(percents, new Integer[]{90, 40, 30, 20});
   }
}
