/*
 * This file is part of aion-unique <aion-unique.smfnew.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.stats.container;

import java.util.Objects;
import java.util.concurrent.Future;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import javax.annotation.Nonnull;

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.services.LifeStatsRestoreService;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author ATracer
 */
public abstract class CreatureLifeStats<T extends Creature> {
	   private static final Logger log = LoggerFactory.getLogger(CreatureLifeStats.class);
	   protected int currentHp;
	   protected int currentMp;
	   protected boolean alreadyDead = false;
	   protected T owner;
	   private final Lock hpLock = new ReentrantLock();
	   private final Lock mpLock = new ReentrantLock();
	   protected final Lock restoreLock = new ReentrantLock();
	   protected volatile Future<?> lifeRestoreTask;

	   public CreatureLifeStats(T owner, int currentHp, int currentMp) {
	      this.owner = owner;
	      this.currentHp = currentHp;
	      this.currentMp = currentMp;
	   }

	   public T getOwner() {
	      return this.owner;
	   }

	   public int getCurrentHp() {
	      return this.currentHp;
	   }

	   public int getCurrentMp() {
	      return this.currentMp;
	   }

	   public int getMaxHp() {
	      int maxHp = this.getOwner().getGameStats().getMaxHp().getCurrent();
	      if (maxHp == 0) {
	         maxHp = 1;
	         log.warn("CHECKPOINT: maxhp is 0 :" + this.getOwner().getGameStats());
	      }

	      return maxHp;
	   }

	   public int getMaxMp() {
	      return this.getOwner().getGameStats().getMaxMp().getCurrent();
	   }

	   public boolean isAlreadyDead() {
	      return this.alreadyDead;
	   }

	   public int reduceHp(int value, @Nonnull Creature attacker) {
	      return this.reduceHp((TYPE)null, value, 0, (LOG)null, attacker);
	   }

	   public int reduceHp(TYPE type, int value, int skillId, LOG log, @Nonnull Creature attacker) {
	      Objects.requireNonNull(attacker, "attacker");
	      boolean isDied = false;
	      this.hpLock.lock();

	      try {
	         if (!this.alreadyDead) {
	            int newHp = this.currentHp - value;
	            if (newHp <= 0) {
	               newHp = 0;
	               this.currentMp = 0;
	               this.alreadyDead = true;
	               isDied = true;
	               value = this.currentHp;
	            }

	            this.currentHp = newHp;
	         }
	      } finally {
	         this.hpLock.unlock();
	      }

	      if (value != 0) {
	         this.onReduceHp(type, value, skillId, log);
	      }

	      if (isDied) {
	         this.getOwner().getController().onDie(attacker);
	      }

	      this.getOwner().getObserveController().notifyHPChangeObservers(this.currentHp);
	      return this.currentHp;
	   }

	   public int reduceMp(int value) {
	      return this.reduceMp((TYPE)null, value, 0, (LOG)null);
	   }

	   public int reduceMp(TYPE type, int value, int skillId, LOG log) {
	      this.mpLock.lock();

	      try {
	         int newMp = this.currentMp - value;
	         if (newMp < 0) {
	            newMp = 0;
	            value = this.currentMp;
	         }

	         this.currentMp = newMp;
	      } finally {
	         this.mpLock.unlock();
	      }

	      if (value != 0) {
	         this.onReduceMp(type, value, skillId, log);
	      }

	      return this.currentMp;
	   }

	   protected void sendAttackStatusPacketUpdate(TYPE type, int value, int skillId, LOG log) {
	      if (this.owner != null && type != null) {
	         PacketSendUtility.broadcastPacketAndReceive(this.owner, new SM_ATTACK_STATUS(this.owner, type, skillId, value, log));
	      }
	   }

	   public int increaseHp(int value) {
	      return this.increaseHp((TYPE)null, value, 0, (LOG)null);
	   }

	   public int increaseHp(TYPE type, int value, int skillId, LOG log) {
	      boolean hpIncreased = false;
	      if (this.getOwner().getEffectController().isAbnormalSet(AbnormalState.DISEASE)) {
	         return this.currentHp;
	      } else {
	         this.hpLock.lock();

	         label81: {
	            byte var6;
	            try {
	               if (!this.isAlreadyDead()) {
	                  int newHp = this.currentHp + value;
	                  if (newHp > this.getMaxHp()) {
	                     newHp = this.getMaxHp();
	                     value = this.getMaxHp() - this.currentHp;
	                  }

	                  if (this.currentHp != newHp) {
	                     this.currentHp = newHp;
	                     hpIncreased = true;
	                  }
	                  break label81;
	               }

	               var6 = 0;
	            } finally {
	               this.hpLock.unlock();
	            }

	            return var6;
	         }

	         if (hpIncreased) {
	            if (type == null) {
	               this.onIncreaseHp(TYPE.REGULAR, 0, 0, LOG.REGULAR);
	            } else {
	               this.onIncreaseHp(type, value, skillId, log);
	            }
	         }

	         this.getOwner().getObserveController().notifyHPChangeObservers(this.currentHp);
	         return this.currentHp;
	      }
	   }

	   public int increaseMp(int value) {
	      return this.increaseMp((TYPE)null, value, 0, (LOG)null);
	   }

