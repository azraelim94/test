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

import org.lightning.digital.game.GameServerError;
import org.lightning.digital.game.templates.npcLanguage.NpcLanguageTemplate;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "npc_language_templates")
public class NpcLanguageData {
	
	@XmlElement(name ="npc_language_template")
	private List<NpcLanguageTemplate> npcLanguages;

	private Map<Integer, NpcLanguageTemplate> npcLanguage = new HashMap<>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(npcLanguages == null)
			npcLanguages = new ArrayList<NpcLanguageTemplate>();
		for(NpcLanguageTemplate npcLang : npcLanguages) {
			if (npcLanguage.containsKey(npcLang.getNpcId())) {
				throw new GameServerError("An Npc with this ID: " + npcLang.getNpcId() + " already exists in the list. The NPC cannot be repeated.");
			}
			npcLanguage.put(npcLang.getNpcId(), npcLang);
		}
		npcLanguages.clear();
		npcLanguages = null;
	}
	
	public NpcLanguageTemplate getNpcLanguages(int npcId) {
		return npcLanguage.get(npcId);
	}
	
	public Collection<NpcLanguageTemplate> getNpcsLanguages() {
		return npcLanguage.values();
	}
	
	public int size() {
		return this.npcLanguage.size();
	}
}
