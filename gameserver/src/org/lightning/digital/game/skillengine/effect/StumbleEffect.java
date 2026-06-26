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

import org.lightning.digital.game.model.EmotionType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.gameobjects.state.FlyState;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.network.aion.serverpackets.SM_EMOTION;
import org.lightning.digital.game.network.aion.serverpackets.SM_FORCED_MOVE;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.SkillMoveType;
import org.lightning.digital.game.skillengine.model.SpellStatus;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "StumbleEffect")
public class StumbleEffect extends EffectTemplate {

	@Override
	public void applyEffect(Effect effect) {
		effect.addToEffectedController();
	}

	@Override
	public void calculate(Effect effect) {
		
		if (effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.OPENAERIAL)
				|| effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.PULLED)
				|| effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.STUMBLE)
				|| effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.STAGGER)
				|| effect.getEffected().getEffectController().isAbnormalSet(AbnormalState.SPIN)) {
			return;
			
		}
		
		if (super.calculate(effect, StatEnum.STUMBLE_RESISTANCE, SpellStatus.STUMBLE)) {
			effect.setSkillMoveType(SkillMoveType.DEFAULT);		
		}
	}

	@Override
	public void startEffect(final Effect effect) {
		final Creature effected = effect.getEffected();
		effected.getEffectController().removeParalyzeEffects();
		effected.getEffectController().removeStunEffects();
		effect.setAbnormal(AbnormalState.STUMBLE.getId());
		effect.getEffected().getEffectController().setAbnormal(AbnormalState.STUMBLE.getId());
		effected.getMoveController().abortMove();
		effect.setTargetLoc(effected.getX(), effected.getY(), effected.getZ() + 0.25F);
		World.getInstance().updatePosition(effected, effect.getTargetX(), effect.getTargetY(), effect.getTargetZ(), effected.getHeading(), false);
		PacketSendUtility.broadcastPacketAndReceive(effected, new SM_FORCED_MOVE(effect.getEffector(), effected.getObjectId(), effect.getTargetX(), effect.getTargetY(), effect.getTargetZ()));
		if (effect.getEffected() instanceof Player)  {
			((Player) effect.getEffected()).getFlyController().onStopGliding();
			((Player) effect.getEffected()).unsetFlyState(FlyState.GLIDING);
			effect.getEffected().unsetState(CreatureState.GLIDING);
			PacketSendUtility.broadcastPacket((Player) effect.getEffected(), new SM_EMOTION(effect.getEffected(),
		    EmotionType.STOP_GLIDE, 0, 0), true);
		}
	}
	
	@Override
	public void endEffect(Effect effect) {
		effect.getEffected().getEffectController().unsetAbnormal(AbnormalState.STUMBLE.getId());
	}
}
