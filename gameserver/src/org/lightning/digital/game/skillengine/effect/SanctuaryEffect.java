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

import org.lightning.digital.game.skillengine.model.Effect;


/**
 * @author kecimis
 * @modified Cheatkiller, add AbnormalState
 */
public class SanctuaryEffect extends EffectTemplate {

	/* (non-Javadoc)
	 * @see com.aionemu.gameserver.skillengine.effect.EffectTemplate#applyEffect(com.aionemu.gameserver.skillengine.model.Effect)
	 */
	@Override
	public void applyEffect(Effect effect) {
		effect.addToEffectedController();
		if (effect.getEffector().equals(effect.getEffected()))
		effect.getEffected().setTarget(effect.getEffected());
	}
	
	@Override
	public void startEffect(Effect effect) {
		effect.setAbnormal(AbnormalState.SANCTUARY.getId());
		effect.getEffected().getEffectController().setAbnormal(AbnormalState.SANCTUARY.getId());
	}

	@Override
	public void endEffect(Effect effect) {
		effect.getEffected().getEffectController().unsetAbnormal(AbnormalState.SANCTUARY.getId());
	}
}
