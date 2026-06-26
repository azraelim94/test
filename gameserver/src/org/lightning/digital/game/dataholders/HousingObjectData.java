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
import javax.xml.bind.annotation.XmlElements;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.templates.housing.HousingChair;
import org.lightning.digital.game.model.templates.housing.HousingEmblem;
import org.lightning.digital.game.model.templates.housing.HousingJukeBox;
import org.lightning.digital.game.model.templates.housing.HousingMoveableItem;
import org.lightning.digital.game.model.templates.housing.HousingMovieJukeBox;
import org.lightning.digital.game.model.templates.housing.HousingNpc;
import org.lightning.digital.game.model.templates.housing.HousingPassiveItem;
import org.lightning.digital.game.model.templates.housing.HousingPicture;
import org.lightning.digital.game.model.templates.housing.HousingPostbox;
import org.lightning.digital.game.model.templates.housing.HousingStorage;
import org.lightning.digital.game.model.templates.housing.HousingUseableItem;
import org.lightning.digital.game.model.templates.housing.PlaceableHouseObject;

/**
 * @author Rolandas
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = { "housingObjects" })
@XmlRootElement(name = "housing_objects")
public class HousingObjectData {

	@XmlElements({ 
		@XmlElement(name = "postbox", type = HousingPostbox.class),
		@XmlElement(name = "use_item", type = HousingUseableItem.class),
		@XmlElement(name = "move_item", type = HousingMoveableItem.class),
		@XmlElement(name = "chair", type = HousingChair.class), 
		@XmlElement(name = "picture", type = HousingPicture.class),
		@XmlElement(name = "passive", type = HousingPassiveItem.class), 
		@XmlElement(name = "npc", type = HousingNpc.class),
		@XmlElement(name = "storage", type = HousingStorage.class),
		@XmlElement(name = "jukebox", type = HousingJukeBox.class),
		@XmlElement(name = "moviejukebox", type = HousingMovieJukeBox.class),
		@XmlElement(name = "emblem", type = HousingEmblem.class)})
	protected List<PlaceableHouseObject> housingObjects;

	@XmlTransient
	private Map<Integer, PlaceableHouseObject> objectTemplatesById = new HashMap<>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		if (housingObjects == null)
			return;
		for (PlaceableHouseObject obj : housingObjects) {
			objectTemplatesById.put(obj.getTemplateId(), obj);
		}

		housingObjects.clear();
		housingObjects = null;
	}

	public int size() {
		return objectTemplatesById.size();
	}

	public PlaceableHouseObject getTemplateById(int templateId) {
		return objectTemplatesById.get(templateId);
	}

}
