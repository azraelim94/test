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
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.ArrayList;
import java.util.Map;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * @author ATracer, nrg
 */
public class SM_SKILL_COOLDOWN extends AionServerPacket {

	private Map<Integer, Long> cooldowns;
	
	private boolean onLogin;

	public SM_SKILL_COOLDOWN(Map<Integer, Long> cooldowns, boolean onLogin) {
		this.cooldowns = cooldowns;
		this.onLogin = onLogin;
	}
	
	public SM_SKILL_COOLDOWN(Map<Integer, Long> cooldowns) {
		this(cooldowns, false);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected void writeImpl(AionConnection con) {
		writeH(calculateSize());
		writeC(1); // unk 0 or 1
		long currentTime = System.currentTimeMillis();
		for (Map.Entry<Integer, Long> entry : cooldowns.entrySet()) {
			int left = (int) ((entry.getValue() - currentTime) / 1000);
			ArrayList<Integer> skillsWithCooldown = DataManager.SKILL_DATA.getSkillsForCooldownId(entry.getKey());

			for (int index = 0; index < skillsWithCooldown.size(); index++) {
				int skillId = skillsWithCooldown.get(index);
				writeH(skillId);
				writeD(left > 0 ? left : 0);
				writeD(onLogin ? 0 :DataManager.SKILL_DATA.getSkillTemplate(skillId).getCooldown());
			}
		}
	}

	private int calculateSize() {
		int size = 0;
		for (Map.Entry<Integer, Long> entry : cooldowns.entrySet()) {
			size += DataManager.SKILL_DATA.getSkillsForCooldownId(entry.getKey()).size();
		}
		return size;
	}

}
