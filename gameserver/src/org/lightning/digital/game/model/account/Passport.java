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
package org.lightning.digital.game.model.account;

import java.sql.Timestamp;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.templates.event.AtreianPassport;

/**
 * 
 * @author ViAl
 *
 */
public class Passport {

	private int id;
	private boolean rewarded;
	private Timestamp arriveDate;
	private PersistentState state = PersistentState.NOACTION;
	private boolean fakeStamp = false;

	public Passport(int id, boolean rewarded, Timestamp arriveDate) {
		this.id = id;
		this.rewarded = rewarded;
		this.arriveDate = arriveDate;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public boolean isRewarded() {
		return rewarded;
	}

	public void setRewarded(boolean rewarded) {
		this.rewarded = rewarded;
	}
	
	public int getRewardStatus() {
		if(this.isFakeStamp())
			return this.rewarded ? 2 : 0;
		else
			return this.rewarded  ? 3 : 1;
	}
	
	public Timestamp getArriveDate() {
		return arriveDate;
	}

	public void setArriveDate(Timestamp arriveDate) {
		this.arriveDate = arriveDate;
	}

	public PersistentState getState() {
		return state;
	}

	public void setState(PersistentState state) {
		if(this.state == PersistentState.NEW) {
		   if (state == PersistentState.UPDATE_REQUIRED)
			   return;
		   else if (state == PersistentState.DELETED) {
			  this.state = PersistentState.NOACTION;
			  return;
		   }
		}
		this.state = state;
	}
	
	
	public boolean isFakeStamp() {
		return fakeStamp;
	}

	
	public void setFakeStamp(boolean fakeStamp) {
		this.fakeStamp = fakeStamp;
	}

	public AtreianPassport getTemplate() {
		return DataManager.ATREIAN_PASSPORT_DATA.getAtreianPassportId(id);
	}
}