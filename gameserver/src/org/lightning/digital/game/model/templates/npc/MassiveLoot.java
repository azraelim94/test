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
package org.lightning.digital.game.model.templates.npc;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

/**
 * @author Artur
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MassiveLoot")
public class MassiveLoot {

	@XmlAttribute(name = "m_loot_count")
	private static int massiveLootCount;

	@XmlAttribute(name = "m_loot_item")
	private static int massiveLootItem;

	@XmlAttribute(name = "m_loot_min_level")
	private static int massiveLootMinLevel;

	@XmlAttribute(name = "m_loot_max_level")
	private static int massiveLootMaxLevel;

	/**
	 * @return the massiveLootCount
	 */
	public static int getMLootCount() {
		return massiveLootCount;
	}

	/**
	 * @return the massiveLootItem
	 */
	public static int getMLootItem() {
		return massiveLootItem;
	}

	/**
	 * @return the massiveLootMinLevel
	 */
	public static int getMLootMinLevel () {
		return massiveLootMinLevel;
	}

	/**
	 * @return the massiveLootMaxLevel
	 */
	public static int getMLootMaxLevel() {
		return massiveLootMaxLevel;
	}
}
