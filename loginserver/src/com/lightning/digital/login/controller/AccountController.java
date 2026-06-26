/*
 *   Lightning Digital - Login Server Aion - core Aion emulator emu.
 *   Copyright (C) 2018-2019  Lightning Digital <lightning-digital.ru>
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.lightning.digital.login.controller;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.lightning.digital.login.GameServerTable;
import com.lightning.digital.login.database.DatabaseLoader;
import com.lightning.digital.login.database.dao.AccountBalanceDAO;
import com.lightning.digital.login.database.dao.AccountDAO;
import com.lightning.digital.login.database.dao.AccountTimeDAO;
import com.lightning.digital.login.model.Account;
import com.lightning.digital.login.model.GameServerInfo;
import com.lightning.digital.login.model.ReconnectingAccount;
import com.lightning.digital.login.network.aion.AionAuthResponse;
import com.lightning.digital.login.network.aion.LoginConnection;
import com.lightning.digital.login.network.aion.SessionKey;
import com.lightning.digital.login.network.aion.serverpackets.SM_SERVER_LIST;
import com.lightning.digital.login.network.aion.serverpackets.SM_UPDATE_SESSION;
import com.lightning.digital.login.network.game.GsConnection;
import com.lightning.digital.login.network.game.serverpackets.SM_ACCOUNT_AUTH_RESPONSE;
import com.lightning.digital.login.network.game.serverpackets.SM_GS_CHARACTER_RESPONSE;
import com.lightning.digital.login.network.game.serverpackets.SM_REQUEST_KICK_ACCOUNT;
import com.lightning.digital.login.services.AccountPrivilegesService;
import com.lightning.digital.sdk.models.ConnectionState;
import com.lightning.digital.login.utils.PassUtils;

/**
 * This class is resposible for controlling all account actions
 * 
 * @author WeRn
 */
public class AccountController {

	private static final Logger log = LoggerFactory.getLogger(AccountController.class);
	private static final Map<Integer, LoginConnection> accountsOnLS = new HashMap<Integer, LoginConnection>();
	private static final Map<Integer, ReconnectingAccount> reconnectingAccounts = new HashMap<Integer, ReconnectingAccount>();
	private static final Map<Integer, Map<Integer, Integer>> accountsGSCharacterCounts = new HashMap<Integer, Map<Integer, Integer>>();

	public AccountController() {
		log.info("[AccountController]: Load contoller.");
	}

	public synchronized void removeAccountOnLS(Account account) {
		accountsOnLS.remove(account.getId());
	}

	/**
	 * This method is for answering GameServer question about account authentication on GameServer side.
	 */
	public synchronized void checkAuth(SessionKey key, GsConnection gsConnection) {
		LoginConnection con = accountsOnLS.get(key.accountId);

		if (con != null && con.getSessionKey().checkSessionKey(key)) {
			/**
			 * account is successful logged in on gs remove it from here
			 */
			accountsOnLS.remove(key.accountId);

			GameServerInfo gsi = gsConnection.getGameServerInfo();
			Account acc = con.getAccount();

			/**
			 * Add account to accounts on GameServer list and update accounts last server
			 */
			gsi.addAccountToGameServer(acc);

			acc.setLastServer(gsi.getId());
			getAccountDAO().updateLastServer(acc.getId(), acc.getLastServer());
			int balance = DatabaseLoader.get(AccountBalanceDAO.class).getBalance(acc.getId());
			/**
			 * Send response to GameServer
			 */
			gsConnection.sendPacket(new SM_ACCOUNT_AUTH_RESPONSE(key.accountId, true, acc.getName(), acc.getAccessLevel(), acc.isPremium(), acc.getPremiumEndTime(), balance));
		}
		else {
			gsConnection.sendPacket(new SM_ACCOUNT_AUTH_RESPONSE(key.accountId, false, null, (byte) 0, false, 0, 0));
		}
	}

	/**
	 * Add account to reconnectionAccount list
	 */
	public synchronized void addReconnectingAccount(ReconnectingAccount acc) {
		reconnectingAccounts.put(acc.getAccount().getId(), acc);
	}

	/**
	 * Check if reconnecting account may auth.
	 */
	public synchronized void authReconnectingAccount(int accountId, int loginOk, int reconnectKey, LoginConnection client) {
		ReconnectingAccount reconnectingAccount = reconnectingAccounts.remove(accountId);

		if (reconnectingAccount != null && reconnectingAccount.getReconnectionKey() == reconnectKey) {
			Account acc = reconnectingAccount.getAccount();

			client.setAccount(acc);
			accountsOnLS.put(acc.getId(), client);
			client.setState(ConnectionState.AUTHED_LOGIN);
			client.setSessionKey(new SessionKey(client.getAccount()));
			client.sendPacket(new SM_UPDATE_SESSION(client.getSessionKey()));
		}
		else {
			client.closeNow();
		}
	}

