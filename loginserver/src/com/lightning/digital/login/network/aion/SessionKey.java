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
package com.lightning.digital.login.network.aion;

import com.lightning.digital.login.model.Account;
import com.lightning.digital.sdk.utils.Rnd;

/**
 * @author -Nemesiss-
 */
public class SessionKey {

	public final int accountId;
	public final int loginOk;
	public final int playOk1;
	public final int playOk2;

	public SessionKey(Account acc) {
		this.accountId = acc.getId();
		this.loginOk = Rnd.nextInt();
		this.playOk1 = Rnd.nextInt();
		this.playOk2 = Rnd.nextInt();
	}

	public SessionKey(int accountId, int loginOk, int playOk1, int playOk2) {
		this.accountId = accountId;
		this.loginOk = loginOk;
		this.playOk1 = playOk1;
		this.playOk2 = playOk2;
	}

	public boolean checkLogin(int accountId, int loginOk) {
		return this.accountId == accountId && this.loginOk == loginOk;
	}

	public boolean checkSessionKey(SessionKey key) {
		return (playOk1 == key.playOk1 && accountId == key.accountId && playOk2 == key.playOk2 && loginOk == key.loginOk);
	}
}
