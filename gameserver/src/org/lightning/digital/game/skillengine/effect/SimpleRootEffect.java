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
package org.lightning.digital.game.skillengine.effect;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.engines.geo.GeoEngine;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.stats.container.StatEnum;
import org.lightning.digital.game.network.aion.serverpackets.SM_FORCED_MOVE;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.SkillMoveType;
import org.lightning.digital.game.skillengine.model.SpellStatus;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

/**
 * @author VladimirZ, @modified Cheatkiller 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SimpleRootEffect")
public class SimpleRootEffect extends EffectTemplate {

	@Override
	public void applyEffect(Effect effect) {
		effect.addToEffectedController();
	}

	@Override
	public void calculate(Effect effect) {
		if (effect.getEffected().getEffectController().isInAnyAbnormalState(AbnormalState.CANT_MOVE_STATE))
			 return;
		
		if (super.calculate(effect, StatEnum.STAGGER_RESISTANCE, SpellStatus.STAGGER)) {
			effect.setSpellStatus(SpellStatus.NONE);
			final Creature effected = effect.getEffected();
			byte heading = effect.getEffector().getHeading();
			effect.setSkillMoveType(SkillMoveType.KNOCKBACK);
			if (effected.getMoveController().isInMove()) {
				World.getInstance().updatePosition(effected, effect.getEffector().getX(), effect.getEffector().getY(), effect.getEffector().getZ(), heading, false);
				effect.setTargetLoc(effect.getEffector().getX(), effect.getEffector().getY(), effect.getEffector().getZ());
			}
			else {
				double radian = Math.toRadians(MathUtil.convertHeadingToDegree(heading));
				float x1 = (float) (Math.cos(radian) * 0.7f);
				float y1 = (float) (Math.sin(radian) * 0.7f);
				float z = effected.getZ();
				if (GeoEngine.getInstance().canSee(effected.getWorldId(), effected.getX(), effected.getY(), z, effected.getX() + x1, effected.getY() + y1, z, 0, effected.getInstanceId())) {
					x1 = effected.getX() + x1;
					y1 = effected.getY() + y1;
					
				}
				else {
					x1 = effected.getX();
					y1 = effected.getY();
				}
				World.getInstance().updatePosition(effected, x1, y1, z, heading, false);
				effect.setTargetLoc(x1, y1, z);
			}
		}
	}

	@Override
	public void startEffect(final Effect effect) {
		final Creature effected = effect.getEffected();
		effect.setAbnormal(AbnormalState.KNOCKBACK.getId());
		effect.getEffected().getEffectController().setAbnormal(AbnormalState.KNOCKBACK.getId());
		PacketSendUtility.broadcastPacketAndReceive(effected, new SM_FORCED_MOVE(effect.getEffector(), effected.getObjectId(), effect.getTargetX(), effect.getTargetY(), effect.getTargetZ()));
			
	}
	
	@Override
	public void endEffect(Effect effect) {
		effect.getEffected().getEffectController().unsetAbnormal(AbnormalState.KNOCKBACK.getId());
	}
}
