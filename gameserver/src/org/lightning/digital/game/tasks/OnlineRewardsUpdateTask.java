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

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.MailDAO;
import org.lightning.digital.game.model.OnlineReward;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.money.MoneyController;
import org.lightning.digital.game.services.custom.OnlineBonusService;
import org.lightning.digital.game.services.mail.MailService;

/**
 * @author WeRn
 *
 */
public class OnlineRewardsUpdateTask implements Runnable {

	@Override
	public void run() {
		for(OnlineReward reward : OnlineBonusService.getInstance().getRewards().values()) {
			if(reward.isRewarded()) {
				if(reward.getTolls() > 0) {
					MoneyController.increaseMoney(reward.getPlayer(), reward.getTolls());
				}
				OnlineBonusService.getInstance().getRewards().remove(reward.getPlayer().getObjectId());
				continue;
			}
			if((System.currentTimeMillis() - reward.getCreationTime()) / 1000 / 60 < CustomConfig.ONLINE_BONUSES_LIFETIME) {
				continue;
			}
			else {
				Player looser = reward.getPlayer();
				if(looser.isOnline()) {
					MailService.getInstance().deleteMail(looser, reward.getLetterIds());
				}
				else {
					for(int letterId : reward.getLetterIds())
						MySQLDataBaseLoader.get(MailDAO.class).deleteLetter(letterId);
				}
				OnlineBonusService.getInstance().getRewards().remove(looser.getObjectId());
			}
		}
	}
}
