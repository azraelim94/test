/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.tasks;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerPetsDAO;
import org.lightning.digital.game.model.TaskId;
import org.lightning.digital.game.model.gameobjects.Pet;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.network.aion.serverpackets.SM_PET;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
public class PetUpdateTask implements Runnable {

	private final Player player;
	private long startTime = 0;

	public PetUpdateTask(Player player) {
		this.player = player;
	}

	@Override
	public void run() {
		if (startTime == 0)
			startTime = System.currentTimeMillis();

		try {
			Pet pet = player.getPet();
			if (pet == null)
				throw new IllegalStateException("Pet is null");

			int currentPoints = 0;
			boolean saved = false;

			if (pet.getCommonData().getMoodPoints(false) < 9000) {
				if (System.currentTimeMillis() - startTime >= 60 * 1000) {
					currentPoints = pet.getCommonData().getMoodPoints(false);
					if (currentPoints == 9000) {
						PacketSendUtility.sendPacket(player, new SM_PET(pet, 4, 0));
					}

					MySQLDataBaseLoader.get(PlayerPetsDAO.class).savePetMoodData(pet.getCommonData());
					saved = true;
					startTime = System.currentTimeMillis();
				}
			}

			if (currentPoints < 9000) {
				PacketSendUtility.sendPacket(player, new SM_PET(pet, 4, 0));
			}
			else {
				PacketSendUtility.sendPacket(player, new SM_PET(pet, 3, 0));
				// Save if it reaches 100% after player snuggles the pet, not by the scheduler itself
				if (!saved)
					MySQLDataBaseLoader.get(PlayerPetsDAO.class).savePetMoodData(pet.getCommonData());
			}
		}
		catch (Exception ex) {
			player.getController().cancelTask(TaskId.PET_UPDATE);
		}
	}
}
