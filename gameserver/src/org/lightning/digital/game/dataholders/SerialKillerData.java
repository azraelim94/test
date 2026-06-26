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

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.templates.serial_killer.RankRestriction;

/**
 *
 * @author Dtem
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
	"rankRestriction"
})
@XmlRootElement(name = "serial_killers")
public class SerialKillerData {
	@XmlElement(name = "rank_restriction")
	protected List<RankRestriction> rankRestriction;

	public int size() {
		return rankRestriction.size();
	}

	public RankRestriction getRankRestriction(String type, Race race, int rank) {
		for (RankRestriction template : rankRestriction) {
			if(template.getType().equals(type) && template.getRace() == race && template.getRankNum() == rank)
				return template;
		}
		return null;
	}
}