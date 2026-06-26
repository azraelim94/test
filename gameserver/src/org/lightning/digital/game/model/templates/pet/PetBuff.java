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
package org.lightning.digital.game.model.templates.pet;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.templates.stats.ModifiersTemplate;

/**
 * @author Rolandas
 */

/**
 * <p>
 * Java class for PetBuff complex type.
 * <p>
 * The following schema fragment specifies the expected content contained within this class.
 * 
 * <pre>
 * &lt;complexType name="PetBuff">
 *   &lt;complexContent>
 *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       &lt;sequence>
 *         &lt;element name="modifiers" type="{}Modifiers" maxOccurs="unbounded"/>
 *       &lt;/sequence>
 *       &lt;attribute name="feed_count" use="required" type="{http://www.w3.org/2001/XMLSchema}int" />
 *       &lt;attribute name="id" use="required" type="{http://www.w3.org/2001/XMLSchema}int" />
 *     &lt;/restriction>
 *   &lt;/complexContent>
 * &lt;/complexType>
 * </pre>
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PetBuff", propOrder = { "modifiers" })
public class PetBuff {

	@XmlAttribute(required = true)
	protected int id;

	@XmlAttribute(name = "feed_count", required = true)
	protected int feedCount;

	@XmlElement(required = true)
	protected List<ModifiersTemplate> modifiers;

	/**
	 * Gets the value of the id property.
	 */
	public int getId() {
		return id;
	}
	
	/**
	 * Gets the value of the feedCount property.
	 */
	public int getFeedCount() {
		return feedCount;
	}

	/**
	 * Gets the value of the modifiers property.
	 * <p>
	 * This accessor method returns a reference to the live list, not a snapshot. Therefore any modification you make to
	 * the returned list will be present inside the JAXB object. This is why there is not a <CODE>set</CODE> method for
	 * the modifiers property.
	 * <p>
	 * For example, to add a new item, do as follows:
	 * 
	 * <pre>
	 * getModifiers().add(newItem);
	 * </pre>
	 * <p>
	 * Objects of the following type(s) are allowed in the list {@link Modifiers }
	 */
	public List<ModifiersTemplate> getModifiers() {
		if (modifiers == null)
			modifiers = new ArrayList<ModifiersTemplate>();
		return modifiers;
	}
}
