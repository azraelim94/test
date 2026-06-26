/**
 * This file is part of aion-lightning <aion-lightning.org>.
 * 
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.dataholders;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.model.templates.globaldrops.GlobalDropNpc;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropNpcName;
import org.lightning.digital.game.model.templates.globaldrops.GlobalDropNpcs;
import org.lightning.digital.game.model.templates.globaldrops.GlobalRule;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;


/**
 * @author AionCool, modified Bobobear
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "global_rules")
public class GlobalDropData {

	@XmlElement(name = "gd_rule")
	protected List<GlobalRule> globalDropRules;

	@XmlTransient
	private List<GlobalRule> gdRules = new ArrayList<GlobalRule>();

	void afterUnmarshal(Unmarshaller u, Object parent) {
		for (GlobalRule gr : globalDropRules) {
			gdRules.add(gr);
		}
		globalDropRules.clear();
		globalDropRules = null;
	}

	public void processRules(Map<Integer, NpcTemplate> npcs) {
		List<NpcTemplate> npcList = new ArrayList<NpcTemplate>();
		npcList.addAll(npcs.values());
		for (GlobalRule gr : gdRules) {
			if (gr.getGlobalRuleNpcNames()!= null) {
				List<GlobalDropNpc> allowedNpcs = getAllowedNpcs(gr, npcList);
				if (!allowedNpcs.isEmpty()) {
					gr.setNpcs(new GlobalDropNpcs());
					gr.getGlobalRuleNpcs().addNpcs(allowedNpcs);
					gr.getGlobalRuleNpcNames().getGlobalDropNpcNames().clear();
				}
			}
		}
	}
	
	private List<GlobalDropNpc> getAllowedNpcs (GlobalRule rule , List<NpcTemplate> npcs) {
		List<GlobalDropNpc> allowedNpcs = new ArrayList<>();
		if (rule.getGlobalRuleNpcs()!= null) {
			allowedNpcs = rule.getGlobalRuleNpcs().getGlobalDropNpcs();
		}
		if (rule.getGlobalRuleNpcNames() != null) {
			for (GlobalDropNpcName gdNpcName : rule.getGlobalRuleNpcNames().getGlobalDropNpcNames()) {
				List<NpcTemplate> matchesNpcs = new ArrayList<>();
				switch(gdNpcName.getFunction()) {
					case CONTAINS:
						matchesNpcs = npcs.stream().filter(n -> gdNpcName.getValue().toLowerCase().contains(n.getName())).collect(Collectors.toList());
						break;
					case END_WITH:
						matchesNpcs = npcs.stream().filter(n -> gdNpcName.getValue().toLowerCase().endsWith(n.getName())).collect(Collectors.toList());
						break;
					case START_WITH:
						matchesNpcs = npcs.stream().filter(n -> gdNpcName.getValue().toLowerCase().startsWith(n.getName())).collect(Collectors.toList());
						break;
					case EQUALS:
						matchesNpcs = npcs.stream().filter(n -> gdNpcName.getValue().toLowerCase().equalsIgnoreCase(n.getName())).collect(Collectors.toList());
						break;
				}
			for (NpcTemplate npc : matchesNpcs) {
					GlobalDropNpc gdNpc = new GlobalDropNpc();
					gdNpc.setNpcId(npc.getTemplateId());
					if (!allowedNpcs.contains(gdNpc)) {
						allowedNpcs.add(gdNpc);
					}
				}
			}
		}		
		return allowedNpcs;
	}

	/**
	 * Gets the value of the globalDrop property.
	 */
	public List<GlobalRule> getAllRules() {
		return gdRules;
	}

	public int size() {
		return gdRules.size();
	}
}
