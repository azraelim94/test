/*
 * This file is part of aion-lightning <aion-lightning.org>.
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
package org.lightning.digital.game.model.templates.siegelocation;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

/**
 * @author Source
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SiegeReward")
public class SiegeReward {

	@XmlAttribute(name = "top")
	protected int top;
	@XmlAttribute(name = "itemid")
	protected int itemId;
	@XmlAttribute(name = "m_count")
	protected int mCount;
	@XmlAttribute(name = "gp_win")
	protected int gpWin;
	@XmlAttribute(name = "gp_defeat")
	protected int gpDefeat;
	@XmlAttribute(name = "ap")
	protected int ap;
	@XmlAttribute(name = "fp")
	protected int fp;

	public int getTop() {
		return top;
	}

	public int getItemId() {
		return itemId;
	}

	public int getCount() {
		return mCount;
	}
	
	public int getGpForWin() {
		return gpWin;
	}
		
	public int getGpForDefeat() {
		return gpDefeat;
	}
	
	public int getAp() {
		return ap;
	}
	
	public int getFp() {
		return fp;
	}
}
