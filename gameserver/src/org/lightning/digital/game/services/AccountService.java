/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.services;

import java.util.List;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.AccountPassportsDAO;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.database.dao.LegionMemberDAO;
import org.lightning.digital.game.database.dao.PlayerAppearanceDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.PlayerPunishmentsDAO;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.model.account.AccountTime;
import org.lightning.digital.game.model.account.CharacterBanInfo;
import org.lightning.digital.game.model.account.PlayerAccountData;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.PlayerAppearance;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.model.items.storage.PlayerStorage;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.model.items.storage.StorageType;
import org.lightning.digital.game.model.team.legion.LegionMember;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.player.PlayerDeletingService;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This class is a front-end for daos and it's responsibility is to retrieve the Account objects
 * 
 * @author WeRn
 */
public class AccountService {

	private static final Logger log = LoggerFactory.getLogger(AccountService.class);

	public static Account getAccount(int accountId, String accountName, AccountTime accountTime, byte accessLevel, boolean isPremium, long endPremiumTime, int balance) {
		Account account = loadAccount(accountId);
		account.setName(accountName);
		account.setAccessLevel(accessLevel);
		account.setAccessLevelType(accessLevel);
		account.setAccountTime(accountTime);
		account.setPremium(isPremium);
		account.setPremiumEndTime(endPremiumTime);
		account.setBalance(balance);
		PlayerDeletingService.getInstance().removeDeletedPlayers(account);
		
		if (account.isPremium())
			log.info("[AccountService]: Load premium account. AccountID: " + account.getId());
		return account;
	}

	public static Account loadAccount(int accountId) {
		Account account = new Account(accountId);

		PlayerDAO playerDAO = MySQLDataBaseLoader.get(PlayerDAO.class);
		PlayerAppearanceDAO appereanceDAO = MySQLDataBaseLoader.get(PlayerAppearanceDAO.class);

		List<Integer> playerIdList = playerDAO.getPlayerOidsOnAccount(accountId);

		for (int playerId : playerIdList) {
			PlayerCommonData playerCommonData = playerDAO.loadPlayerCommonData(playerId);
			CharacterBanInfo cbi = MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).getCharBanInfo(playerId);
			if(playerCommonData.isOnline())  {
				if(World.getInstance().findPlayer(playerId) == null) {
					playerCommonData.setOnline(false);
					log.warn(playerCommonData.getName()+" has online status, but I cant find it in World. Skip online status");
				}
			}			
			PlayerAppearance appereance = appereanceDAO.load(playerId);

			LegionMember legionMember = MySQLDataBaseLoader.get(LegionMemberDAO.class).loadLegionMember(playerId);

			/**
			 * Load only equipment and its stones to display on character selection screen
			 */
			List<Item> equipment = MySQLDataBaseLoader.get(InventoryDAO.class).loadEquipment(playerId);

			PlayerAccountData acData = new PlayerAccountData(playerCommonData, cbi, appereance, equipment, legionMember);
			playerDAO.setCreationDeletionTime(acData);

			account.addPlayerAccountData(acData);

			if (account.getAccountWarehouse() == null) {
				Storage accWarehouse = MySQLDataBaseLoader.get(InventoryDAO.class).loadStorage(playerId, StorageType.ACCOUNT_WAREHOUSE);
				ItemService.loadItemStones(accWarehouse.getItems());
				account.setAccountWarehouse(accWarehouse);
			}
		}
		
		//load passports
		MySQLDataBaseLoader.get(AccountPassportsDAO.class).load(account);
		
		// For new accounts - create empty account warehouse
		if (account.getAccountWarehouse() == null) {
			account.setAccountWarehouse(new PlayerStorage(StorageType.ACCOUNT_WAREHOUSE));
		}
		return account;
	}
}
