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


import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.model.templates.hotspot.HotspotTemplate;

/**
 * @author ginho1
 */
@XmlRootElement(name = "hotspot_template")
@XmlAccessorType(XmlAccessType.FIELD)
public class HotspotData {

	@XmlElement(name = "hotspot_location")
	private List<HotspotTemplate> hotspotTemplates;

	public int size() {
		if (hotspotTemplates == null) {
			hotspotTemplates = new ArrayList<HotspotTemplate>();
			return 0;
		}
		return hotspotTemplates.size();
	}

	public List<HotspotTemplate> getHotspotTemplates() {
		if (hotspotTemplates == null) {
			return new ArrayList<HotspotTemplate>();
		}
		return hotspotTemplates;
	}

	public HotspotTemplate getHotspotTemplateById(int id) {
		for (HotspotTemplate t : hotspotTemplates) {
			if(t.getId() == id)
				return t;
		}
		return null;
	}
}