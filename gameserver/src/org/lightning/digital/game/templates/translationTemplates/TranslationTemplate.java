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
package org.lightning.digital.game.templates.translationTemplates;

import java.util.List;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.TranslationType;
import org.lightning.digital.game.model.gameobjects.player.Language;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name ="translation_template")
public class TranslationTemplate {
	
	@XmlElement(name = "message_language")
	private List<MessageLanguage> languages;
	
	@XmlAttribute(name = "id")
	private int id;
	
	@XmlAttribute(name = "color")
	private Color color;
	
	@XmlAttribute(name = "message_type")
	private TranslationType messageType;

	public List<MessageLanguage> getLanguages() {
		return languages;
	}
	
	public int getId() {
		return id;
	}
	
	public Color getColor() {
		return color;
	}

	public TranslationType getMessageType() {
		return messageType;
	}
	
	public MessageLanguage getNpcLanguage(Language lang) {
		for(MessageLanguage desc : languages)
			if(desc.getLanguage() == lang)
				return desc;
		return languages.get(0);
	}
}
