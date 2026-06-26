/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.controllers.effect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Trap;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.network.aion.serverpackets.SM_ABNORMAL_EFFECT;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.skillengine.effect.EffectTemplate;
import org.lightning.digital.game.skillengine.effect.EffectType;
import org.lightning.digital.game.skillengine.effect.TransformEffect;
import org.lightning.digital.game.skillengine.model.AbnormalProtectionType;
import org.lightning.digital.game.skillengine.model.DispelCategoryType;
import org.lightning.digital.game.skillengine.model.DispelType;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.EffectResult;
import org.lightning.digital.game.skillengine.model.SkillCategory;
import org.lightning.digital.game.skillengine.model.SkillSubType;
import org.lightning.digital.game.skillengine.model.SkillTargetSlot;
import org.lightning.digital.game.skillengine.model.TransformType;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.google.common.base.Predicate;
import com.google.common.collect.Collections2;

import javolution.util.FastMap;

/**
 * @author WeRn
 */
public class EffectController {

	private Creature owner;
	private Map<String, Effect> passiveEffectMap = new FastMap<String, Effect>().shared();
	private Map<String, Effect> noshowEffects = new FastMap<String, Effect>().shared();
	private Map<String, Effect> abnormalEffectMap = new FastMap<String, Effect>().shared();
	private Map<EffectsContainer, Integer> loadEffectMap = new FastMap<EffectsContainer, Integer>().shared();
	private long abnormalMapUpdate;
	private Map<AbnormalProtectionType, Future<?>> abnormalСounter = new HashMap<>();
	private final Lock lock;
	protected int abnormals;
	private boolean isUnderShield;
	private long lastSleep;
	
	@SuppressWarnings("serial")
	private Map<AbnormalProtectionType, Integer> abnormalСount = new ConcurrentHashMap<AbnormalProtectionType, Integer>(){{
        put(AbnormalProtectionType.SLEEP, 0);
        put(AbnormalProtectionType.FEAR, 0);
    }};
	
	public EffectController(Creature owner) {
		this.lock = new ReentrantLock();
		this.isUnderShield = false;
		this.owner = owner;
		this.lastSleep = 0;
	}

	public Creature getOwner() {
		return owner;
	}
	
	/**
	 * @return the isUnderShield
	 */
	public boolean isUnderShield() {
		return isUnderShield;
	}

	
	/**
	 * @param isUnderShield the isUnderShield to set
	 */
	public void setUnderShield(boolean isUnderShield) {
		this.isUnderShield = isUnderShield;
	}
	
