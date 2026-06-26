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
package org.lightning.digital.game.model.templates.item;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlType;

/**
 * @author ginho1
 */
@XmlType(name = "ReturnLocList")
public class ReturnLocList extends ResultedItemsCollection {

	@XmlAttribute(name = "index")
	protected int index;
	@XmlAttribute(name = "worldid")
	protected int worldid;
	@XmlAttribute(name = "desc")
	protected String desc;
	@XmlAttribute(name = "alias")
	protected String alias;

	public final float getIndex() {
		return index;
	}

	public final int getWorldid() {
		return worldid;
	}

	public final String getDesc() {
		return desc;
	}

	public final String getAlias() {
		return alias;
	}
}