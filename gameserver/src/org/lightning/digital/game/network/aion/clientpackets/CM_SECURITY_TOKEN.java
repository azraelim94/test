/*
 *	This file is part of aion-lightning <aion-lightning.com>.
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
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_SECURITY_TOKEN;
import org.lightning.digital.game.services.player.SecurityTokenService;

/**
 * @author ginho1
 *
 */
public class CM_SECURITY_TOKEN extends AionClientPacket {

	/**
	 * @param opcode
	 * @param state
	 * @param restStates
	 */
	public CM_SECURITY_TOKEN(int opcode, State state,
			State... restStates) {
		super(opcode, state, restStates);
	}

	@Override
	protected void readImpl() {
		
	}

	@Override
	protected void runImpl() {
		Account account = this.getConnection().getAccount();
		if (account == null) {
			return;
		}
		if (account.getSecurityToken().equals("")) {
			SecurityTokenService.getInstance().generateToken(account, this.getConnection());
		}
		sendPacket(new SM_SECURITY_TOKEN(account.getSecurityToken().getBytes()));
	}
}