	/**
	 * @param effect
	 */
	public void addEffect(Effect nextEffect) {
		Map<String, Effect> mapToUpdate = getMapForEffect(nextEffect);

		lock.lock();
		try {
			
			boolean useEffectId = true;
			
			if (nextEffect.isPassive()) {
				Effect existingEffect = mapToUpdate.get(nextEffect.getStack());
				if (existingEffect != null && existingEffect.isPassive()) {
					// check stack level
					if (existingEffect.getSkillStackLvl() > nextEffect.getSkillStackLvl()){
						return;
					}
					
					// check skill level (when stack level same)
					if (existingEffect.getSkillStackLvl() == nextEffect.getSkillStackLvl()
						&& existingEffect.getSkillLevel() > nextEffect.getSkillLevel()){
						return;
					}
					existingEffect.endEffect();
					useEffectId = false;
				}
			}
			
			if (useEffectId) {
				/**
				 * idea here is that effects with same effectId shouldnt stack
				 * effect with higher basiclvl takes priority
				 */
				Iterator<Effect> i = mapToUpdate.values().iterator();
				while (i.hasNext()) {
					Effect effect = i.next();
					if (effect.getTargetSlot() == nextEffect.getTargetSlot())	{
						for (EffectTemplate et : effect.getEffectTemplates())	{
							if (et.getEffectid() == 0)
								continue;
							for (EffectTemplate et2 : nextEffect.getEffectTemplates())	{
								if (et2.getEffectid() == 0)
									continue;
								if (et.getEffectid() == et2.getEffectid()) {
									if(isDpEffect(nextEffect) && !isDpEffect(effect)) {
										continue;
									}
									if(!isDpEffect(nextEffect) && isDpEffect(effect)) {
										continue;
									}
									if (et.getBasicLvl() > et2.getBasicLvl())
										return;
									else
										effect.endEffect(false, false);
								}
							}
						}
					}
				}
			}
			
			Effect conflictedEffect = findConflictedEffect(mapToUpdate, nextEffect);
			if (conflictedEffect != null) {
				conflictedEffect.endEffect();
			}
			
			if (!nextEffect.isPassive()) {
			  checkEffectCooldownId(nextEffect);
			}
			
			if (nextEffect.isToggle() && nextEffect.getTargetSlotEnum() == SkillTargetSlot.NOSHOW) {
				int mts = nextEffect.getSkillSubType() == SkillSubType.CHANT ? 3 : 1;
				Collection<Effect> filteredMap = (nextEffect.getSkillSubType() == SkillSubType.CHANT ? this.getAuraEffects() : this.getNoShowToggleEffects());
				 // for ranger or rider 2 toggle
                if (nextEffect.getEffector() instanceof Player) {
                      Player player = (Player) nextEffect.getEffector();
                      if (player.getPlayerClass() == PlayerClass.RANGER || player.getPlayerClass() == PlayerClass.RIDER) {
                          mts = 2;
                      }
                }
                if (filteredMap.size() >= mts) {
                	Iterator<Effect> iter = filteredMap.iterator();
      				iter.next().endEffect();

			  }
			}
			
			if (nextEffect.getEffector() instanceof Player) {
				Player player = (Player) nextEffect.getEffector();
				if (player.getPlayerClass() == PlayerClass.GLADIATOR) {
					if (nextEffect.getSkillTemplate().getGroup() != null && nextEffect.getSkillTemplate().getGroup().equals("FI_BLADEMODE")) {
						for(Effect effect : this.getAbnormalEffects()) {
							if (effect.getSkillTemplate().getGroup() != null && effect.getSkillTemplate().getGroup().equals("FI_DEFENSEMODE"))
								effect.endEffect();
						}
					}
					if (nextEffect.getSkillTemplate().getGroup() != null && nextEffect.getSkillTemplate().getGroup().equals("FI_DEFENSEMODE")) {
						for(Effect effect : this.getAbnormalEffects()) {
							if (effect.getSkillTemplate().getGroup() != null && effect.getSkillTemplate().getGroup().equals("FI_BLADEMODE"))
								effect.endEffect();
						}
					}
				}
			}
			
			
			if (nextEffect.getSkillTemplate().getGroup() != null && nextEffect.getSkillTemplate().getGroup().equals("FI_BLADEMODE"))
			if (nextEffect.isToggle() && nextEffect.getTargetSlotEnum() != SkillTargetSlot.NOSHOW) {
				Collection<Effect> filteredMap = this.getAbnormalEffects().stream().filter(p -> p.isToggle()).collect(Collectors.toList());
				if (nextEffect.getEffector() instanceof Player) {
					Player player = (Player) nextEffect.getEffector();
					if (player.getPlayerClass() == PlayerClass.GLADIATOR) {
						if (filteredMap.size() >= 1) {
		                	Iterator<Effect> iter = filteredMap.iterator();
		      				iter.next().endEffect();
						}
					}	 
				}
			}
  				
			//max 4 chants
			if (nextEffect.isChant()) {
				Collection<Effect> chants = this.getChantEffects();
				if (chants.size() >= 4) {
					Iterator<Effect> chantIter = chants.iterator();
					chantIter.next().endEffect();
				}
			}
				
			boolean shouldAdd = this.shouldAddBeforeLastEffect(nextEffect);
			if (shouldAdd) {
				addBeforeLastElement(mapToUpdate, nextEffect);
			}
			else {
				this.abnormalMapUpdate = System.currentTimeMillis();
				mapToUpdate.put(nextEffect.getStack(), nextEffect);
			}
		}
		finally {
			lock.unlock();
		}

		// ? move into lock area
		nextEffect.startEffect(false);
		
		if (!nextEffect.isPassive()) {
			broadCastEffects(nextEffect);
		}
	}
	
	public void addBeforeLastElement(Map<String, Effect> mapToUpdate, Effect newEffect) {
		int i = 0;
		Effect lastEffect = null;
		for(Effect e : mapToUpdate.values()) {
			if(i == mapToUpdate.size() - 1)
				lastEffect = e;
			i++;
		}
		if (lastEffect != null) {
			if (lastEffect.getEffector() instanceof Trap) {
				mapToUpdate.remove(lastEffect.getStack());
				mapToUpdate.put(newEffect.getStack(), newEffect);
				mapToUpdate.put(lastEffect.getStack(), lastEffect);
			}
			else if (newEffect.getSkillTemplate().getSkillCategory() == SkillCategory.CHAIN_SKILL) {
				mapToUpdate.remove(lastEffect.getStack());
				mapToUpdate.put(newEffect.getStack(), newEffect);
				mapToUpdate.put(lastEffect.getStack(), lastEffect);
				
			}
			else 
				mapToUpdate.put(newEffect.getStack(), newEffect);
		}
		else
			mapToUpdate.put(newEffect.getStack(), newEffect);
	}

	/**
	 * @param mapToUpdate
	 * @param effect
	 * @return
	 */
	private final Effect findConflictedEffect(Map<String, Effect> mapToUpdate, Effect newEffect) {
		int conflictId = newEffect.getSkillTemplate().getConflictId();
		if(conflictId == 0){
			return null;
		}
		for(Effect effect : mapToUpdate.values()){
			if(effect.getSkillTemplate().getConflictId() == conflictId){
				return effect;
			}
		}
		return null;
	}

	/**
	 * @param effect
	 * @return
	 */
	private Map<String, Effect> getMapForEffect(Effect effect) {
		if (effect.isPassive())
			return passiveEffectMap;

		if (effect.isToggle() && effect.getTargetSlotEnum() == SkillTargetSlot.NOSHOW)
			return noshowEffects;

		return abnormalEffectMap;
	}
	
