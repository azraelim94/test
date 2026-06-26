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
package org.lightning.digital.game.model.gameobjects;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.templates.housing.HousePart;

/**
 * @author Rolandas
 */
public class HouseDecoration extends AionObject {

	private int templateId;
	private byte room;
	private boolean isUsed;
	private PersistentState persistentState;

	public HouseDecoration(int objectId, int templateId) {
		this(objectId, templateId, -1);
	}

	public HouseDecoration(int objectId, int templateId, int room) {
		super(objectId);
		this.templateId = templateId;
		this.room = (byte) room;
		this.persistentState = PersistentState.NEW;
	}

	public HousePart getTemplate() {
		return DataManager.HOUSE_PARTS_DATA.getPartById(templateId);
	}

	public PersistentState getPersistentState() {
		return persistentState;
	}

	public void setPersistentState(PersistentState persistentState) {
		this.persistentState = persistentState;
	}

	@Override
	public String getName() {
		return getTemplate().getName();
	}

	public byte getRoom() {
		return room;
	}

	public void setRoom(int value) {
		if (value != room) {
			room = (byte) value;
			if (persistentState != PersistentState.NEW && persistentState != PersistentState.NOACTION)
				persistentState = PersistentState.UPDATE_REQUIRED;
		}
	}

	public boolean isUsed() {
		return isUsed;
	}

	public void setUsed(boolean isUsed) {
		if (this.isUsed != isUsed && persistentState != PersistentState.DELETED) {
			this.isUsed = isUsed;
			if (persistentState != PersistentState.NEW && persistentState != PersistentState.NOACTION)
				persistentState = PersistentState.UPDATE_REQUIRED;
		}
	}

	@Override
	public boolean equals(Object object) {
		if (!(object instanceof HouseDecoration))
			return false;
		else
			return ((HouseDecoration) object).getObjectId().equals(this.getObjectId());
	}

	@Override
	public int hashCode() {
		return this.getObjectId();
	}

}
