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
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.model.enchants.TemperingList;
import org.lightning.digital.game.model.enchants.TemperingStat;
import org.lightning.digital.game.model.enchants.TemperingTemplateData;
import org.lightning.digital.game.model.templates.item.ItemTemplate;

/**
 * @author xTz
 */
@XmlRootElement(name = "tempering_templates")
@XmlAccessorType(XmlAccessType.FIELD)
public class TemperingData {

	@XmlElement(name = "tempering_list")
	private List<TemperingList> temperingList;
	@XmlTransient
	HashMap<String, HashMap<Integer, List<TemperingStat>>> templates = new HashMap<>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		for (TemperingList tempering : temperingList) {
			String group = tempering.getItemGroup();
			HashMap<Integer, List<TemperingStat>> map = new HashMap<>();
			templates.put(group, map);
			for (TemperingTemplateData data : tempering.getTemperingDatas()) {
				int level = data.getLevel();
				List<TemperingStat> stats = new ArrayList<>();
				for (TemperingStat stat : data.getTemperingStats()) {
					stats.add(stat);
				}
				templates.get(group).put(Integer.valueOf(level), stats);
			}
		}
		temperingList.clear();
		temperingList = null;
	}

	public int size() {
		return templates.size();
	}

	public HashMap<Integer, List<TemperingStat>> getTemplates(ItemTemplate itemTemplate) {
		if (itemTemplate.getTemperingName() != null)
			return templates.get(itemTemplate.getTemperingName());
		else
			return templates.get(itemTemplate.getItemGroup().toString());
	}

}