	public Map<String, Effect> getMapForAllEffect() {
		Map<String, Effect> allEffectsMap = abnormalEffectMap;
		Map<String, Effect> allNoShowEffects = noshowEffects;
		allEffectsMap.putAll(allNoShowEffects);
		return allEffectsMap;
	}
	
	private boolean shouldAddBeforeLastEffect(Effect effect) {
		return (effect.getSkill() != null && System.currentTimeMillis() - abnormalMapUpdate < effect.getSkill().getHitTime()) || effect.isProvoker();
	}

	/**
	 * @param stack
	 * @return abnormalEffectMap
	 */
	public Effect getAnormalEffect(String stack) {
		return abnormalEffectMap.get(stack);
	}

	/**
	 * @param skillId
	 * @return
	 */
	public boolean hasAbnormalEffect(int skillId) {
		Iterator<Effect> localIterator = this.abnormalEffectMap.values().iterator();
		while (localIterator.hasNext()) {
			Effect localEffect = localIterator.next();
			if (localEffect.getSkillId() == skillId)
				return true;
		}
		return false;
	}

	public void broadCastEffects(Effect effect) {
		int slot = effect != null ? effect.getTargetSlotEnum().getId() : SkillTargetSlot.FULLSLOTS;
		Collection<Effect> effects = getAbnormalEffectsToShow();
		PacketSendUtility.broadcastPacket(getOwner(), new SM_ABNORMAL_EFFECT(getOwner(), abnormals, effects, slot));
	}

	/**
	 * Used when player see new player
	 * 
	 * @param player
	 */
	public void sendEffectIconsTo(Player player) {
		Collection<Effect> effects = getAbnormalEffectsToShow();
		PacketSendUtility.sendPacket(player, new SM_ABNORMAL_EFFECT(getOwner(), abnormals, effects, SkillTargetSlot.FULLSLOTS));
	}

	/**
	 * @param effect
	 */
	public void clearEffect(Effect effect, boolean broadCastEffects) {
		Map<String, Effect> mapForEffect = getMapForEffect(effect);
		mapForEffect.remove(effect.getStack());
		if (broadCastEffects)
			broadCastEffects(effect);
	}
	
	public void clearEffect(Effect effect) {
		clearEffect(effect, true);
	}

	/**
	 * Removes the effect by skillid.
	 * 
	 * @param skillid
	 */
	public void removeEffect(int skillid) {
		for (Effect effect : abnormalEffectMap.values()) {
			if (effect.getSkillId() == skillid) {
				effect.endEffect();
			}
		}

		for (Effect effect : passiveEffectMap.values()) {
			if (effect.getSkillId() == skillid) {
				effect.endEffect();
			}
		}

		for (Effect effect : noshowEffects.values()) {
			if (effect.getSkillId() == skillid) {
				effect.endEffect();
			}
		}
	}
	
	public void removeHideEffects() {
		for (Effect effect : abnormalEffectMap.values()) {
			if (effect.isHideEffect() && owner.getVisualState() < 10) {
				effect.endEffect();
				abnormalEffectMap.remove(effect.getStack());
			}
		}
	}
	
	/**
	 * Removes Petorderunsummon effects from owner.
	 * 
	 */
	public void removePetOrderUnSummonEffects() {
		for (Effect effect : abnormalEffectMap.values()) {
			if (effect.isPetOrderUnSummonEffect()) {
				effect.endEffect();
				abnormalEffectMap.remove(effect.getStack());
			}
		}
	}

	/**
	 * Removes Paralyze effects from owner.
	 * 
	 */
	public void removeParalyzeEffects() {
		for (Effect effect : abnormalEffectMap.values()) {
			if (effect.isParalyzeEffect()) {
				effect.endEffect();
				abnormalEffectMap.remove(effect.getStack());
			}
		}
	}
	
	/**
	 * Removes Stun effects from owner.
	 * 
	 */
	public void removeStunEffects() {
		for (Effect effect : abnormalEffectMap.values()) {
			if (effect.isStunEffect()) {
				effect.endEffect();
				abnormalEffectMap.remove(effect.getStack());
			}
		}
	}
	
	public void removeResurrectEffects() {
		for (Effect effect : abnormalEffectMap.values()) {
			if (effect.getSkillTemplate().getEffects() != null) {
				if(effect.getSkillTemplate().getEffects().isRebirth() || effect.getSkillTemplate().getEffects().isResurrect()) {
					effect.endEffect();
					abnormalEffectMap.remove(effect.getStack());
				}	
			}
		}
	}
	
	/**
	 * Removes Transform effects from owner.
	 * for more info see TransformEffect
	 * it doesnt remove Avatar transforms (TODO find out on retail)
	 * 
	 */
	public void removeTransformEffects() {
		for (Effect effect : abnormalEffectMap.values()) {
			for (EffectTemplate et : effect.getEffectTemplates()) {
				if (et instanceof TransformEffect	&&
						((TransformEffect)et).getTransformType() != TransformType.AVATAR) {
					effect.endEffect();
					abnormalEffectMap.remove(effect.getStack());
				}
			}
		}
	}

