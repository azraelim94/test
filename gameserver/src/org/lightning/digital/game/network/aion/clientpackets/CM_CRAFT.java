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
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.configs.main.AntiHackConfig;
import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.craft.CraftService;
import org.lightning.digital.game.services.custom.TranslationService;
import org.lightning.digital.game.utils.MathUtil;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Mr. Poke
 */
public class CM_CRAFT extends AionClientPacket {

	private int unk;
	private int targetTemplateId;
	private int recipeId;
	private int targetObjId;
	@SuppressWarnings("unused")
	private int materialsCount;
	private int craftType;

	/**
	 * @param opcode
	 */
	public CM_CRAFT(int opcode, State state, State... restStates) {
		super(opcode, state, restStates);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected void readImpl() {
		unk = readC();
		targetTemplateId = readD();
		recipeId = readD();
		targetObjId = readD();
		materialsCount = readH();
		craftType = readC();
//		un used
//		for (int i = 0; i < materialsCount; i++) {
//			readD(); // materialId
//			readQ(); // materialCount
//		}
	}

	@Override
	protected void runImpl() {
		Player player = getConnection().getActivePlayer();

		if(player == null || !player.isSpawned())
			return;
		// disallow crafting in shutdown progress..
		if(player.getController().isInShutdownProgress())
			return;
		
		if(!PvpServerConfig.CRAFT_ENABLED) {
			TranslationService.getInstance().sendYellowMessage(player, "Крафт отключен", "Craft disabled");
			return;
		}

		//129 = Morph Substances
		if(unk != 129) {
			VisibleObject staticObject = player.getKnownList().getKnownObjects().get(targetObjId);
			if(staticObject == null || !MathUtil.isIn3dRange(player, staticObject, 10)
					|| staticObject.getObjectTemplate().getTemplateId() != targetTemplateId)
				return;
		}
		
		if(player.getPlayerAccount().isHacked() && !AntiHackConfig.HDD_SERIAL_HACKED_ACCOUNTS_ALLOW_CRAFT_ITEMS) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_L2AUTH_S_KICKED_DOUBLE_LOGIN);
			PacketSendUtility.sendMessage(player, "Account hacking attempt detected. You can't use this function. Please, contact your server support.");
			return;
		}

		CraftService.startCrafting(player, recipeId, targetObjId, craftType);
	}
}
