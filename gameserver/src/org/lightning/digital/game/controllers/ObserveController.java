/* Decompiler 68ms, total 1026ms, lines 328 */
package org.lightning.digital.game.controllers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import javolution.util.FastList;
import org.lightning.digital.game.controllers.attack.AttackResult;
import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.controllers.observer.AttackCalcObserver;
import org.lightning.digital.game.controllers.observer.AttackerCriticalStatus;
import org.lightning.digital.game.controllers.observer.ObserverType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.Skill;

public class ObserveController {
   private ReentrantLock lock = new ReentrantLock();
   protected Collection<ActionObserver> observers = (new FastList(0)).shared();
   protected FastList<ActionObserver> onceUsedObservers = new FastList(0);
   protected Collection<AttackCalcObserver> attackCalcObservers = (new FastList(0)).shared();

   public void attach(ActionObserver observer) {
      observer.makeOneTimeUse();
      this.lock.lock();

      try {
         this.onceUsedObservers.add(observer);
      } finally {
         this.lock.unlock();
      }

   }

   public void addObserver(ActionObserver observer) {
      this.observers.add(observer);
   }

   public void addAttackCalcObserver(AttackCalcObserver observer) {
      this.attackCalcObservers.add(observer);
   }

   public void removeObserver(ActionObserver observer) {
      this.observers.remove(observer);
      this.lock.lock();

      try {
         this.onceUsedObservers.remove(observer);
      } finally {
         this.lock.unlock();
      }

   }

   public void removeAttackCalcObserver(AttackCalcObserver observer) {
      this.attackCalcObservers.remove(observer);
   }

   public void notifyObservers(ObserverType type, Object... object) {
      List<ActionObserver> tempOnceused = Collections.emptyList();
      this.lock.lock();

      Iterator iterator;
      ActionObserver observer;
      try {
         if (this.onceUsedObservers.size() > 0) {
            tempOnceused = new ArrayList();
            iterator = this.onceUsedObservers.iterator();

            while(iterator.hasNext()) {
               observer = (ActionObserver)iterator.next();
               if (observer.getObserverType().matchesObserver(type) && observer.tryUse()) {
                  ((List)tempOnceused).add(observer);
                  iterator.remove();
               }
            }
         }
      } finally {
         this.lock.unlock();
      }

      iterator = ((List)tempOnceused).iterator();

      while(iterator.hasNext()) {
         observer = (ActionObserver)iterator.next();
         this.notifyAction(type, observer, object);
      }

      if (this.observers.size() > 0) {
         iterator = this.observers.iterator();

         while(iterator.hasNext()) {
            observer = (ActionObserver)iterator.next();
            if (observer.getObserverType().matchesObserver(type)) {
               this.notifyAction(type, observer, object);
            }
         }
      }

   }

   private void notifyAction(ObserverType type, ActionObserver observer, Object... object) {
      switch(type) {
      case ATTACK:
         observer.attack((Creature)object[0]);
         break;
      case ATTACKED:
         observer.attacked((Creature)object[0]);
         break;
      case PROVOKED_ATTACKED:
         observer.provokedAttacked((Creature)object[0], (Integer)object[1]);
         break;
      case DEATH:
         observer.died((Creature)object[0]);
         break;
      case EQUIP:
         observer.equip((Item)object[0], (Player)object[1]);
         break;
      case UNEQUIP:
         observer.unequip((Item)object[0], (Player)object[1]);
         break;
      case MOVE:
         observer.moved();
         break;
      case STARTSKILLCAST:
         observer.startSkillCast((Skill)object[0]);
         break;
      case ENDSKILLCAST:
         observer.endSkillCast((Skill)object[0]);
         break;
      case BOOSTSKILLCOST:
         observer.boostSkillCost((Skill)object[0]);
         break;
      case DOT_ATTACKED:
         observer.dotattacked((Creature)object[0], (Effect)object[1]);
         break;
      case ITEMUSE:
         observer.itemused((Item)object[0]);
         break;
      case NPCDIALOGREQUEST:
         observer.npcdialogrequested((Npc)object[0]);
         break;
      case ABNORMALSETTED:
         observer.abnormalsetted((AbnormalState)object[0]);
         break;
      case SUMMONRELEASE:
         observer.summonrelease();
         break;
      case SIT:
         observer.sit();
         break;
      case HP_CHANGED:
         observer.hpChanged((Integer)object[0]);
      }

   }

   public void notifyDeathObservers(Creature creature) {
      this.notifyObservers(ObserverType.DEATH, creature);
   }

   public void notifyMoveObservers() {
      this.notifyObservers(ObserverType.MOVE);
   }

   public void notifySitObservers() {
      this.notifyObservers(ObserverType.SIT);
   }

   public void notifyAttackObservers(Creature creature) {
      this.notifyObservers(ObserverType.ATTACK, creature);
   }

