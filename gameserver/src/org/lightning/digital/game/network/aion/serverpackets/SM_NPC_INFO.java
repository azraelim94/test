/*
 * This file is part of aion-emu <aion-emu.com>.
 *
 *  aion-emu is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  aion-emu is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;
import org.lightning.digital.game.configs.administration.DeveloperConfig;
import org.lightning.digital.game.model.CreatureType;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemSlot;
import org.lightning.digital.game.model.items.NpcEquippedGear;
import org.lightning.digital.game.model.templates.BoundRadius;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.lightning.digital.game.model.templates.spawns.SpawnTemplate;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.services.TownService;
import org.lightning.digital.game.services.WorldActionService;

/**
 * This packet is displaying visible npc/monsters.
 *
 * @author WeRn
 */
public class SM_NPC_INFO extends AionServerPacket {

	private final Creature npc;
	private final NpcTemplate npcTemplate;
	private final int npcId;
	private int creatorId;
	private String masterName = StringUtils.EMPTY;
	private int npcTypeId;

	public SM_NPC_INFO(Npc npc, Player player) {
		this.npc = npc;
		npcTemplate = npc.getObjectTemplate();
		npcTypeId = npc.getType(player);
		npcId = npc.getNpcId();
		creatorId = npc.getCreatorId();
		masterName = npc.getMasterName();
	}

	public SM_NPC_INFO(Summon summon, Player player) {
		this.npc = summon;
		npcTemplate = summon.getObjectTemplate();
		npcId = summon.getNpcId();
		Player owner = summon.getMaster();
		if (owner != null) {
			boolean enemy = !player.getRace().equals(owner.getRace()) || player.isEnemy(owner);
			npcTypeId = enemy ? CreatureType.ATTACKABLE.getId() : CreatureType.SUPPORT.getId();
			creatorId = owner.getObjectId();
			if (WorldActionService.getInstance().isPlayerNameOverride(owner))
				masterName = WorldActionService.getInstance().getPlayerName(owner);
			else
				masterName = owner.getName();
			owner.getGameStats().getMovementSpeedFloat();
		} else {
			masterName = "LOST";
		}
	}

	@Override
	protected void writeImpl(AionConnection con) {
		writeF(npc.getX());// x
		writeF(npc.getY());// y
		writeF(npc.getZ());// z
		writeD(npc.getObjectId());
		writeD(npcId);
		writeD(npcId);

		writeC(npcTypeId);

		writeH(npc.getState());// unk 65=normal,0x47 (71)= [dead npc ?]no drop,0x21(33)=fight state,0x07=[dead
		// monster?]
		// no drop
		// 3,19 - wings spread (NPCs)
		// 5,6,11,21 - sitting (NPC)
		// 7,23 - dead (no drop)
		// 8,24 - [dead][NPC only] - looks like some orb of light (no normal mesh)
		// 32,33 - fight mode

		writeC(npc.getHeading());
		writeD(npcTemplate.getNameId());
		writeD(npcTemplate.getTitleId());// TODO: implement fortress titles

		writeH(0x00);// unk
		writeC(0x00);// unk
		writeD(0x00);// unk

		/*
		 * Creator/Master Info (Summon, Kisk, Etc)
		 */
		writeD(creatorId);// creatorId - playerObjectId or House address
		
		Player activePlayer = con.getActivePlayer();
		if (activePlayer == null || activePlayer.getAccessLevel() >= DeveloperConfig.SPECIAL_DEVELOPER_ACCESS_LEVEL) {
			writeS("ID: " + npcId + " AI: " + npc.getAi2().getName()); // npc ID and AI display
		} else {
			writeS(masterName); // masterName
		}

		int maxHp = npc.getLifeStats().getMaxHp();
		int currHp = npc.getLifeStats().getCurrentHp();

		writeC((int) (100f * currHp / maxHp));// %hp
		writeD(npc.getGameStats().getMaxHp().getCurrent());
		writeC(npc.getLevel());// lvl

		NpcEquippedGear gear = npcTemplate.getEquipment();
		boolean hasWeapon = false;
		BoundRadius boundRadius = npcTemplate.getBoundRadius();

		if (gear == null) {
			writeD(0x00);
			writeF(boundRadius.getFront());
		} else {
			writeD(gear.getItemsMask());
			for (Entry<ItemSlot, ItemTemplate> item : gear) // getting it from template ( later if we make sure that
															// npcs
			// actually use items, we'll make Item from it )
			{
				hasWeapon = item.getValue().isWeapon();
				writeD(item.getValue().getTemplateId());
				writeD(0x00);
				writeD(0x00);
				writeH(0x00);
				writeH(0x00); // 4.7
			}
			// we don't know weapon dimensions, just add 0.1
			writeF(boundRadius.getFront() + 0.125f + (hasWeapon ? 0.1f : 0f));
		}

		writeF(npcTemplate.getHeight());
		writeF(npc.getGameStats().getMovementSpeedFloat());// speed

		writeH(npcTemplate.getAttackDelay());
		writeH(npcTemplate.getAttackDelay());

		writeC(npc.isFlag() ? 0x13 : npc.isNewSpawn() ? 0x01 : 0x00);

		/**
		 * Movement
		 */
		writeF(npc.getMoveController().getTargetX2());// x
		writeF(npc.getMoveController().getTargetY2());// y
		writeF(npc.getMoveController().getTargetZ2());// z
		writeC(npc.getMoveController().getMovementMask()); // move type

		SpawnTemplate spawn = npc.getSpawn();
		if (spawn == null)
			writeH(0);
		else
			writeH(spawn.getStaticId());
		writeC(0);
		writeC(0); // all unknown
		writeC(0);
		writeC(0);
		writeC(0);
		writeC(0);
		writeC(0);
		writeC(0);
		writeC(npc.getVisualState()); // visualState

		/**
		 * 1 : normal (kisk too) 2 : summon 32 : trap 64 : skill area 1024 : holy
		 * servant, noble energy
		 */
		writeH(npc.getNpcObjectType().getId());
		writeC(0x00); // unk
		writeD(npc.getTarget() == null ? 0 : npc.getTarget().getObjectId());
		writeD(TownService.getInstance().getTownIdByPosition(npc));
		writeD(0);// unk 4.7.5
	}

}