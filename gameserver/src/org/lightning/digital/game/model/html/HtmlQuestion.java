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
package org.lightning.digital.game.model.html;

import java.sql.Timestamp;

import org.lightning.digital.game.model.Gender;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;

/**
 * @author WeRn
 *
 */
public class HtmlQuestion {

	private int id;
	private String title;
	private String text;
	private Timestamp startDate;
	private Timestamp endDate;
	private PlayerClass playerClass;
	private Race race;
	private int minLevel;
	private int maxLevel;
	private Gender gender;
	private boolean enable;
	private HTMLVisibleType type;
	
	public HtmlQuestion() {}

	public HtmlQuestion(int id, String title, String text, Timestamp startDate, Timestamp endDate,
			PlayerClass playerClass, Race race, int minLevel, int maxLevel, Gender gender, boolean enable,
			HTMLVisibleType type) {
		this.id = id;
		this.title = title;
		this.text = text;
		this.startDate = startDate;
		this.endDate = endDate;
		this.playerClass = playerClass;
		this.race = race;
		this.minLevel = minLevel;
		this.maxLevel = maxLevel;
		this.gender = gender;
		this.enable = enable;
		this.type = type;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public Timestamp getStartDate() {
		return startDate;
	}

	public void setStartDate(Timestamp startDate) {
		this.startDate = startDate;
	}

	public Timestamp getEndDate() {
		return endDate;
	}

	public void setEndDate(Timestamp endDate) {
		this.endDate = endDate;
	}

	public PlayerClass getPlayerClass() {
		return playerClass;
	}

	public void setPlayerClass(PlayerClass playerClass) {
		this.playerClass = playerClass;
	}

	public Race getRace() {
		return race;
	}

	public void setRace(Race race) {
		this.race = race;
	}

	public int getMinLevel() {
		return minLevel;
	}

	public void setMinLevel(int minLevel) {
		this.minLevel = minLevel;
	}

	public int getMaxLevel() {
		return maxLevel;
	}

	public void setMaxLevel(int maxLevel) {
		this.maxLevel = maxLevel;
	}

	public Gender getGender() {
		return gender;
	}

	public void setGender(Gender gender) {
		this.gender = gender;
	}

	public boolean isEnable() {
		return enable;
	}

	public void setEnable(boolean enable) {
		this.enable = enable;
	}

	public HTMLVisibleType getType() {
		return type;
	}

	public void setType(HTMLVisibleType type) {
		this.type = type;
	}
}
