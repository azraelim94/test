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
package org.lightning.digital.game.services.custom.customStorage;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name ="custom_storage_item")
public class CustomStorageItem {

	@XmlAttribute(name = "is_enabled")
	private boolean enabled;
	
	@XmlAttribute(name = "item_id")
	private int itemId;
	
	@XmlAttribute(name = "item_name")
	private String itemName;
	
	@XmlAttribute(name = "count")
	private int count;
	
	public boolean isEnabled() {
		return enabled;
	}

	public int getItemId() {
		return itemId;
	}

	public String getItemName() {
		return itemName;
	}

	public int getCount() {
		return count;
	}
}
