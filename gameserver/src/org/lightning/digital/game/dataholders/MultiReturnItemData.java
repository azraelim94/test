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

import org.lightning.digital.game.model.templates.item.MultiReturnItem;
import org.lightning.digital.game.model.templates.item.ReturnLocList;

/**
 * @author ginho1
 */
@XmlRootElement(name = "multi_return_item")
@XmlAccessorType(XmlAccessType.FIELD)
public class MultiReturnItemData {

	@XmlElement(name = "return_item")
	private List<MultiReturnItem> multiReturnItemTemplate;

	@XmlTransient
	private Map<Integer, List<ReturnLocList>> returnLocList = new HashMap<>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		returnLocList.clear();
		for (MultiReturnItem template : multiReturnItemTemplate)
			returnLocList.put(template.getId(), template.getReturnLocList());
	}

	public int size() {
		return returnLocList.size();
	}

	public List<ReturnLocList> getReturnLocListById(int id) {
		return returnLocList.get(id);
	}
}