	   public int increaseMp(TYPE type, int value, int skillId, LOG log) {
	      boolean mpIncreased = false;
	      this.mpLock.lock();

	      try {
	         if (this.isAlreadyDead()) {
	            byte var10 = 0;
	            return var10;
	         }

	         int newMp = this.currentMp + value;
	         if (newMp > this.getMaxMp()) {
	            newMp = this.getMaxMp();
	            value = this.getMaxMp() - this.currentMp;
	         }

	         if (this.currentMp != newMp) {
	            this.currentMp = newMp;
	            mpIncreased = true;
	         }
	      } finally {
	         this.mpLock.unlock();
	      }

	      if (mpIncreased) {
	         this.onIncreaseMp(type, value, skillId, log);
	      }

	      return this.currentMp;
	   }

	   public final void restoreHp() {
	      this.increaseHp(TYPE.NATURAL_HP, this.getOwner().getGameStats().getHpRegenRate().getCurrent(), 0, LOG.REGULAR);
	   }

	   public final void restoreMp() {
	      this.increaseMp(TYPE.NATURAL_MP, this.getOwner().getGameStats().getMpRegenRate().getCurrent(), 0, LOG.REGULAR);
	   }

	   public void triggerRestoreTask() {
	      this.restoreLock.lock();

	      try {
	         if (this.lifeRestoreTask == null && !this.isAlreadyDead()) {
	            this.lifeRestoreTask = LifeStatsRestoreService.getInstance().scheduleRestoreTask(this);
	         }
	      } finally {
	         this.restoreLock.unlock();
	      }

	   }

	   public void cancelRestoreTask() {
	      this.restoreLock.lock();

	      try {
	         if (this.lifeRestoreTask != null) {
	            this.lifeRestoreTask.cancel(false);
	            this.lifeRestoreTask = null;
	         }
	      } finally {
	         this.restoreLock.unlock();
	      }

	   }

	   public boolean isFullyRestoredHpMp() {
	      return this.getMaxHp() == this.currentHp && this.getMaxMp() == this.currentMp;
	   }

	   public boolean isFullyRestoredHp() {
	      return this.getMaxHp() == this.currentHp;
	   }

	   public boolean isFullyRestoredMp() {
	      return this.getMaxMp() == this.currentMp;
	   }

	   public void synchronizeWithMaxStats() {
	      int maxHp = this.getMaxHp();
	      if (this.currentHp != maxHp) {
	         this.currentHp = maxHp;
	      }

	      int maxMp = this.getMaxMp();
	      if (this.currentMp != maxMp) {
	         this.currentMp = maxMp;
	      }

	   }

	   public void updateCurrentStats() {
	      int maxHp = this.getMaxHp();
	      if (maxHp < this.currentHp) {
	         this.currentHp = maxHp;
	      }

	      int maxMp = this.getMaxMp();
	      if (maxMp < this.currentMp) {
	         this.currentMp = maxMp;
	      }

	   }

	   public int getHpPercentage() {
	      return (int)(100.0F * (float)this.currentHp / (float)this.getMaxHp());
	   }

	   public int getMpPercentage() {
	      return (int)(100.0F * (float)this.currentMp / (float)this.getMaxMp());
	   }

	   protected abstract void onIncreaseMp(TYPE var1, int var2, int var3, LOG var4);

	   protected abstract void onReduceMp(TYPE var1, int var2, int var3, LOG var4);

	   protected abstract void onIncreaseHp(TYPE var1, int var2, int var3, LOG var4);

	   protected abstract void onReduceHp(TYPE var1, int var2, int var3, LOG var4);

	   public int increaseFp(int value) {
	      return 0;
	   }

	   public int getMaxFp() {
	      return 0;
	   }

	   public int getCurrentFp() {
	      return 0;
	   }

	   public void cancelAllTasks() {
	      this.cancelRestoreTask();
	   }

	   public void setCurrentHpPercent(int hpPercent) {
	      this.hpLock.lock();

	      try {
	         this.currentHp = (int)((float)hpPercent / 100.0F * (float)this.getMaxHp());
	         this.getOwner().getObserveController().notifyHPChangeObservers(this.currentHp);
	         if (this.currentHp > 0) {
	            this.alreadyDead = false;
	         }
	      } finally {
	         this.hpLock.unlock();
	      }

	   }

	   public void setCurrentHp(int hp) {
	      boolean hpNotAtMaxValue = false;
	      this.hpLock.lock();

	      try {
	         this.currentHp = hp;
	         if (this.currentHp > 0) {
	            this.alreadyDead = false;
	         }

	         if (this.currentHp < this.getMaxHp()) {
	            hpNotAtMaxValue = true;
	         }
	      } finally {
	         this.hpLock.unlock();
	      }

	      if (hpNotAtMaxValue) {
	         this.onReduceHp(TYPE.REGULAR, 0, 0, LOG.REGULAR);
	      }

	   }

	   public int setCurrentMp(int value) {
	      this.mpLock.lock();

	      try {
	         int newMp = value;
	         if (value < 0) {
	            newMp = 0;
	         }

	         this.currentMp = newMp;
	      } finally {
	         this.mpLock.unlock();
	      }

	      this.onReduceMp(TYPE.MP, 0, 0, LOG.REGULAR);
	      return this.currentMp;
	   }

	   public void setCurrentMpPercent(int mpPercent) {
	      this.mpLock.lock();

	      try {
	         this.currentMp = (int)((float)mpPercent / 100.0F * (float)this.getMaxMp());
	      } finally {
	         this.mpLock.unlock();
	      }

	   }
	}