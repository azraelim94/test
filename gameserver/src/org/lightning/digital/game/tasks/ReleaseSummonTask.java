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
package org.lightning.digital.game.tasks;

import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.VisibleObject;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.summons.UnsummonType;
import org.lightning.digital.game.network.aion.serverpackets.SM_SUMMON_OWNER_REMOVE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SUMMON_PANEL_REMOVE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.utils.PacketSendUtility;

/**
 * @author WeRn
 *
 */
public class ReleaseSummonTask implements Runnable {

	private Summon owner;
	private UnsummonType unsummonType;
	private Player master;
	private VisibleObject target;
	private boolean isAttacked;

	public ReleaseSummonTask(Summon owner, UnsummonType unsummonType, boolean isAttacked) {
		this.owner = owner;
		this.unsummonType = unsummonType;
		this.master = owner.getMaster();
		this.target = master.getTarget();
		this.isAttacked = isAttacked;
	}

	@Override
	public void run() {
		
		int summonedBySkillId = owner.getSummonedBySkillId();
		
		owner.getController().onDelete();
		owner.setMaster(null);
		master.setSummon(null);

		switch (unsummonType) {
			case COMMAND:
			case DISTANCE:
			case UNSPECIFIED:
				PacketSendUtility.sendPacket(master, SM_SYSTEM_MESSAGE.STR_SKILL_SUMMON_UNSUMMONED(owner.getNameId()));
				PacketSendUtility.sendPacket(master, new SM_SUMMON_PANEL_REMOVE(summonedBySkillId));
				PacketSendUtility.sendPacket(master, new SM_SUMMON_OWNER_REMOVE(owner.getObjectId()));

				//reset cooldown for summoning skill
				master.resetSkillCoolDown(summonedBySkillId);
				
				// TODO temp till found on retail
				if (target instanceof Creature) {
					final Creature lastAttacker = (Creature) target;
					if (!master.getLifeStats().isAlreadyDead() && !lastAttacker.getLifeStats().isAlreadyDead() && isAttacked) {
						ThreadPoolManager.getInstance().schedule(() -> {
							lastAttacker.getAggroList().addHate(master, 1);
						}, 1000);
					}
				}
				break;
			case LOGOUT:
				break;
		}
	}

}