	/**
	 * Removes all effects by given target slot
	 *
	 * @see TargetSlot
	 * @param targetSlot
	 */
	public void removeAbnormalEffectsByTargetSlot(SkillTargetSlot targetSlot) {
		this.removeByDispelEffect(DispelType.SLOTTYPE, targetSlot.toString(), 255, 100, 100);
	}

	/**
	 * 
	 * @param dispelType
	 * @param value
	 * @param count
	 * @param dispelLevel
	 * @param power
	 */
	public void removeByDispelEffect(DispelType dispelType, String value, int count, int dispelLevel, int power) {
		int effectId = 0;
		EffectType effectType = null;
		SkillTargetSlot skillTargetSlot = null;
		switch (dispelType) {
			case EFFECTID:
			case EFFECTIDRANGE:
				effectId = Integer.parseInt(value);
				break;
			case EFFECTTYPE:
				effectType = EffectType.valueOf(value);
				break;
			case SLOTTYPE:
				skillTargetSlot = SkillTargetSlot.valueOf(value);
				break;
		}
		// abnormalEffectMap
		for (Effect effect : abnormalEffectMap.values()) {
			// check count
			if (count == 0)
				break;
			switch (dispelType) {
				case EFFECTID:
				case EFFECTIDRANGE:
					if (!effect.containsEffectId(effectId))
						continue;
					break;
				case EFFECTTYPE:
					if (effectType == EffectType.SNARE && effect.getSkillName().equalsIgnoreCase("Aerial Fury")) {
						// check dispel level
						if (effect.getReqDispelLevel() > dispelLevel) {
							continue;
						}
						if (removePower(effect, power)) {
							effect.endEffect();
							abnormalEffectMap.remove(effect.getStack());
						}
						// decrease count
						count--;
					}
					else if (!effect.getSkillTemplate().getEffects().isEffectTypePresent(effectType)) {
						continue;
					}
					if (effectType.equals(EffectType.STUN) && effect.getSkillId() == 11904) { // avatar skill irremovable by Remove Shock TODO: logic
						continue;
					}
					break;
				case SLOTTYPE:
					if (effect.getTargetSlot() != skillTargetSlot.ordinal())
						continue;
					break;
			}
			// check dispel level
			if (effect.getReqDispelLevel() > dispelLevel)
				continue;

			if (removePower(effect, power)) {
				effect.endEffect();
				abnormalEffectMap.remove(effect.getStack());
			}
			// decrease count
			count--;
		}
		// noshowEffects
		for (Effect effect : noshowEffects.values()) {
			// check count
			if (count == 0)
				break;
			switch (dispelType) {
				case EFFECTID:
				case EFFECTIDRANGE:
					if (!effect.containsEffectId(effectId))
						continue;
					break;
				case EFFECTTYPE:
					if (!effect.getSkillTemplate().getEffects().isEffectTypePresent(effectType))
						continue;
					if (effectType.equals(EffectType.STUN) && effect.getSkillId() == 11904) { // avatar skill irremovable by Remove Shock TODO: logic
						continue;
					}
					break;
				case SLOTTYPE:
					if (effect.getTargetSlot() != skillTargetSlot.ordinal())
						continue;
					break;
			}
			// check dispel level
			if (effect.getReqDispelLevel() > dispelLevel)
				continue;

			if (removePower(effect, power)) {
				effect.endEffect();
				noshowEffects.remove(effect.getStack());
			}
			// decrease count
			count--;
		}
	}

	/**
	 * Method used to calculate number of effects of given dispelcategory, targetslot and dispelLevel
	 * used only in DispelBuffCounterAtk, therefore rest of cases are skipped
	 * @param dispelCat
	 * @param targetSlot
	 * @param dispelLevel
	 * @return
	 */
	public int calculateNumberOfEffects(int dispelLevel) {
		int number = 0;
		
		for (Effect effect : abnormalEffectMap.values()) {
			DispelCategoryType dispelCat = effect.getDispelCategory();
			SkillTargetSlot tragetSlot = effect.getSkillTemplate().getTargetSlot();
			//effects with duration 86400000 cant be dispelled
			//TODO recheck
			if (effect.getDuration() >= 86400000 && !removebleEffect(effect))
				continue;
			
			if (effect.isSanctuaryEffect())
				continue;
			
			//check for targetslot, effects with target slot higher or equal to 2 cant be removed (ex. skillId: 11885)
			if (tragetSlot != SkillTargetSlot.BUFF && (tragetSlot != SkillTargetSlot.DEBUFF && dispelCat != DispelCategoryType.ALL) || effect.getTargetSlotLevel() >= 2)
				continue;

			switch (dispelCat) {
				case ALL:
				case BUFF://DispelBuffCounterAtkEffect
					if (effect.getReqDispelLevel() <= dispelLevel)
						number++;
					break;
				default:
					break;
			}
		}
					
		return number;
	}
	
