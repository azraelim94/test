/*
 * This file is part of aion-unique <aion-unique.org>.
 *
 *  aion-unique is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-unique is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-unique.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.templates.item.enums;

import javax.xml.bind.annotation.XmlEnum;

/**
 * @author xTz
 */
@XmlEnum
public enum ItemSubType {

	ALL_ARMOR(ArmorType.GENERAL),
	NONE(EquipType.NONE),
	CHAIN(ArmorType.GENERAL),
	CLOTHES(ArmorType.GENERAL),
	LEATHER(ArmorType.GENERAL),
	PLATE(ArmorType.GENERAL),
	ROBE(ArmorType.GENERAL),
	SHIELD(ArmorType.GENERAL),
	ARROW(EquipType.NONE),
	WING(ArmorType.GENERAL),
	ONE_HAND(EquipType.WEAPON),
	TWO_HAND(EquipType.WEAPON),
	STIGMA(EquipType.STIGMA),
	PLUME(EquipType.PLUME);

	private final ArmorType armorType;
	private final EquipType equipType;


	private ItemSubType(ArmorType armorType) {
		this.armorType = armorType;
		this.equipType = EquipType.ARMOR;
	}

	private ItemSubType(EquipType equipType) {
		this.equipType = equipType;
		this.armorType = null;
	}

	public ArmorType getArmorType() {
		return armorType;
	}

	public EquipType getEquipType() {
		return equipType;
	}
}
