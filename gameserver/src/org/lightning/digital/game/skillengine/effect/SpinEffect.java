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
package org.lightning.digital.game.skillengine.effect;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.network.aion.serverpackets.SM_FORCED_MOVE;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.SpellStatus;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SpinEffect")
public class SpinEffect extends EffectTemplate {

   @Override
   public void applyEffect(Effect effect) {
		 effect.addToEffectedController();
   }

   @Override
   public void calculate(Effect effect) {
	  final Creature effected = effect.getEffected();
	  if (effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.PULLED) 
			  || effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.SPIN)
			  || effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.OPENAERIAL)
			  || effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.STUMBLE)
			  || effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.STAGGER))
		 return;
	  byte h = effected.getHeading();
	  float headToDegr = MathUtil.convertHeadingToDegree(h);

	  h = MathUtil.convertDegreeToHeading(headToDegr - 180);
	  
	  if (super.calculate(effect, StatEnum.SPIN_RESISTANCE, SpellStatus.SPIN)) {
		  World.getInstance().updatePosition(effected, effected.getX(), effected.getY(), effected.getZ(), h, false);
	  }
   }

	@Override
	public void startEffect(Effect effect) {
		final Creature effected = effect.getEffected();
		effected.getController().cancelCurrentSkill();
		effect.getEffected().getEffectController().removeParalyzeEffects();
		effected.getEffectController().removeStunEffects();
		PacketSendUtility.broadcastPacketAndReceive(effected, new SM_FORCED_MOVE(effect.getEffector(), effected.getObjectId(), effected.getX(), effected.getY(), effected.getZ()));
		effected.getEffectController().setAbnormal(AbnormalState.SPIN.getId());
		effect.setAbnormal(AbnormalState.SPIN.getId());
	}

   @Override
   public void endEffect(Effect effect) {
	  effect.getEffected().getEffectController().unsetAbnormal(AbnormalState.SPIN.getId());
   }
}