	public void removeEffectByDispelCat(DispelCategoryType dispelCat, SkillTargetSlot targetSlot, int count, int dispelLevel, int power, boolean itemTriggered) {
		for (Effect effect : abnormalEffectMap.values()) {
			if (count == 0)
				break;
			//effects with duration 86400000 cant be dispelled
			//TODO recheck
			if (effect.getDuration() >= 86400000 && !removebleEffect(effect)) {
				continue;
			}
			
			if (effect.isSanctuaryEffect())
				continue;

			//check for targetslot, effects with target slot level higher or equal to 2 cant be removed (ex. skillId: 11885)
			if (effect.getTargetSlot() != targetSlot.ordinal() || effect.getTargetSlotLevel() >= 2)
				continue;

			boolean remove = false;
			switch (dispelCat) {
				case ALL://DispelDebuffEffect
					if ((effect.getDispelCategory() == DispelCategoryType.ALL
						|| effect.getDispelCategory() == DispelCategoryType.DEBUFF_MENTAL
						|| effect.getDispelCategory() == DispelCategoryType.DEBUFF_PHYSICAL)
						&& effect.getReqDispelLevel() <= dispelLevel)
						remove = true;
					break;
				case DEBUFF_MENTAL://DispelDebuffMentalEffect
					if ((effect.getDispelCategory() == DispelCategoryType.ALL
						|| effect.getDispelCategory() == DispelCategoryType.DEBUFF_MENTAL)
						&& effect.getReqDispelLevel() <= dispelLevel)
						remove = true;
					break;
				case DEBUFF_PHYSICAL://DispelDebuffPhysicalEffect
					if ((effect.getDispelCategory() == DispelCategoryType.ALL
						|| effect.getDispelCategory() == DispelCategoryType.DEBUFF_PHYSICAL)
						&& effect.getReqDispelLevel() <= dispelLevel)
						remove = true;
					break;
				case BUFF://DispelBuffEffect or DispelBuffCounterAtkEffect
					if (effect.getDispelCategory() == DispelCategoryType.BUFF
						&& effect.getReqDispelLevel() <= dispelLevel)
						remove = true;
					break;
				case STUN:
					if (effect.getDispelCategory() == DispelCategoryType.STUN)
						remove = true;
					break;
				case NPC_BUFF://DispelNpcBuff
					if (effect.getDispelCategory() == DispelCategoryType.NPC_BUFF)
						remove = true;
					break;
				case NPC_DEBUFF_PHYSICAL://DispelNpcDebuff
					if (effect.getDispelCategory() == DispelCategoryType.NPC_DEBUFF_PHYSICAL)
						remove = true;
					break;
				default:
					break;
			}

			if (remove) {
				if (removePower(effect, power)) {
					effect.endEffect();
					abnormalEffectMap.remove(effect.getStack());
				}
				else if (owner instanceof Player) {
					PacketSendUtility.sendPacket((Player)owner, SM_SYSTEM_MESSAGE.STR_MSG_NOT_ENOUGH_DISPELCOUNT);
					count++;
					power += 10;
				}
				count--;
			}
			else if (owner instanceof Player)
				PacketSendUtility.sendPacket((Player)owner, SM_SYSTEM_MESSAGE.STR_MSG_NOT_ENOUGH_DISPELLEVEL);
		}
	}
	
	private int removeEffectByTargetSlot(int count, SkillTargetSlot targetSlot, int dispelLevel, int power) {
		for (Effect effect : abnormalEffectMap.values()) {
			SkillTargetSlot ts = effect.getSkillTemplate().getTargetSlot();
			DispelCategoryType dispelCat = effect.getDispelCategory();
			if (ts == targetSlot) {
				if (count == 0)
					break;
				
				if (effect.getDuration() >= 86400000 && !removebleEffect(effect)) {
					continue;
				}
				
				if (effect.isSanctuaryEffect())
					continue;

				if (effect.getTargetSlotLevel() >= 2)
					continue;
				
				boolean remove = false;
				switch (dispelCat) {
					case ALL:
					case BUFF:
						if (effect.getReqDispelLevel() <= dispelLevel)
							remove = true;
						break;
					default:
						break;
				}

				if (remove) {
					if (removePower(effect, power)) {
						effect.endEffect();
						abnormalEffectMap.remove(effect.getStack());
						count--;
					}
					else if (effect.getEffector() instanceof Player)
						PacketSendUtility.sendPacket((Player)effect.getEffector(), SM_SYSTEM_MESSAGE.STR_MSG_NOT_ENOUGH_DISPELCOUNT);
					
				}
				else if (effect.getEffector() instanceof Player)
					PacketSendUtility.sendPacket((Player)effect.getEffector(), SM_SYSTEM_MESSAGE.STR_MSG_NOT_ENOUGH_DISPELLEVEL);
				
			}
			
		}
		return count;
	}
	
	
	public void dispelBuffCounterAtkEffect(int count, int dispelLevel, int power) {
		int i = count;
		i = removeEffectByTargetSlot(i, SkillTargetSlot.BUFF, dispelLevel, power);
		removeEffectByTargetSlot(i, SkillTargetSlot.DEBUFF, dispelLevel, power);	
	}
		
