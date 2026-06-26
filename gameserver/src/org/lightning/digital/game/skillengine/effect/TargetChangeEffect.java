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

import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_TARGET_SELECTED;
import org.lightning.digital.game.network.aion.serverpackets.SM_TARGET_UPDATE;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.utils.PacketSendUtility;

import com.aionemu.commons.utils.Rnd;

/**
 * @author Bobobear
 * @edit Cheatkiller
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "TargetChangeEffect")
public class TargetChangeEffect extends EffectTemplate {

	@Override
	public void applyEffect(Effect effect) {
		Creature effected = effect.getEffected();
        Creature effector = effect.getEffector();
        if (Rnd.get(100) <= preEffectProb) {
        	 switch (delta) {
             case 1:
             	 // target to effector
                  if (effected instanceof Player && effector instanceof Player) {
                 	 effected.setTarget(effector);
                      PacketSendUtility.sendPacket((Player) effected, new SM_TARGET_SELECTED((Player) effected));
                      PacketSendUtility.broadcastPacket(effected, new SM_TARGET_UPDATE((Player) effected));
                  }
                 break;
             default:
             	// to remove all targets target 
                 if (effected instanceof Player && effector instanceof Player) {
                  	 effected.getController().cancelCurrentSkill();
                     effect.getEffected().setTarget(null);
                     PacketSendUtility.sendPacket((Player) effected, new SM_TARGET_SELECTED((Player) effected));
                     PacketSendUtility.broadcastPacket(effected, new SM_TARGET_UPDATE((Player) effected));
                 }
             	break;
        	 }
        }
	}
}