	public AionAuthResponse login(String name, String password, LoginConnection connection) {
		Account account = loadAccount(name);
		
		if (account == null)
			return AionAuthResponse.INVALID_PASSWORD;
		
		//Check account status
		if (account.getActivated() != 1)
			return AionAuthResponse.INVALID_PASSWORD;
		
		//Check password hash
		if (!account.getPasswordHash().equals(PassUtils.encodePassword(password)))
			return AionAuthResponse.INVALID_PASSWORD;

		//Check account tume expired
		if (AccountTimeController.isAccountExpired(account))
			return AionAuthResponse.TIME_EXPIRED;
	
		//Check privileges account
		AccountPrivilegesService.getInstance().loadPremium(account);

		synchronized (AccountController.class) {
			if (GameServerTable.isAccountOnAnyGameServer(account)) {
				GameServerTable.kickAccountFromGameServer(account);
				return AionAuthResponse.ALREADY_LOGGED_IN;
			}

			// If someone is at loginserver, he should be disconnected
			if (accountsOnLS.containsKey(account.getId())) {
				LoginConnection aionConnection = accountsOnLS.remove(account.getId());

				aionConnection.closeNow();
				return AionAuthResponse.ALREADY_LOGGED_IN;
			}
			connection.setAccount(account);
			accountsOnLS.put(account.getId(), connection);
		}

		AccountTimeController.updateOnLogin(account);
		
		//Update last Ip
		getAccountDAO().updateLastIp(account.getId(), connection.getIP());
		return AionAuthResponse.AUTHED;
	}

	/**
	 * Kicks account from LoginServer and GameServers
	 */
	public void kickAccount(int accountId) {
		synchronized (AccountController.class) {
			for (GameServerInfo gsi : GameServerTable.getGameServers()) {
				if (gsi.isAccountOnGameServer(accountId)) {
					gsi.getConnection().sendPacket(new SM_REQUEST_KICK_ACCOUNT(accountId));
					break;
				}
			}
			if (accountsOnLS.containsKey(accountId)) {
				LoginConnection conn = accountsOnLS.remove(accountId);
				conn.closeNow();
			}
		}
	}
	
	/**
	 * Refresh last_mac of account
	 */
	public boolean refreshAccountsLastMac(int accountId, String address) {
		return getAccountDAO().updateLastMac(accountId, address);
	}
	
	/**
	 * Refresh last_hdd_serial of account
	 */
	public boolean refreshAccountsLastHDDSerial(int accountId, String hddSerial) {
		return getAccountDAO().updateLastHDDSerial(accountId, hddSerial);
	}
	
	/**
	 * Loads account from DB and returns it, or returns null if account was not loaded
	 */
	public Account loadAccount(String name) {
		Account account = getAccountDAO().getAccount(name);
		if (account != null) {
			account.setAccountTime(getAccountTimeDAO().getAccountTime(account.getId()));
		}
		return account;
	}
	
	public Account loadAccount(int id) {
		Account account = getAccountDAO().getAccount(id);
		if (account != null) {
			account.setAccountTime(getAccountTimeDAO().getAccountTime(id));
		}
		return account;
	}

	private AccountDAO getAccountDAO() {
		return DatabaseLoader.get(AccountDAO.class);
	}

	private AccountTimeDAO getAccountTimeDAO() {
		return DatabaseLoader.get(AccountTimeDAO.class);
	}

	/**
	 * @param accountId
	 */
	public synchronized void loadGSCharactersCount(int accountId, LoginConnection con) {
		GsConnection gsc = null;
		Map<Integer, Integer> accountCharacterCount = null;

		if (accountsGSCharacterCounts.containsKey(accountId))
			accountsGSCharacterCounts.remove(accountId);

		accountsGSCharacterCounts.put(accountId, new HashMap<Integer, Integer>());

		accountCharacterCount = accountsGSCharacterCounts.get(accountId);

		for (GameServerInfo gsi : GameServerTable.getGameServers()) {
			gsc = gsi.getConnection();

			if (gsc != null)
				gsc.sendPacket(new SM_GS_CHARACTER_RESPONSE(accountId));
			else
				accountCharacterCount.put((int) gsi.getId(), 0);
		}

		if (hasAllGSCharacterCounts(accountId))
			sendServerListFor(accountId);
	}

	public synchronized boolean hasAllGSCharacterCounts(int accountId) {
		Map<Integer, Integer> characterCount = accountsGSCharacterCounts.get(accountId);

		if (characterCount != null) {
			if (characterCount.size() == GameServerTable.getGameServers().size())
				return true;
		}

		return false;
	}

	public void sendServerListFor(int accountId) {
		if (accountsOnLS.containsKey(accountId)) {
			accountsOnLS.get(accountId).sendPacket(new SM_SERVER_LIST());
		}
	}

	public Map<Integer, Integer> getGSCharacterCountsFor(int accountId) {
		return accountsGSCharacterCounts.get(accountId);
	}

	public synchronized void addGSCharacterCountFor(int accountId, int gsid, int characterCount) {
		if (!accountsGSCharacterCounts.containsKey(accountId))
			accountsGSCharacterCounts.put(accountId, new HashMap<Integer, Integer>());

		accountsGSCharacterCounts.get(accountId).put(gsid, characterCount);
	}
	
	private static class SingletonHolder {
		protected static final AccountController instance = new AccountController();
	}

	public static final AccountController getInstance() {
		return SingletonHolder.instance;
	}
}