	//TODO this should be removed
	private boolean removebleEffect(Effect effect) {
		int skillId = effect.getSkillId();
		switch (skillId) {
			case 20941:
			case 20942:
			case 19370:
			case 19371:
			case 19372:
			case 20530:
			case 20531:
			case 19345:
			case 19346:
			case 21438:
			case 21121:
			case 21124:
				//TODO
				return true;
			default:
				return false;
		}
	}
	
	private boolean removePower(Effect effect, int power) {
		int effectPower = effect.removePower(power);
		
		if (effectPower <= 0)
			return true;
		else
			return false;
	}

	/**
	 * Removes the effect by skillid.
	 * 
	 * @param skillid
	 */
	public void removePassiveEffect(int skillid) {
		for (Effect effect : passiveEffectMap.values()) {
			if (effect.getSkillId() == skillid) {
				effect.endEffect();
			}
		}
	}

	/**
	 * @param skillid
	 */
	public void removeNoshowEffect(int skillid) {
		for (Effect effect : noshowEffects.values()) {
			if (effect.getSkillId() == skillid) {
				effect.endEffect();
			}
		}
	}

	/**
	 * Removes all effects from controllers and ends them appropriately Passive effect will not be removed
	 */
	public void removeAllEffects() {
		this.removeAllEffects(false);
	}

