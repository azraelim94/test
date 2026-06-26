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
package org.lightning.digital.game.model.gameobjects.player;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.stats.calc.StatOwner;
import org.lightning.digital.game.model.templates.stats.ModifiersTemplate;

/**
 * @author Rolandas
 */
public class AbsoluteStatOwner implements StatOwner {

	Player target;
	ModifiersTemplate template;
	boolean isActive = false;

	public AbsoluteStatOwner(Player player, int templateId) {
		this.target = player;
		setTemplate(templateId);
	}

	public boolean isActive() {
		return isActive;
	}

	public void setTemplate(int templateId) {
		if (isActive)
			cancel();
		this.template = DataManager.ABSOLUTE_STATS_DATA.getTemplate(templateId);
	}

	public void apply() {
		if (template == null)
			return;
		target.getGameStats().addEffect(this, template.getModifiers());
		isActive = true;
	}

	public void cancel() {
		if (template == null)
			return;
		target.getGameStats().endEffect(this);
		isActive = false;
	}

}
