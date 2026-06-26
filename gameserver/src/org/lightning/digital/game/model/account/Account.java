/**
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

package org.lightning.digital.game.model.account;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.items.storage.Storage;

/**
 * 
 * @author WeRn
 */
public class Account implements Iterable<PlayerAccountData> {

	private int id;
	private String name;
	private byte accessLevel;
    private AccessLevelType accessLevelType;
	private AccountTime accountTime;
	private Map<Integer, PlayerAccountData> players = new HashMap<>();
	private Storage accountWarehouse;
	private int numberOfAsmos = 0;
	private int numberOfElyos = 0;
	private CharacterPasskey characterPasskey;
	private String securityToken = "";
	private String allowedHddSerial = "";
	private boolean isHacked = false;
	private int stamps = 0;
	private PassportsList playerPassports;
    private Timestamp lastStamp;
    private boolean isPremium;
    private long premiumEndTime;
    private int balance;
    
	public Account(int id) {
		this.id = id;
	}
	
    public String getSecurityToken() {
    	return securityToken;
    }
    
    public void setSecurityToken(String token) {
    	this.securityToken = token;
    }

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public AccountTime getAccountTime() {
		return accountTime;
	}

	public void setAccountTime(AccountTime accountTime) {
		this.accountTime = accountTime;
	}

	/**
	 * @return the accessLevel
	 */
	public byte getAccessLevel() {
		return accessLevel;
	}

	/**
	 * @param accessLevel
	 *          the accessLevel to set
	 */
	public void setAccessLevel(byte accessLevel) {
		this.accessLevel = accessLevel;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}

		if (!(o instanceof Account)) {
			return false;
		}

		Account account = (Account) o;

		return id == account.id;
	}

	@Override
	public int hashCode() {
		return id;
	}

	/**
	 * @param chaOid
	 * @return PlayerAccountData
	 */
	public PlayerAccountData getPlayerAccountData(int chaOid) {
		return players.get(chaOid);
	}

	/**
	 * @param accPlData
	 */
	public void addPlayerAccountData(PlayerAccountData accPlData) {
		players.put(accPlData.getPlayerCommonData().getPlayerObjId(), accPlData);
		switch (accPlData.getPlayerCommonData().getRace()) {
			case ASMODIANS:
				numberOfAsmos++;
				break;
			case ELYOS:
				numberOfElyos++;
				break;
		}
	}

	/**
	 * @return the accountWarehouse
	 */
	public Storage getAccountWarehouse() {
		return accountWarehouse;
	}

	/**
	 * @param accountWarehouse
	 *          the accountWarehouse to set
	 */
	public void setAccountWarehouse(Storage accountWarehouse) {
		this.accountWarehouse = accountWarehouse;
	}

	/**
	 * @return the characterPasskey
	 */
	public CharacterPasskey getCharacterPasskey() {
		if (characterPasskey == null)
			characterPasskey = new CharacterPasskey();
		return characterPasskey;
	}

	/** Returns the number of players that are on this account */
	public int size() {
		return players.size();
	}

	/**
	 * Sorts the accounts on last online.
	 */
	public List<PlayerAccountData> getSortedAccountsList() {
		List<PlayerAccountData> list = new ArrayList<PlayerAccountData>();
		list.addAll(players.values());
		list.sort((e1, e2) -> new Long(e1.getPlayerCommonData().getLastOnline().getTime()).compareTo(new Long(e2.getPlayerCommonData().getLastOnline().getTime())));
		return list;
	}


	@Override
	public Iterator<PlayerAccountData> iterator() {
		return players.values().iterator();
	}

	public int getNumberOf(Race race) {
		switch (race) {
			case ASMODIANS:
				return numberOfAsmos;
			case ELYOS:
				return numberOfElyos;
		}
		return 0;
	}

	public void decrementCountOf(Race race) {
		switch (race) {
			case ASMODIANS:
				numberOfAsmos--;
				break;
			case ELYOS:
				numberOfElyos--;
				break;
		}
	}

	public String getAllowedHddSerial() {
		return allowedHddSerial;
	}

	public void setAllowedHddSerial(String allowedHddSerial) {
		this.allowedHddSerial = allowedHddSerial;
	}

	public boolean isEmpty() {
		return numberOfAsmos == 0 && numberOfElyos == 0;
	}

	public int getMaxPlayerLevel() {
		int maxLevel = 1;
		for (PlayerAccountData pad : players.values()) {
			if (pad.getPlayerCommonData().getLevel() > maxLevel) {
				maxLevel = pad.getPlayerCommonData().getLevel();
			}
		}
		return maxLevel;
	}

	@Override
	public String toString() {
		return "Account [id=" + id + ", name=" + name + "]";
	}

	
	public boolean isHacked() {
		return isHacked;
	}

	
	public void setHacked(boolean isHacked) {
		this.isHacked = isHacked;
	}
	
	public int getPassportStamps() {
		return stamps;
	}

	public void setPassportStamps(int value) {
		this.stamps = value;
	}
	
	public void increasePassportStamps() {
		this.stamps++;
	}

	public PassportsList getPassportsList() {
		return playerPassports;
	}

	public void setPassportsList(PassportsList pp) {
		playerPassports = pp;
	}
	
	public Timestamp getLastStamp() {
		return lastStamp;
	}

	public void setLastStamp(Timestamp timestamp) {
		this.lastStamp = timestamp;
	}
	
	public AccessLevelType getAccessLevelType() {
		return accessLevelType;
	}

	public void setAccessLevelType(int accessLevel) {
		switch(accessLevel) {
			case 0:
				this.accessLevelType = AccessLevelType.NONE;
				break;
			case 1:
				this.accessLevelType = AccessLevelType.HELPER;
				break;
			case 2:
				this.accessLevelType = AccessLevelType.EGM;
				break;
			case 3:
				this.accessLevelType = AccessLevelType.GM;
				break;
			case 4:
				this.accessLevelType = AccessLevelType.HGM;
				break;
			case 5:
				this.accessLevelType = AccessLevelType.ADMIN;
				break;
			case 6:
				this.accessLevelType = AccessLevelType.SADMIN;
				break;
			case 7:
				this.accessLevelType = AccessLevelType.HADMIN;
				break;
			case 8:
				this.accessLevelType = AccessLevelType.DEVELOPER;
				break;
		}
	}
	
	public void deletePlayerInList(int playerId) {
		players.remove(playerId);
	}
	
	public Map<Integer, PlayerAccountData> getPlayers(){
		return players;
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

	public int getBalance() {
		return balance;
	}

	public void setBalance(int balance) {
		this.balance = balance;
	}
}