	public void removeAllEffects(boolean logout) {
		if (!logout) {
			Iterator<Map.Entry<String, Effect>> it = abnormalEffectMap.entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry<String, Effect> entry = it.next();
				//TODO recheck - kecimis
				if (!entry.getValue().getSkillTemplate().isNoRemoveAtDie() && !entry.getValue().isXpBoost()) {
					entry.getValue().endEffect();
					it.remove();
				}
			}

			for (Effect effect : noshowEffects.values()) {
				effect.endEffect();
			}
			noshowEffects.clear();
		}	else {
			//remove all effects on logout
			for (Effect effect : abnormalEffectMap.values()) {
				effect.endEffect();
			}
			abnormalEffectMap.clear();
			for (Effect effect : noshowEffects.values()) {
				effect.endEffect();
			}
			noshowEffects.clear();
			for (Effect effect : passiveEffectMap.values()) {
				effect.endEffect();
			}
			passiveEffectMap.clear();
		}
	}
	
	public void removeNoEventEffects() {
		for (Effect effect : abnormalEffectMap.values()) {
			if (effect.getNoRemoveType() == 0) {
				effect.endEffect();
				abnormalEffectMap.remove(effect.getStack());
			}
		}
	}

	/**
	 * Return true if skillId is present among creature's abnormals
	 */
	public boolean isAbnormalPresentBySkillId(int skillId) {
		for (Effect effect : abnormalEffectMap.values()) {
			if (effect.getSkillId() == skillId)
				return true;
		}
		return false;
	}

	public boolean isNoshowPresentBySkillId(int skillId) {
		for (Effect effect : noshowEffects.values()) {
			if (effect.getSkillId() == skillId)
				return true;
		}
		return false;
	}

	public boolean isPassivePresentBySkillId(int skillId) {
		for (Effect effect : passiveEffectMap.values()) {
			if (effect.getSkillId() == skillId)
				return true;
		}
		return false;
	}

	/**
	 * return true if creature is under Fear effect
	 */
	public boolean isUnderFear() {
		return isAbnormalSet(AbnormalState.FEAR);
	}

	public void updatePlayerEffectIcons(Effect effect) {
	}

	public void updatePlayerEffectIconsImpl() {
	}

	/**
	 * @return copy of anbornals list
	 */
	public List<Effect> getAbnormalEffects() {
		List<Effect> effects = new ArrayList<Effect>();
		Iterator<Effect> iterator = iterator();
		while (iterator.hasNext()) {
			Effect effect = iterator.next();
			if (effect != null)
				effects.add(effect);
		}
		return effects;
	}
	
	/**
	 * @return list of effects to display as top icons
	 */
	public Collection<Effect> getAbnormalEffectsToTargetSlot(final int slot) {
		return Collections2.filter(abnormalEffectMap.values(), new Predicate<Effect>() {

			@Override
			public boolean apply(Effect effect) {
				return effect.getTargetSlotEnum().getId() == slot;
			}
		});
	}

	/**
	 * @return list of effects to display as top icons
	 */
	public Collection<Effect> getAbnormalEffectsToShow() {
		return Collections2.filter(abnormalEffectMap.values(), new Predicate<Effect>() {

			@Override
			public boolean apply(Effect effect) {
				return effect.getSkillTemplate().getTargetSlot() != SkillTargetSlot.NOSHOW;
			}
		});
	}
	
	public Collection<Effect> getChantEffects() {
		return Collections2.filter(abnormalEffectMap.values(), new Predicate<Effect>() {

			@Override
			public boolean apply(Effect effect) {
				return effect.isChant();
			}
		});
	}
	
	public Collection<Effect> getAuraEffects() {
		return Collections2.filter(this.noshowEffects.values(), new Predicate<Effect>() {

			@Override
			public boolean apply(Effect effect) {
				return effect.getSkillSubType() == SkillSubType.CHANT;
			}
		});
	}
	/**
	 * returns toggle noshow effects that are not auras
	 * @return
	 */
	public Collection<Effect> getNoShowToggleEffects() {
		return Collections2.filter(this.noshowEffects.values(), new Predicate<Effect>() {

			@Override
			public boolean apply(Effect effect) {
				return effect.getSkillSubType() != SkillSubType.CHANT;
			}
		});
	}

	/**
	 * ABNORMAL EFFECTS
	 */

	public void setAbnormal(int mask) {
		owner.getObserveController().notifyAbnormalSettedObservers(AbnormalState.getStateById(mask));
		abnormals |= mask;
		
		//TODO move to observer?
		//if player is sitting when setting certain abnormal states, he is forcefully made to stand up
		if (owner instanceof Player)  {
			Player player = (Player) owner;
			if (owner.isInState(CreatureState.RESTING)) {
				if (this.isInAnyAbnormalState(AbnormalState.AUTOMATICALLY_STANDUP)) {
					player.unsetState(CreatureState.RESTING);
					PacketSendUtility.broadcastPacket(player, new SM_EMOTION(player, EmotionType.STAND), true);
				}
			}
		}
	}

	public void unsetAbnormal(int mask) {
		int count = 0;
		for (Effect effect : abnormalEffectMap.values()) {
			if ((effect.getAbnormals() & mask) == mask)
				count++;
		}
		if (count <= 1)
			abnormals &= ~mask;
	}

	/**
	 * Used for checking unique abnormal states
	 * 
	 * @param id
	 * @return
	 */
	public boolean isAbnormalSet(AbnormalState id) {
		return (abnormals & id.getId()) == id.getId();
	}

	/**
	 * Used for compound abnormal state checks
	 * 
	 * @param id
	 * @return
	 */
	public boolean isAbnormalState(AbnormalState id) {
		 if (id == AbnormalState.BUFF)
	      return abnormals == 0;
		 return (abnormals & id.getId()) == id.getId();
	}
	
	public boolean isInAnyAbnormalState(AbnormalState id) {
	  if (id == AbnormalState.BUFF)
	      return abnormals == 0;
	   return (abnormals & id.getId()) != 0;
	}

	public int getAbnormals() {
		return abnormals;
	}

	/**
	 * @return
	 */
	public Iterator<Effect> iterator() {
		return abnormalEffectMap.values().iterator();
	}

	public boolean isEmpty(){
		return abnormalEffectMap.isEmpty();
	}
	
	public void checkEffectCooldownId(Effect effect) {
		Collection<Effect> effects = this.getAbnormalEffectsToShow();
		int delayId = effect.getSkillTemplate().getCooldownId();
		int rDelay = 0;
		int size = 0;
		if (delayId == 1)
			return;

		switch (delayId) {
			case 273:
			case 353:
				size = 2;
				break;
			case 6:
				size = 10;
				break;
		}
		rDelay = delayId;
		
		if(delayId == rDelay && effects.size() >= size){
			int i = 0;
			Effect toRemove = null;
			Iterator<Effect> iter2 = effects.iterator();
			while(iter2.hasNext()){
				Effect nextEffect = iter2.next();
				if (nextEffect.getSkillTemplate().getCooldownId() == rDelay
					&& nextEffect.getTargetSlot() == effect.getTargetSlot()){
					i++;
					if(toRemove == null)
						toRemove = nextEffect;
				}
			}
			if(i >= size && toRemove != null) {
				toRemove.endEffect();
			}
		}
		
		// archer buffs
		if (isArcherBuff(effect.getSkillTemplate().getCooldownId())) {
			Iterator<Effect> iter2 = effects.iterator();
			int count = 0;
			Effect toRemove = null;
			while (iter2.hasNext()) {
				Effect nextEffect = iter2.next();
				if (isArcherBuff(nextEffect.getSkillTemplate().getCooldownId())) {
					count++;
					if (toRemove == null) {
						toRemove = nextEffect;
						continue;
					}
				}
				if (count >= 2) {
					toRemove.endEffect();
					break;
				}
			}
		}
	}
	
	private boolean isArcherBuff(int cooldownId) {
		switch(cooldownId) {
			case 2005:// Dodging I
			case 2020:// Dodging
			case 2022:// Focused Shots
			case 2024:// Aiming
			case 2026:// Bestial Fury
			case 2028:// Hunter's Eye
			case 2030:// Strong Shots
				return true;
			default:
				return false;
		}
	}
	
	private boolean checkExtraEffect(Effect nextEffect) {
		Map<String, Effect> mapToUpdate = getMapForEffect(nextEffect);
		for (Effect effect : mapToUpdate.values()) {
			if (nextEffect.getDispelCategory() == DispelCategoryType.EXTRA) {
				if (effect.getDispelCategory() == DispelCategoryType.EXTRA) {
					effect.endEffect();
					return true;
				}
			}
		}
		return false;
	}
	
	public boolean searchConflict(Effect nextEffect) {
		Map<String, Effect> mapToUpdate = getMapForAllEffect();
		if (checkExtraEffect(nextEffect))
			return false;
		for (Effect effect : mapToUpdate.values()) {
			boolean endEffect = false;
			if (effect.getSkillSubType().equals(nextEffect.getSkillSubType()) || (effect.getTargetSlotEnum().equals(nextEffect.getTargetSlotEnum()) && effect.getSkillTemplate().getSkillCategory().equals(nextEffect.getSkillTemplate().getSkillCategory()))) {
				for (EffectTemplate et : effect.getEffectTemplates()) {
					if (et.getEffectid() == 0)
						continue;
					for (EffectTemplate et2 : nextEffect.getEffectTemplates()) {
						if (et2.getEffectid() == 0)
							continue;
						if (nextEffect.isPreEffectProbSuccess(et2.getPosition())) {
							if (et.getEffectid() == et2.getEffectid()) {
								if(isDpEffect(nextEffect) && !isDpEffect(effect)) {
									continue;
								}
								if(!isDpEffect(nextEffect) && isDpEffect(effect)) {
									continue;
								}
								if (nextEffect.getTargetSlotEnum() != SkillTargetSlot.DEBUFF && effect.getTargetSlotEnum() != SkillTargetSlot.DEBUFF) {
									if (et.getBasicLvl() > et2.getBasicLvl()) {
										if (nextEffect.getEffectTemplates().size() == nextEffect.getSuccessEffect().size())
											nextEffect.setEffectResult(EffectResult.CONFLICT);
										if (nextEffect.isToggle()) {
											nextEffect.getSkill().setSkillConflict(true);
										}
										return true;
									}
									if (et.getBasicLvl() == et2.getBasicLvl()) {
										if (effect.getTargetSlotEnum().equals(nextEffect.getTargetSlotEnum())) {
											endEffect = true;
										}
									}
									else {
										endEffect = true;
									}
								}
								else {
									if ((effect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.SLEEP) && nextEffect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.SLEEP))
										|| (effect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.FEAR) && nextEffect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.FEAR))
										|| (effect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.SNARE) && nextEffect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.SNARE))
										|| (effect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.SLOW) && nextEffect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.SLOW))
										|| (effect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.ROOT) && nextEffect.getSkillTemplate().getEffects().isEffectTypePresent(EffectType.ROOT))) {
										endEffect = true;
										
									}
									else if (et.getElement() == et2.getElement()) {
										if (et.getBasicLvl() <= et2.getBasicLvl()) {
											endEffect = true;
										}
										else {
											return true;
										}
									}
									else if (et.getElement().getElementId() <= et2.getElement().getElementId()) {
										endEffect = true;
									}
									else {
										return true;
									}
								}
							}
						}
					}
				}
				if (endEffect) {
					effect.endEffect(false, false);
				}
			}
		}
		return false;
	}

	public void removeToogleSkills() {
		for (Effect effect : noshowEffects.values()) {
			effect.endEffect();
		}
		noshowEffects.clear();
	}

	
	public long getLastSleep() {
		return lastSleep;
	}
	
	public void setLastSleep(long lastSleep) {
		this.lastSleep = lastSleep;
	}
	
	public Map<EffectsContainer, Integer> getLoadEffectMap() {
		return loadEffectMap;
	}

	public void setLoadEffectMap(Map<EffectsContainer, Integer> loadEffectMap) {
		this.loadEffectMap = loadEffectMap;
	}
	
	public void refreshAbnormalCounterTime(AbnormalProtectionType type, int time) {
		lock.lock();
		try {
			Future<?> task = abnormalСounter.get(type);
			if (task != null && !task.isCancelled()) {
				task.cancel(true);
				task = null;
				abnormalСounter.remove(type);
			}
			task = ThreadPoolManager.getInstance().schedule(() -> abnormalСount.put(type, 0), time);
			abnormalСounter.put(type, task);
		} 
		finally {
			lock.unlock();
		}
	}
	
	/**
	 * @return the abnormalСount
	 */
	public Map<AbnormalProtectionType, Integer> getAbnormalСount() {
		return abnormalСount;
	}

	/**
	 * @return the abnormalСounter
	 */
	public Map<AbnormalProtectionType, Future<?>> getAbnormalСounter() {
		return abnormalСounter;
	}
	
	private boolean isDpEffect(Effect effect) {
		return effect.getSkillTemplate().getStartconditions() != null && effect.getSkillTemplate().getDpCondition() != null;

	}
	
	public void removeSleepEffects() {
		for (Effect effect : abnormalEffectMap.values()) {
			if (effect.isSleepEffect()) {
				effect.endEffect();
				abnormalEffectMap.remove(effect.getStack());
			}
		}
	}

}
	