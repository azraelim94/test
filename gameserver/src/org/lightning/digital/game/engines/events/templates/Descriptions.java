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
package org.lightning.digital.game.engines.events.templates;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.model.gameobjects.player.Language;

/**
 * @author ViAl
 *
 */
@XmlRootElement(name = "descriptions")
public class Descriptions {
	@XmlElement(name = "description")
	private List<Description> descriptions;
	
	public List<Description> getDescriptions() {
		return descriptions;
	}
	
	public Description getDescription(Language lang) {
		for(Description desc : descriptions)
			if(desc.getLanguage() == lang)
				return desc;
		return descriptions.get(0);
	}
}
