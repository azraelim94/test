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
package org.lightning.digital.game.dataholders;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.templates.pet.PetBuff;

/**
 * @author Rolandas
 */

/**
 * <p>
 * Java class for anonymous complex type.
 * <p>
 * The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType>
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="buff" type="{}PetBuff" maxOccurs="unbounded"/>
 *       &lt;/sequence>
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = { "buffs" })
@XmlRootElement(name = "pet_buffs")
public class PetBuffsData {

	@XmlElement(name = "buff", required = true)
	protected List<PetBuff> buffs;

	@XmlTransient
	private Map<Integer, PetBuff> petBuffsById = new HashMap<Integer, PetBuff>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		if (buffs == null)
			return;

		for (PetBuff buff : buffs)
			petBuffsById.put(buff.getId(), buff);

		buffs.clear();
		buffs = null;
	}

	public PetBuff getPetBuff(Integer buffId) {
		return petBuffsById.get(buffId);
	}

	public int size() {
		return petBuffsById.size();
	}
}
