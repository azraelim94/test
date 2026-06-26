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
package org.lightning.digital.game.handlers.ai;

import org.lightning.digital.game.engines.ai.AIName;
import org.lightning.digital.game.model.CreatureType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_CUSTOM_SETTINGS;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.knownlist.Visitor;

/**
 * @author Cheatkiller
 *
 */
@AIName("neutralguard")
public class NeutralGuardAI2 extends AggressiveNpcAI2 {

   @Override
   protected void handleBackHome() {
	  super.handleBackHome();
	  changeType(CreatureType.SUPPORT);
   }

   @Override
   public void creatureNeedsHelp(Creature attacker) {
	  if (MathUtil.isIn3dRange(attacker, getOwner(), 20) && getOwner().getType(attacker) != CreatureType.AGGRESSIVE.getId() && attacker.getTarget() instanceof Player) {
		 changeType(CreatureType.AGGRESSIVE);
		 getOwner().getAggroList().addHate(attacker, 1000);
	  }
   }

   private void changeType(final CreatureType type) {
	  getOwner().setNpcType(type.getId());
	  getKnownList().doOnAllPlayers(new Visitor<Player>() {

		 @Override
		 public void visit(Player player) {
			PacketSendUtility.sendPacket(player, new SM_CUSTOM_SETTINGS(getOwner().getObjectId(), 0, type.getId(), 0));
		 }
	  });
   }
}
