/*
 * This file is part of aion-emu <aion-emu.com>.
 * 
 * aion-emu is free software: you can redistribute it and/or modify it under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later
 * version.
 * 
 * aion-emu is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR
 * A PARTICULAR PURPOSE. See the GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License along with
 * aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.clientpackets;

import org.lightning.digital.game.configs.main.AntiHackConfig;
import org.lightning.digital.game.configs.main.LoggingConfig;
import org.lightning.digital.game.configs.network.NetworkConfig;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.login.LoginServer;
import org.lightning.digital.game.network.login.serverpackets.SM_ACCOUNT_LOGIN_LOG;
import org.lightning.digital.game.network.login.serverpackets.SM_CHANGE_ALLOWED_HDD_SERIAL;
import org.lightning.digital.game.network.login.serverpackets.SM_HDD_SERIAL;
import org.lightning.digital.game.network.login.serverpackets.SM_MAC;
import org.lightning.digital.game.services.ban.HDDBanService;
import org.lightning.digital.game.services.ban.MACBanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * In this packet client is sending Mac Address - haha.
 * 
 * @author WeRn
 */
public class CM_NETWORK_ADDRESS extends AionClientPacket {
	   private static final Logger log = LoggerFactory.getLogger(CM_NETWORK_ADDRESS.class);
	   private String macAddress;
	   private String hddSerial;

	   public CM_NETWORK_ADDRESS(int opcode, State state, State... restStates) {
	      super(opcode, state, restStates);
	   }

	   protected void readImpl() {
	      this.readC();
	      short counter = (short)this.readH();

	      for(short i = 0; i < counter; ++i) {
	         this.readD();
	      }

	      this.macAddress = this.readS();
	      this.hddSerial = this.readS();
	   }

	   protected void runImpl() {
	      if ((this.macAddress == null || this.macAddress.isEmpty()) && NetworkConfig.CLOSE_NULLABLE_NETWORK_ADDRESSES) {
	         ((AionConnection)this.getConnection()).closeNow();
	         log.info("[CM_NETWORK_ADDRESS]: Account" + ((AionConnection)this.getConnection()).getAccount().getId() + " is null mac. Account kick.");
	      } else if ((this.hddSerial == null || this.hddSerial.isEmpty()) && NetworkConfig.CLOSE_NULLABLE_NETWORK_ADDRESSES) {
	         ((AionConnection)this.getConnection()).closeNow();
	         log.info("[CM_NETWORK_ADDRESS]: Account" + ((AionConnection)this.getConnection()).getAccount().getId() + " is null hdd. Account kick.");
	      } else if (MACBanService.getInstance().isBanned(this.macAddress)) {
	         ((AionConnection)this.getConnection()).closeNow();
	         log.info("[CM_NETWORK_ADDRESS]: MAC address " + this.macAddress + " is banned. Player kicked.");
	      } else if (HDDBanService.getInstance().isBanned(this.hddSerial)) {
	         ((AionConnection)this.getConnection()).closeNow();
	         log.info("[CM_NETWORK_ADDRESS]: HDD address " + this.hddSerial + " is banned. Player kicked.");
	      } else {
	         ((AionConnection)this.getConnection()).setMacAddress(this.macAddress);
	         ((AionConnection)this.getConnection()).setHddSerial(this.hddSerial);
	         ThreadPoolManager.getInstance().schedule(() -> {
	            Account account = ((AionConnection)this.getConnection()).getAccount();
	            LoginServer.getInstance().sendPacket(new SM_MAC(account.getId(), this.macAddress));
	            LoginServer.getInstance().sendPacket(new SM_HDD_SERIAL(account.getId(), this.hddSerial));
	            if (LoggingConfig.LOG_ACCOUNTS_LOGIN) {
	               LoginServer.getInstance().sendPacket(new SM_ACCOUNT_LOGIN_LOG(account.getId(), NetworkConfig.GAMESERVER_ID, System.currentTimeMillis(), ((AionConnection)this.getConnection()).getIP(), this.macAddress, this.hddSerial));
	            }

	            if (account.getAllowedHddSerial().isEmpty() && AntiHackConfig.HDD_SERIAL_LOCK_NEW_ACCOUNTS) {
	               account.setAllowedHddSerial(this.hddSerial);
	               LoginServer.getInstance().sendPacket(new SM_CHANGE_ALLOWED_HDD_SERIAL(account.getId(), this.hddSerial));
	            }

	         }, 5000L);
	      }
	   }
	}
