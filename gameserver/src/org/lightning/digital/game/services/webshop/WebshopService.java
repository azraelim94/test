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
package org.lightning.digital.game.services.webshop;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.lightning.digital.game.configs.main.InGameShopConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.WebshopDAO;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.LetterType;
import org.lightning.digital.game.services.mail.SystemMailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author WeRn
 *
 */
public class WebshopService {
	
	private static final Logger log = LoggerFactory.getLogger(WebshopService.class);
	private static final AtomicBoolean isProcessing = new AtomicBoolean(false);
	
	private static class SingletonHolder {
		protected static final WebshopService instance = new WebshopService();
	}

	public static WebshopService getInstance() {
		return SingletonHolder.instance;
	}
	
	private WebshopService() {
		if(InGameShopConfig.WEBSHOP_ENABLED) {
			ThreadPoolManager.getInstance().scheduleAtFixedRate(() -> {
				processRequests();
			}, InGameShopConfig.WEBSHOP_UPDATE_FREQUENCY, InGameShopConfig.WEBSHOP_UPDATE_FREQUENCY);
		}
	}

	private static void processRequests() {
		if(isProcessing.compareAndSet(false, true)) {
			List<WebshopRequest> requests = MySQLDataBaseLoader.get(WebshopDAO.class).loadRequests();
			for(WebshopRequest request : requests) {
				try {
					String name = MySQLDataBaseLoader.get(PlayerDAO.class).getPlayerName(request.playerId());
					if (name == null) {
						return;
					}
					SystemMailService.getInstance().sendMail(name, name, "Web Game Shop", "", request.getItemId(), request.getItemCount(), 0, LetterType.BLACKCLOUD);
					MySQLDataBaseLoader.get(WebshopDAO.class).updateRequest(request.getId());
					log.info("[WebshopService]: send web shop item - player: " + name + " ID: " + request.getId());
				}
				catch(Exception e) {
					log.error("Error while processing webshop request.", e);
				}
			}
			requests.clear();
			requests = null;
			isProcessing.set(false);
		}
	}
}
