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
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.model.templates.globaldrops.GlobalExclusion;

/**
 * @author bobobear
 * 
 */
@XmlRootElement(name = "global_npc_exclusions")
@XmlAccessorType(XmlAccessType.FIELD)
public class GlobalNpcExclusionData {

	@XmlElement(name = "global_exclusion", type = GlobalExclusion.class)
	protected List<GlobalExclusion> list;

	//@XmlTransient
	private final List<GlobalExclusion> globalExclusionsData = new ArrayList<GlobalExclusion>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		for (GlobalExclusion template : list) {
			globalExclusionsData.add(template);
		}
		list.clear();
	}

	public int size() {
		return globalExclusionsData.size();
	}

	public List<GlobalExclusion> getGlobalExclusions() {
		return globalExclusionsData;
	}

}
