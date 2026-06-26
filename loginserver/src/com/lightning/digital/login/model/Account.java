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
package com.lightning.digital.login.model;

import java.sql.Timestamp;

/**
 * This class represents Account model
 * 
 * @author WeRn
 */
public class Account {

	private int id;
	private String name;
	private String passwordHash;
	private byte activated;
	private byte accessLevel;
	private byte lastServer;
	private String lastIp;
	private String lastMac;
	private String lastHdd;
	private String allowedIp;
	private String allowedMac;
	private String allowedHdd;
	private String sessionId;
	private Timestamp createDate;
	private Timestamp editDate;
	private Timestamp passwordEditDate;
	private String securityIp;
	private String securityMac;
	private String securityHdd;
	private int balance;
	private String userName;
	private boolean controllBan;
	private boolean twoFactor;
	private AccountTime accountTime;
	private boolean isPremium;
	private long premiumEndTime;

	public int getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}
	
	public byte getActivated() {
		return activated;
	}

	public void setActivated(byte activated) {
		this.activated = activated;
	}

	public byte getAccessLevel() {
		return accessLevel;
	}

	public void setAccessLevel(byte accessLevel) {
		this.accessLevel = accessLevel;
	}

	public byte getLastServer() {
		return lastServer;
	}

	public void setLastServer(byte lastServer) {
		this.lastServer = lastServer;
	}

	public String getLastIp() {
		return lastIp;
	}

	public void setLastIp(String lastIp) {
		this.lastIp = lastIp;
	}

	public String getLastMac() {
		return lastMac;
	}

	public void setLastMac(String lastMac) {
		this.lastMac = lastMac;
	}

	public String getLastHdd() {
		return lastHdd;
	}

	public void setLastHdd(String lastHdd) {
		this.lastHdd = lastHdd;
	}

	public String getAllowedIp() {
		return allowedIp;
	}
	
	public void setAllowedIp(String allowedIp) {
		this.allowedIp = allowedIp;
	}
	
	public String getAllowedMac() {
		return allowedMac;
	}
	
	public void setAllowedMac(String allowedMac) {
		this.allowedMac = allowedMac;
	}
	
	public String getAllowedHdd() {
		return allowedHdd;
	}
	
	public void setAllowedHdd(String allowedHdd) {
		this.allowedHdd = allowedHdd;
	}
	
	public String getSessionId() {
		return sessionId;
	}
	
	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}
	
	public Timestamp getCreateDate() {
		return createDate;
	}
	
	public void setCreateDate(Timestamp createDate) {
		this.createDate = createDate;
	}
	
	public Timestamp getEditDate() {
		return editDate;
	}
	
	public void setEditDate(Timestamp editDate) {
		this.editDate = editDate;
	}
	
	public Timestamp getPasswordEditDate() {
		return passwordEditDate;
	}
	
	public void setPasswordEditDate(Timestamp passwordEditDate) {
		this.passwordEditDate = passwordEditDate;
	}
	
	public String getSecurityIp() {
		return securityIp;
	}
	
	public void setSecurityIp(String securityIp) {
		this.securityIp = securityIp;
	}
	
	public String getSecurityMac() {
		return securityMac;
	}
	
	public void setSecurityMac(String securityMac) {
		this.securityMac = securityMac;
	}
	
	public String getSecurityHdd() {
		return securityHdd;
	}
	
	public void setSecurityHdd(String securityHdd) {
		this.securityHdd = securityHdd;
	}
	
	public int getBalance() {
		return balance;
	}
	
	public void setBalance(int balance) {
		this.balance = balance;
	}
	
	public String getUserName() {
		return userName;
	}
	
	public void setUserName(String userName) {
		this.userName = userName;
	}
	
	public boolean isControllBan() {
		return controllBan;
	}
	
	public void setControllBan(boolean controllBan) {
		this.controllBan = controllBan;
	}
	
	public boolean isTwoFactor() {
		return twoFactor;
	}
	
	public void setTwoFactor(boolean twoFactor) {
		this.twoFactor = twoFactor;
	}
	
	public AccountTime getAccountTime() {
		return accountTime;
	}

	public void setAccountTime(AccountTime accountTime) {
		this.accountTime = accountTime;
	}

	public boolean isPremium() {
		return isPremium;
	}

	public void setPremium(boolean isPremium) {
		this.isPremium = isPremium;
	}

	public long getPremiumEndTime() {
		return premiumEndTime;
	}

	public void setPremiumEndTime(long premiumEndTime) {
		this.premiumEndTime = premiumEndTime;
	}
}
