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

import org.lightning.digital.game.controllers.effect.EffectController;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.network.aion.serverpackets.SM_FORCED_MOVE;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author Sarynth modified by Wakizashi, Sippolo
 * @modified ViAl
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PulledEffect")
public class PulledEffect extends EffectTemplate {

	@Override
	public void applyEffect(Effect effect) {
		effect.addToEffectedController();
	}
	
	@Override
	public void calculate(Effect effect) {
		final Creature effected = effect.getEffected();
		
		EffectController ec = effected.getEffectController();
		
		if (ec.isAbnormalSet(AbnormalState.PULLED) || 
				ec.isAbnormalSet(AbnormalState.STUMBLE) || 
				ec.isAbnormalSet(AbnormalState.OPENAERIAL) || 
				ec.isAbnormalSet(AbnormalState.SPIN) || 
				ec.isAbnormalSet(AbnormalState.STAGGER))
			return;
		
		super.calculate(effect, StatEnum.PULLED_RESISTANCE, null);
	}

	@Override
	public void startEffect(Effect effect) {
		Creature effected = effect.getEffected();
		effected.getController().cancelCurrentSkill();
		effected.getEffectController().removeStunEffects();
		calcDestPos(effect);
		effected.getEffectController().setAbnormal(AbnormalState.PULLED.getId());
		effect.setAbnormal(AbnormalState.PULLED.getId());
		World.getInstance().updatePosition(effected, effect.getTargetX(), effect.getTargetY(), effect.getTargetZ(), effected.getHeading(), false);
		PacketSendUtility.broadcastPacketAndReceive(effected, new SM_FORCED_MOVE(effect.getEffector(), effected.getObjectId(), effect.getTargetX(), effect.getTargetY(), effect.getTargetZ()));
	}
	
	private void calcDestPos(Effect effect) {
		Creature effector = effect.getEffector();
		double radian = Math.toRadians(MathUtil.convertHeadingToDegree(effector.getHeading()));
		float x1 = (float) (Math.cos(Math.PI + radian) * 1.1F);
		float y1 = (float) (Math.sin(Math.PI + radian) * 1.1F);
		effect.setTargetLoc(effector.getX() + x1, effector.getY() + y1, effector.getZ() + 0.25F);
	}
	
	@Override
	public void endEffect(Effect effect) {
		effect.getEffected().getEffectController().unsetAbnormal(AbnormalState.PULLED.getId());
	}
	
}
