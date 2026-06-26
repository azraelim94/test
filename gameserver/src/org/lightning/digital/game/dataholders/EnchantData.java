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

import org.lightning.digital.game.model.enchants.EnchantList;
import org.lightning.digital.game.model.enchants.EnchantStat;
import org.lightning.digital.game.model.enchants.EnchantTemplateData;
import org.lightning.digital.game.model.templates.item.ItemTemplate;

/**
 * @author xTz
 */
@XmlRootElement(name = "enchant_templates")
@XmlAccessorType(XmlAccessType.FIELD)
public class EnchantData {

	@XmlElement(name = "enchant_list")
	private List<EnchantList> enchantList;

	@XmlTransient
	HashMap<String, HashMap<Integer, List<EnchantStat>>> templates = new HashMap<>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		for (EnchantList enchant : enchantList) {
			String group = enchant.getItemGroup();
			HashMap<Integer, List<EnchantStat>> map = new HashMap<>();
			templates.put(group, map);
			for (EnchantTemplateData data : enchant.getEnchantDatas()) {
				int level = data.getLevel();
				List<EnchantStat> stats = new ArrayList<>();
				for (EnchantStat stat : data.getEnchantStats()) {
					stats.add(stat);
				}
				templates.get(group).put(Integer.valueOf(level), stats);
			}
		}
		enchantList.clear();
		enchantList = null;
	}

	public int size() {
		return templates.size();
	}

	public HashMap<Integer, List<EnchantStat>> getTemplates(ItemTemplate itemTemplate) {
		if (itemTemplate.getEnchantName() != null)
			return templates.get(itemTemplate.getEnchantName());
		else
			return templates.get(itemTemplate.getItemGroup().toString());
	}

}
