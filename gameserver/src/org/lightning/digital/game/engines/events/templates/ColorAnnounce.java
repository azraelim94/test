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

import org.lightning.digital.game.model.Color;
import org.lightning.digital.game.model.gameobjects.player.Language;

/**
 * @author WeRn
 *
 */
@XmlRootElement(name = "color_announces")
public class ColorAnnounce {

	@XmlAttribute(name = "language")
	private Language lang;
	
	@XmlAttribute(name = "time")
	private long time;
	
	@XmlAttribute(name = "color")
	private Color color;
	
	@XmlAttribute(name = "text")
	private String text;
	
	public Language getLang() {
		return lang;
	}
	
	public long getTime() {
		return time;
	}
	
	public long getTimeToMills() {
		return time * 60 * 1000;
	}
	
	public Color getColor() {
		return color;
	}
	
	public String getText() {
		return text;
	}
}