   public void notifyAttackedObservers(Creature creature) {
      this.notifyObservers(ObserverType.ATTACKED, creature);
   }

   public void notifyDotAttackedObservers(Creature creature, Effect effect) {
      this.notifyObservers(ObserverType.DOT_ATTACKED, creature, effect);
   }

   public void notifyProvokedAttackedObservers(Creature creature, int skillId) {
      this.notifyObservers(ObserverType.PROVOKED_ATTACKED, creature, skillId);
   }

   public void notifyStartSkillCastObservers(Skill skill) {
      this.notifyObservers(ObserverType.STARTSKILLCAST, skill);
   }

   public void notifyEndSkillCastObservers(Skill skill) {
      this.notifyObservers(ObserverType.ENDSKILLCAST, skill);
   }

   public void notifyBoostSkillCostObservers(Skill skill) {
      this.notifyObservers(ObserverType.BOOSTSKILLCOST, skill);
   }

   public void notifyItemEquip(Item item, Player owner) {
      this.notifyObservers(ObserverType.EQUIP, item, owner);
   }

   public void notifyItemUnEquip(Item item, Player owner) {
      this.notifyObservers(ObserverType.UNEQUIP, item, owner);
   }

   public void notifyItemuseObservers(Item item) {
      this.notifyObservers(ObserverType.ITEMUSE, item);
   }

   public void notifyRequestDialogObservers(Npc npc) {
      this.notifyObservers(ObserverType.NPCDIALOGREQUEST, npc);
   }

   public void notifyAbnormalSettedObservers(AbnormalState state) {
      this.notifyObservers(ObserverType.ABNORMALSETTED, state);
   }

   public void notifySummonReleaseObservers() {
      this.notifyObservers(ObserverType.SUMMONRELEASE);
   }

   public void notifyHPChangeObservers(int hpValue) {
      this.notifyObservers(ObserverType.HP_CHANGED, hpValue);
   }

   public boolean checkAttackStatus(AttackStatus status) {
      if (this.attackCalcObservers.size() > 0) {
         Iterator var2 = this.attackCalcObservers.iterator();

         while(var2.hasNext()) {
            AttackCalcObserver observer = (AttackCalcObserver)var2.next();
            if (observer.checkStatus(status)) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean checkAttackerStatus(AttackStatus status) {
      if (this.attackCalcObservers.size() > 0) {
         Iterator var2 = this.attackCalcObservers.iterator();

         while(var2.hasNext()) {
            AttackCalcObserver observer = (AttackCalcObserver)var2.next();
            if (observer.checkAttackerStatus(status)) {
               return true;
            }
         }
      }

      return false;
   }

   public AttackerCriticalStatus checkAttackerCriticalStatus(AttackStatus status, boolean isSkill) {
      if (this.attackCalcObservers.size() > 0) {
         Iterator var3 = this.attackCalcObservers.iterator();

         while(var3.hasNext()) {
            AttackCalcObserver observer = (AttackCalcObserver)var3.next();
            AttackerCriticalStatus acStatus = observer.checkAttackerCriticalStatus(status, isSkill);
            if (acStatus.isResult()) {
               return acStatus;
            }
         }
      }

      return new AttackerCriticalStatus(false);
   }

   public void checkShieldStatus(List<AttackResult> attackList, Effect effect, Creature attacker) {
      if (this.attackCalcObservers.size() > 0) {
         Iterator var4 = this.attackCalcObservers.iterator();

         while(var4.hasNext()) {
            AttackCalcObserver observer = (AttackCalcObserver)var4.next();
            observer.checkShield(attackList, effect, attacker);
         }
      }

   }

   public float getBasePhysicalDamageMultiplier(boolean isSkill) {
      float multiplier = 1.0F;
      AttackCalcObserver observer;
      if (this.attackCalcObservers.size() > 0) {
         for(Iterator var3 = this.attackCalcObservers.iterator(); var3.hasNext(); multiplier *= observer.getBasePhysicalDamageMultiplier(isSkill)) {
            observer = (AttackCalcObserver)var3.next();
         }
      }

      return multiplier;
   }

   public float getBaseMagicalDamageMultiplier() {
      float multiplier = 1.0F;
      AttackCalcObserver observer;
      if (this.attackCalcObservers.size() > 0) {
         for(Iterator var2 = this.attackCalcObservers.iterator(); var2.hasNext(); multiplier *= observer.getBaseMagicalDamageMultiplier()) {
            observer = (AttackCalcObserver)var2.next();
         }
      }

      return multiplier;
   }

   public void clear() {
      this.lock.lock();

      try {
         this.onceUsedObservers.clear();
      } finally {
         this.lock.unlock();
      }

      this.observers.clear();
      this.attackCalcObservers.clear();
   }
}