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
package org.lightning.digital.game.controllers.observer;

import java.util.List;

import org.lightning.digital.game.controllers.attack.AttackResult;
import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.summons.SummonMode;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.LOG;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATTACK_STATUS.TYPE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.skillengine.SkillEngine;
import org.lightning.digital.game.skillengine.effect.EffectTemplate;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.HealType;
import org.lightning.digital.game.skillengine.model.HitType;
import org.lightning.digital.game.skillengine.model.ShieldType;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.aionemu.commons.utils.Rnd;

/**
 * @author ATracer modified by Sippolo, kecimis, Luzien
 */
public class AttackShieldObserver extends AttackCalcObserver {


	private int hit;
	private int totalHit;
	private boolean hitPercent;
	private boolean totalHitPercent;
	private Effect effect;
	private HitType hitType;
	private ShieldType shieldType;
	private int probability = 100;
	private int minradius = 0;
	private int maxradius =  100;
	private HealType healType = null;
	private int effectorDamage;
	private int mpValue;
	
	private boolean totalHitPercentSet = false;

	/**
	 * @param percent
	 * @param value
	 * @param status
	 */
	public AttackShieldObserver(int hit, int totalHit, boolean percent, Effect effect, HitType type, ShieldType shieldType,
		int probability) {
		this(hit, totalHit, percent, false, effect, type, shieldType, probability, 0, 100, null, 0, 0);
	}
	
	public AttackShieldObserver(int hit, int totalHit, boolean percent, Effect effect, HitType type, ShieldType shieldType,
		int probability, int mpValue) {
		this(hit, totalHit, percent, false, effect, type, shieldType, probability, 0, 100, null, 0, mpValue);
	}
	
	public AttackShieldObserver(int hit, int effectorDamage, int totalHit, boolean percent, Effect effect, HitType type, ShieldType shieldType,
		int probability) {
		this(hit, totalHit, percent, false, effect, type, shieldType, probability, 0, 100, null, effectorDamage, 0);
	}

	public AttackShieldObserver(int hit, int totalHit, boolean hitPercent, boolean totalHitPercent, Effect effect,
		HitType type, ShieldType shieldType, int probability, int minradius, int maxradius, HealType healType, int effectorDamage, int mpValue) {
		this.hit = hit;
		this.totalHit = totalHit;// total absorbed dmg for shield, percentage for reflector
		this.effect = effect;
		this.hitPercent = hitPercent;
		this.totalHitPercent = totalHitPercent;
		this.hitType = type;
		this.shieldType = shieldType;
		this.probability = probability;
		this.minradius = minradius;// only for reflector
		this.maxradius = maxradius;// only for reflector
		this.healType = healType;// only for convertheal
		this.effectorDamage = effectorDamage;// only for protect
		this.mpValue = mpValue;
	}

