/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.services.custom.customStorage.CustomStorageItem;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "custom_storage_items")
public class CustomStorageItemsData {
	
	@XmlElement(name ="custom_storage_item")
	private List<CustomStorageItem> customStorageItems;

	private Map<Integer, CustomStorageItem> customStorageItemsByItemId = new HashMap<>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(customStorageItems == null)
			customStorageItems = new ArrayList<CustomStorageItem>();
		for(CustomStorageItem csi : customStorageItems) {
			customStorageItemsByItemId.put(csi.getItemId(), csi);
		}
		customStorageItems.clear();
		customStorageItems = null;
	}
	
	public CustomStorageItem getStorageItem(int itemId) {
		return customStorageItemsByItemId.get(itemId);
	}
	
	public Collection<CustomStorageItem> getStorageItems() {
		return customStorageItemsByItemId.values();
	}
	
	public int size() {
		return this.customStorageItemsByItemId.size();
	}
}
