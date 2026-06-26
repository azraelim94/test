/**
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.skill.PlayerSkillEntry;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;

/**
 * In this packet Server is sending Skill Info?
 * 
 * @author ATracer,MrPoke, modified by bobobear
 */
public class SM_SKILL_LIST extends AionServerPacket {

	private PlayerSkillEntry[] skillList;
	private int messageId;
	private int skillNameId;
	private String skillLvl;
	public static final int YOU_LEARNED_SKILL = 1300050;
	boolean isNew = false;
	boolean isAutolearn = false;
	private String lvlMsg;

	/**
	 * This constructor is used on player entering the world Constructs new <tt>SM_SKILL_LIST </tt> packet
	 */
	public SM_SKILL_LIST(Player player, PlayerSkillEntry[] basicSkills) {
		this.skillList = player.getSkillList().getBasicSkills();
		this.messageId = 0;
		this.isAutolearn = true;
	}

	public SM_SKILL_LIST(Player player, PlayerSkillEntry stigmaSkill) {
		this.skillList = new PlayerSkillEntry[] { stigmaSkill };
		this.messageId = 0;
		this.isAutolearn = false;
	}

	public SM_SKILL_LIST(PlayerSkillEntry skillListEntry, int messageId, String lvlMsg, boolean isAutolearn, boolean isNew) {
		this.skillList = new PlayerSkillEntry[] { skillListEntry };
		this.messageId = messageId;
		this.skillNameId = DataManager.SKILL_DATA.getSkillTemplate(skillListEntry.getSkillId()).getNameId();
		this.skillLvl = String.valueOf(skillListEntry.getSkillLevel());
		this.lvlMsg = lvlMsg; //used for stigma
		this.isAutolearn = isAutolearn;
		this.isNew = isNew;
	}

	@Override
	protected void writeImpl(AionConnection con) {

		final int size = skillList.length;
		writeH(size); // skills list size
		writeC(isAutolearn ? 1 : 0); // 1 all learned skills, 0 skills can be learned ?

		if (size > 0) {
			for (PlayerSkillEntry entry : skillList) {
				writeH(entry.getSkillId());// id
				writeH(entry.getSkillLevel());// lvl
				writeC(0x00);
				int extraLevel = entry.getExtraLvl();
				writeC(extraLevel);
				if (isNew && extraLevel == 0 && !entry.isStigma())
					writeD((int) (System.currentTimeMillis() / 1000)); // Learned date NCSoft......
				else
					writeD(0);
				
				int skillType = entry.getSkillType();
				if (CustomConfig.REQ_STIGMA_STONE && entry.isStigma())
					skillType = 1;
				writeC(skillType); //0 == normal skill , 1 == stigma skill , 3 == linked stigma skill (7 slot when player equip all chargeable stigma
			}
		}
		writeD(messageId);
		if (messageId != 0) { 
			writeH(0x24); // unk
			writeD(skillNameId);
			writeH(0x00);
			writeS(lvlMsg!= null? lvlMsg : skillLvl);
			writeH(0x00); // 4.8 - could be S as well if empty
		}
	}
}
