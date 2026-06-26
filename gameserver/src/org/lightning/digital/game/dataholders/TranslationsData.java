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
import org.lightning.digital.game.templates.translationTemplates.TranslationTemplate;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "translation_templates")
public class TranslationsData {
	
	@XmlElement(name ="translation_template")
	private List<TranslationTemplate> templates;

	private Map<Integer, TranslationTemplate> messageLanguage = new HashMap<>();
	
	void afterUnmarshal(Unmarshaller u, Object parent) {
		if(templates == null)
			templates = new ArrayList<TranslationTemplate>();
		for(TranslationTemplate lang : templates) {
			if (messageLanguage.containsKey(lang.getId())) {
				throw new GameServerError("An message with this ID: " + lang.getId() + " already exists in the list. The message cannot be repeated.");
			}
			messageLanguage.put(lang.getId(), lang);
		}
		templates.clear();
		templates = null;
	}
	
	public TranslationTemplate getMessagesLanguage(int id) {
		return messageLanguage.get(id);
	}
	
	public Collection<TranslationTemplate> getMessages() {
		return messageLanguage.values();
	}
	
	public int size() {
		return this.messageLanguage.size();
	}
}
