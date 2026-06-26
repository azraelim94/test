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

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.model.gameobjects.player.Language;


/**
 * @author ViAl
 *
 */
@XmlRootElement(name = "description")
public class Description {
	
	@XmlAttribute(name = "language")
	private Language lang;
	@XmlAttribute(name = "name")
	private String name;
	@XmlAttribute(name = "announce")
	private String announce;
	@XmlAttribute(name = "dialog")
	private String dialog;
	
	public Language getLanguage() {
		return lang;
	}
	
	public String getName() {
		return name;
	}
	
	public String getAnnounce() {
		return announce;
	}

	public String getDialog() {
		return dialog;
	}
}