	@Override
	public void checkShield(List<AttackResult> attackList, Effect attackerEffect, Creature attacker) {
		for (AttackResult attackResult : attackList) {
			
			if (AttackStatus.getBaseStatus(attackResult.getAttackStatus()) == AttackStatus.DODGE
					|| AttackStatus.getBaseStatus(attackResult.getAttackStatus()) == AttackStatus.RESIST
					|| (attackerEffect != null && attackerEffect.isProvoker())) {
					continue;
			}
			
			if (this.hitType != HitType.EVERYHIT && this.hitType != HitType.SKILL) {
				if ((attackResult.getDamageType() != null) && (attackResult.getDamageType() != this.hitType)) {
					continue;
				}
			}

			if (this.hitType == HitType.SKILL && attackerEffect == null) {
				continue;
			}
			
			if(Rnd.get(0, 100) > probability) {
				continue;
			}
				
			//shield type 2 or 16, normal shield, MP
			if (shieldType == ShieldType.NORMAL || shieldType == ShieldType.MPSHIELD) {
				int damage = attackResult.getDamage();

				int absorbedDamage = 0;
				if (hitPercent)
					absorbedDamage = damage * hit / 100;
				else
					absorbedDamage = damage >= hit ? hit : damage;

				absorbedDamage = absorbedDamage >= totalHit ? totalHit : absorbedDamage;
				totalHit -= absorbedDamage;

				if (absorbedDamage > 0)
					attackResult.setShieldType(shieldType.getId());
				attackResult.setDamage(damage - absorbedDamage);

				//dont launch subeffect if damage is fully absorbed
				if (absorbedDamage >= damage && !isPunchShield(attackerEffect))
					attackResult.setLaunchSubEffect(false);
				
				if (mpValue != 0) {
					int mp = (int) (absorbedDamage * 0.01f * mpValue);
					//TODO recheck sm_attack_status
					effect.getEffected().getLifeStats().reduceMp(SM_ATTACK_STATUS.TYPE.USED_MP, mp, 0, SM_ATTACK_STATUS.LOG.REGULAR);
					attackResult.setMpAbsorbed(mp);
					attackResult.setMpShieldSkillId(effect.getSkillId());
				}
				
				if (totalHit <= 0) {
					effect.endEffect();
					return;
				}
			}
			//shield type 1, reflected damage
			else if (shieldType == ShieldType.REFLECTOR) {
				//totalHit is radius
				if (minradius != 0) {
					if(MathUtil.isIn3dRange(attacker, effect.getEffected(), minradius))
						continue;
				}
				if(MathUtil.isIn3dRange(attacker, effect.getEffected(), maxradius)) {
					int reflectedHit = attackResult.getDamage();
                    if (hit > 0 || totalHit > 0) {
                        int reflectedDamage = attackResult.getDamage() * totalHit / 100;
                        reflectedHit = Math.max(reflectedDamage, hit); //percentage of damage, but at least hit value
                    }
					attackResult.setShieldType(shieldType.getId());
					if (attacker instanceof Npc) {
						reflectedHit = attacker.getAi2().modifyDamage(attacker, reflectedHit);
					}
					attackResult.setReflectedDamage(reflectedHit);
					attackResult.setReflectedSkillId(effect.getSkillId());
					if (this.hitType != HitType.SKILL) {
						int dmg =  reflectedHit;
						ThreadPoolManager.getInstance().schedule(() -> attacker.getController().onReflectAttack(effect.getEffected(), dmg), 500);
					}
					else {
						attackResult.setReflectedSkillId(effect.getSkillId());
						attackResult.setReflectedDamage(attackResult.getDamage());
						attacker.getController().onReflectAttack(attacker, attackResult.getDamage());
						attackResult.setDamage(0);
						SkillEngine.getInstance().applyEffectDirectly(attackerEffect.getSkillId(), effect.getEffected(), attacker, 0);
						attackerEffect.getSuccessEffect().clear();
						attackerEffect.setAttackStatus(AttackStatus.NORMALHIT);
						effect.endEffect();
					}
					
					if (effect.getEffected() instanceof Player)
						PacketSendUtility.sendPacket((Player)effect.getEffected(), SM_SYSTEM_MESSAGE.STR_SKILL_PROC_EFFECT_OCCURRED(effect.getSkillTemplate().getNameId()));
				}
				break;
			}
			//shield type 8, protect effect (ex. skillId: 417 Bodyguard I)
			else if (shieldType == ShieldType.PROTECT) {
				//totalHit is radius
				if (effect.getEffector() == null || effect.getEffector().getLifeStats().isAlreadyDead()) {
					effect.endEffect();
					break;
				}
				if (effect.getEffector() instanceof Summon && (((Summon)effect.getEffector()).getMode() == SummonMode.RELEASE || ((Summon)effect.getEffector()).getMaster() == null)) {
					effect.endEffect();
					break;
				}
				
				if(MathUtil.isIn3dRange(effect.getEffector(), effect.getEffected(), totalHit)) {
					int damageProtected = 0;
					int effectorDamage = 0;

					if (hitPercent) {
						damageProtected = ((int)(attackResult.getDamage() * hit * 0.01));
						if (this.effectorDamage == 0)
							this.effectorDamage = 100;
						effectorDamage = ((int)(attackResult.getDamage() * this.effectorDamage * 0.01));
					}
					else
						damageProtected = hit;
					int finalDamage = attackResult.getDamage() - damageProtected;
					attackResult.setDamage((finalDamage <= 0 ? 0 : finalDamage));
					attackResult.setShieldType(shieldType.getId());
					attackResult.setProtectedSkillId(effect.getSkillId());
					attackResult.setProtectedDamage(effectorDamage);
					attackResult.setProtectorId(effect.getEffectorId());
					effect.getEffector().getController().onAttack(attacker, effect.getSkillId(), TYPE.PROTECTDMG, effectorDamage, false, LOG.REGULAR, attackResult.getAttackStatus());
				  //dont launch subeffect if damage is fully absorbed
					if (!isPunchShield(attackerEffect))
						attackResult.setLaunchSubEffect(false);
				}
			}
			//shield type 0, convertHeal
			else if (shieldType == ShieldType.CONVERT) {
				int damage = attackResult.getDamage();

				int absorbedDamage = damage;

				if (totalHitPercent && !totalHitPercentSet) {
					totalHit = (int) (totalHit * 0.01 * effect.getEffected().getGameStats().getHealth().getCurrent());
					totalHitPercentSet = true;
				}

				absorbedDamage = absorbedDamage >= totalHit ? totalHit : absorbedDamage;
				totalHit -= absorbedDamage;

				attackResult.setDamage(damage - absorbedDamage);

				// heal part
				int healValue = 0;
				if (hitPercent)
					healValue = damage * hit / 100;
				else
					healValue = hit;
				
				switch (healType) {
					case HP:
						effect.getEffected().getLifeStats().increaseHp(TYPE.HP, healValue, effect.getSkillId(), LOG.REGULAR);
						break;
					case MP:
						effect.getEffected().getLifeStats().increaseMp(TYPE.HEAL_MP, healValue, effect.getSkillId(), LOG.REGULAR);
						break;
				}
				
			  //dont launch subeffect if damage is fully absorbed
				if (absorbedDamage >= damage && !isPunchShield(attackerEffect))
					attackResult.setLaunchSubEffect(false);

				if (totalHit <= 0) {
					effect.endEffect();
					return;
				}
			}
		}
	}
	
	private boolean isPunchShield(Effect effect) {
		if (effect == null)
			return false;
		for (EffectTemplate template : effect.getEffectTemplates()) {
			if(template.getSubEffect() != null) {
				SkillTemplate skill = DataManager.SKILL_DATA.getSkillTemplate(template.getSubEffect().getSkillId());
				if (skill.isProvoked())
					return true;
			}
		}
		return false;
	}
}
