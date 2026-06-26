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

package org.lightning.digital.game.model.gameobjects;

import java.util.concurrent.atomic.AtomicReference;

import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.model.templates.housing.HousingStorage;
import org.lightning.digital.game.network.aion.serverpackets.SM_OBJECT_USE_UPDATE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author Rolandas
 */
public final class StorageObject extends HouseObject<HousingStorage> {

	private AtomicReference<Player> usingPlayer = new AtomicReference<Player>();

	public StorageObject(House owner, int objId, int templateId) {
		super(owner, objId, templateId);
	}

	@Override
	public void onUse(Player player) {
		if (player.getObjectId() != this.getOwnerHouse().getOwnerId()) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_HOUSING_OBJECT_IS_ONLY_FOR_OWNER_VALID);
			return;
		}
		if (!usingPlayer.compareAndSet(null, player)) {
			return;
		}
		try {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_HOUSING_OBJECT_USE(getObjectTemplate().getNameId()));
			PacketSendUtility.sendPacket(player, new SM_OBJECT_USE_UPDATE(player.getObjectId(), 0, 0, this));
		}
		finally {
			usingPlayer.set(null);
		}
	}

	@Override
	public boolean canExpireNow() {
		return usingPlayer.get() == null;
	}
}
