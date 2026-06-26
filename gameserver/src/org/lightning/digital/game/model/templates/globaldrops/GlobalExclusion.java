/*
 * This file is part of aion-lightning <aion-lightning.org>
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.templates.globaldrops;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.templates.npc.AbyssNpcType;
import org.lightning.digital.game.model.templates.npc.NpcTemplateType;

/**
 * @author synchro2, bobobear
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GlobalExclusion")
public class GlobalExclusion {

	@XmlAttribute(name = "npc_ids", required = false)
	private List<Integer> excludedNpcIds;

	@XmlAttribute(name = "npc_names", required = false)
	private List<String> excludedNpcNames;

	@XmlAttribute(name = "npc_types", required = false)
	private List<NpcTemplateType> excludedTypes;

	@XmlAttribute(name = "npc_tribes", required = false)
	private List<TribeClass> excludedTribes;

	@XmlAttribute(name = "npc_abyss_types", required = false)
	private List<AbyssNpcType> excludedAbyssTypes;

  public List<Integer> getNpcIds() {
    if (excludedNpcIds == null) {
    	excludedNpcIds = new ArrayList<Integer>();
    }
    return excludedNpcIds;
}
	public List<String> getNpcNames() {
    if (excludedNpcNames == null) {
    	excludedNpcNames = new ArrayList<String>();
    }
    return excludedNpcNames;
	}

	public List<NpcTemplateType> getNpcTemplateTypes() {
    if (excludedTypes == null) {
    	excludedTypes = new ArrayList<NpcTemplateType>();
    }
    return excludedTypes;
	}

	public List<TribeClass> getNpcTribes() {
    if (excludedTribes == null) {
    	excludedTribes = new ArrayList<TribeClass>();
    }
    return excludedTribes;
	}

	public List<AbyssNpcType> getNpcAbyssTypes() {
    if (excludedAbyssTypes == null) {
    	excludedAbyssTypes = new ArrayList<AbyssNpcType>();
    }
		return excludedAbyssTypes;
	}
}
