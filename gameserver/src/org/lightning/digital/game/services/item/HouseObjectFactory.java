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
package org.lightning.digital.game.services.item;

import java.util.Objects;

import org.joda.time.DateTime;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.ChairObject;
import org.lightning.digital.game.model.gameobjects.EmblemObject;
import org.lightning.digital.game.model.gameobjects.HouseObject;
import org.lightning.digital.game.model.gameobjects.JukeBoxObject;
import org.lightning.digital.game.model.gameobjects.MoveableObject;
import org.lightning.digital.game.model.gameobjects.NpcObject;
import org.lightning.digital.game.model.gameobjects.PassiveObject;
import org.lightning.digital.game.model.gameobjects.PictureObject;
import org.lightning.digital.game.model.gameobjects.PostboxObject;
import org.lightning.digital.game.model.gameobjects.StorageObject;
import org.lightning.digital.game.model.gameobjects.UseableItemObject;
import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.model.templates.housing.HousingChair;
import org.lightning.digital.game.model.templates.housing.HousingEmblem;
import org.lightning.digital.game.model.templates.housing.HousingJukeBox;
import org.lightning.digital.game.model.templates.housing.HousingMoveableItem;
import org.lightning.digital.game.model.templates.housing.HousingNpc;
import org.lightning.digital.game.model.templates.housing.HousingPicture;
import org.lightning.digital.game.model.templates.housing.HousingPostbox;
import org.lightning.digital.game.model.templates.housing.HousingStorage;
import org.lightning.digital.game.model.templates.housing.HousingUseableItem;
import org.lightning.digital.game.model.templates.housing.PlaceableHouseObject;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.item.actions.SummonHouseObjectAction;
import org.lightning.digital.game.utils.idfactory.IDFactory;

/**
 * @author Rolandas
 */
public final class HouseObjectFactory {

	/**
	 * For loading data from DB
	 */
	public static HouseObject<?> createNew(House house, int objectId, int objectTemplateId) {
		PlaceableHouseObject template = DataManager.HOUSING_OBJECT_DATA.getTemplateById(objectTemplateId);
		if (template instanceof HousingChair)
			return new ChairObject(house, objectId, template.getTemplateId());
		else if (template instanceof HousingJukeBox)
			return new JukeBoxObject(house, objectId, template.getTemplateId());
		else if (template instanceof HousingMoveableItem)
			return new MoveableObject(house, objectId, template.getTemplateId());
		else if (template instanceof HousingNpc)
			return new NpcObject(house, objectId, template.getTemplateId());
		else if (template instanceof HousingPicture)
			return new PictureObject(house, objectId, template.getTemplateId());
		else if (template instanceof HousingPostbox)
			return new PostboxObject(house, objectId, template.getTemplateId());
		else if (template instanceof HousingStorage)
			return new StorageObject(house, objectId, template.getTemplateId());
		else if (template instanceof HousingUseableItem)
			return new UseableItemObject(house, objectId, template.getTemplateId());
		else if (template instanceof HousingEmblem)
			return new EmblemObject(house, objectId, template.getTemplateId());
		return new PassiveObject(house, objectId, template.getTemplateId());
	}
	
	/**
	 * For transferring item from inventory to house registry
	 */
	public static HouseObject<?> createNew(House house, ItemTemplate itemTemplate) {
		Objects.requireNonNull(itemTemplate.getActions(), "template actions null");

		SummonHouseObjectAction action = itemTemplate.getActions().getHouseObjectAction();
		Objects.requireNonNull(action, "template actions miss SummonHouseObjectAction");

		int objectTemplateId = action.getTemplateId();
		HouseObject<?> obj = createNew(house, IDFactory.getInstance().nextId() , objectTemplateId);
		if (obj.getObjectTemplate().getUseDays() > 0) {
			int expireEnd = (int) (DateTime.now().plusDays(obj.getObjectTemplate().getUseDays()).getMillis() / 1000);
			obj.setExpireTime(expireEnd);
		}
		return obj;
	}
}
