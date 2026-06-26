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
package org.lightning.digital.game.model.templates.item;

import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.skillengine.model.SkillTemplate;

/**
 * @author ATracer
 */
@XmlAccessorType(XmlAccessType.NONE)
@XmlRootElement(name = "Stigma")
public class Stigma {
	
	@XmlAttribute(name = "gain_skill_group1")
	protected String gainSkillGroup1;
	
	@XmlAttribute(name = "gain_skill_group2")
	protected String gainSkillGroup2;
	
	@XmlAttribute(name = "chargeable")
	protected boolean chargeable;
	
	private ArrayList<Integer> chooseSkills() {
		ArrayList<Integer> skills = new ArrayList<Integer>();
		if(gainSkillGroup1 != null) {
			for (SkillTemplate st : DataManager.SKILL_DATA.getSkillTemplate(gainSkillGroup1)) {
				skills.add(st.getSkillId());
			}
		}
		if(gainSkillGroup2 != null) {
			for (SkillTemplate st : DataManager.SKILL_DATA.getSkillTemplate(gainSkillGroup2)) {
				skills.add(st.getSkillId());
			}
		}
		return skills;
	}

	/**
	 * Pass player data to calculate skill level
	 * @return list
	 */
	public List<StigmaSkill> getSkills(int lvl) {
		List<StigmaSkill> list = new ArrayList<StigmaSkill>();
		// linked stigma skills are not skills  who cannot 
		// be acquired by equip a stigma, they are skills added
		// or deleted automatically so isLinked Stigma can be 
		// set as false here
		for (Integer skillId : chooseSkills()) {
			list.add(new StigmaSkill(lvl, skillId, false));
		}
		return list;
	}

	public boolean isChargeable() {
		return chargeable;
	}
}
