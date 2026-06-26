/*
 * This file is part of aion-unique <www.aion-unique.com>.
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
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.Collection;

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.skillengine.model.Effect;

/**
 * @author ATracer
 */
public class SM_ABNORMAL_EFFECT extends AionServerPacket {

	private Creature effected;
	private int effectType = 1;// 1: creature 2: effected is player
	private int abnormals;
	private Collection<Effect> filtered;
	private int slot;

	public SM_ABNORMAL_EFFECT(Creature effected, int abnormals, Collection<Effect> effects, int slot) {
		this.abnormals = abnormals;
		this.effected = effected;
		this.filtered = effects;
		this.slot = slot;
		
		if (effected instanceof Player)
			effectType = 2;
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeD(effected.getObjectId());
		writeC(effectType); //unk
		writeD(0); // TODO time
		writeD(abnormals); // unk
		writeD(0); // unk
		writeC(slot); // 4.5
		writeH(filtered.size()); // effects size

		for (Effect effect : filtered) {
			switch(effectType) {
				case 2:
					writeD(effect.getEffectorId());
				case 1:
					writeH(effect.getSkillId());
					writeC(effect.getSkillLevel());
					writeC(effect.getTargetSlot());
					writeD(effect.getRemainingTime());
					break;
				default:
					writeH(effect.getSkillId());
					writeC(effect.getSkillLevel());
			}
		}
	}
}
