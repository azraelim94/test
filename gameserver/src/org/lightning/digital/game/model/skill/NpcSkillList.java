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
package org.lightning.digital.game.model.skill;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.templates.npcskill.NpcSkillTemplate;
import org.lightning.digital.game.model.templates.npcskill.NpcSkillTemplates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;

/**
 * @author ATracer
 */
public class NpcSkillList implements SkillList<Npc> {

	private static final Logger log = LoggerFactory.getLogger(NpcSkillList.class);

	private List<NpcSkillEntry> skills;

	public NpcSkillList(Npc owner) {
		initSkillList(owner.getNpcId(), DataManager.NPC_SKILL_DATA.getNpcSkillList(owner.getNpcId()));
	}
	
	public NpcSkillList(Npc owner, NpcSkillTemplates skillTemplates) {
		initSkillList(owner.getNpcId(), skillTemplates);
	}

	private void initSkillList(int npcId, NpcSkillTemplates npcSkillList) {
		if (npcSkillList != null) {
			initSkills();
			for (int index = npcSkillList.getNpcSkills().size() - 1; index >= 0 ; index--) {
				NpcSkillTemplate template = npcSkillList.getNpcSkills().get(index);
				if (DataManager.SKILL_DATA.getSkillTemplate(template.getSkillid()) == null) {
					log.warn("Missing skill " + template.getSkillid() + " for npc " + npcId);
					npcSkillList.getNpcSkills().remove(index);
					continue;
				}
				skills.add(new NpcSkillTemplateEntry(template));
			}
		}
	}

	@Override
	public boolean addSkill(Npc creature, int skillId, int skillLevel) {
		initSkills();
		skills.add(new NpcSkillParameterEntry(skillId, skillLevel));
		return true;
	}

	@Override
	public boolean removeSkill(int skillId) {
		Iterator<NpcSkillEntry> iter = skills.iterator();
		while (iter.hasNext()) {
			NpcSkillEntry next = iter.next();
			if (next.getSkillId() == skillId) {
				iter.remove();
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean isSkillPresent(int skillId) {
		if (skills == null) {
			return false;
		}
		return getSkill(skillId) != null;
	}

	@Override
	public int getSkillLevel(int skillId) {
		return getSkill(skillId).getSkillLevel();
	}

	@Override
	public int size() {
		return skills != null ? skills.size() : 0;
	}

	private void initSkills() {
		if (skills == null) {
			skills = new ArrayList<NpcSkillEntry>();
		}
	}

	public NpcSkillEntry getRandomSkill() {
		if (skills == null || skills.size() == 0)
			return null;
		return skills.get(Rnd.get(0, skills.size() - 1));
	}
	
	public NpcSkillEntry getSkillOnPosition(int position) {
		if (skills == null || skills.size() == 0)
			return null;
		if (position >= skills.size())
			position = skills.size() - 1;
		
		return skills.get(position);
	}

	private SkillEntry getSkill(int skillId) {
		for (SkillEntry entry : skills) {
			if (entry.getSkillId() == skillId) {
				return entry;
			}
		}
		return null;
	}
	
	public NpcSkillEntry getUseInSpawnedSkill() {
		if(this.skills == null)
			return null;
		Iterator<NpcSkillEntry> iter = skills.iterator();
		while (iter.hasNext()) {
			NpcSkillEntry next = iter.next();
			NpcSkillTemplateEntry tmpEntry = (NpcSkillTemplateEntry) next;
			if (tmpEntry.UseInSpawned()) {
				return next;
			}
		}
		return null;
	}

}
