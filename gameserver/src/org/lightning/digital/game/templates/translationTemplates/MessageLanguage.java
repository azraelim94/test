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

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.model.gameobjects.player.Language;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "message_language")
public class MessageLanguage {

	@XmlAttribute(name = "language")
	private Language lang;
	
	@XmlAttribute(name = "message")
	private String message;
	
	public Language getLanguage() {
		return lang;
	}
	
	public String getMessage() {
		return message;
	}
}
