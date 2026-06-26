/**
 * This file is part of aion-lightning <aion-lightning.org>.
 *
 *  aion-lightning is free software: you can redistribute it and/or modify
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
 *  along with aion-lightning.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.lightning.digital.game.dataholders;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.lightning.digital.game.configs.main.DropConfig;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.drop.Drop;
import org.lightning.digital.game.model.drop.DropGroup;
import org.lightning.digital.game.model.drop.NpcDrop;
import org.lightning.digital.game.model.drop.NpcDrop.ReplaceType;
import org.lightning.digital.game.model.templates.npc.NpcTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author MrPoke
 */
@XmlRootElement(name = "npc_drops")
@XmlAccessorType(XmlAccessType.FIELD)
public class NpcDropData {

	private static Logger log = LoggerFactory.getLogger(DataManager.class);
	
	@XmlElement(name = "npc_drop")
	private List<NpcDrop> npcDrop;

	/**
	 * @return the npcDrop
	 */
	public List<NpcDrop> getNpcDrop() {
		return npcDrop;
	}
	
	public NpcDrop getNpcDrop(int npcId) {
		for(NpcDrop drop : npcDrop)
			if(drop.getNpcId() == npcId)
				return drop;
		return null;
	}

	/**
	 * @param npcDrop
	 *          the npcDrop to set
	 */
	public void setNpcDrop(List<NpcDrop> npcDrop) {
		this.npcDrop = npcDrop;
	}

	public int size() {
		return npcDrop.size();
	}

	public static NpcDropData load() {

		List<Drop> drops = new ArrayList<Drop>();
		List<String> names = new ArrayList<String>();
		List<NpcDrop> npcDrops = new ArrayList<NpcDrop>();
		FileChannel roChannel = null;
		MappedByteBuffer buffer;

		try (RandomAccessFile file = new RandomAccessFile("data/static_data/npc_drop.dat", "r")) {
			roChannel = file.getChannel();
			int size = (int) roChannel.size();
			buffer = roChannel.map(FileChannel.MapMode.READ_ONLY, 0, size).load();
			buffer.order(ByteOrder.LITTLE_ENDIAN);
			int count = buffer.getInt();
			for (int i = 0; i < count; i++) {
				drops.add(Drop.load(buffer));
			}

			count = buffer.getInt();

			for (int i = 0; i < count; i++) {
				int lenght = buffer.get();
				byte[] byteString = new byte[lenght];
				buffer.get(byteString);
				String name = new String(byteString);
				names.add(name);
			}

			count = buffer.getInt();
			for (int i = 0; i < count; i++) {
				int npcId = buffer.getInt();

				int groupCount = buffer.getInt();
				List<DropGroup> dropGroupList = new ArrayList<DropGroup>(groupCount);
				for (int groupIndex = 0; groupIndex < groupCount; groupIndex++) {
					Race race;
					byte raceId = buffer.get();
					switch (raceId) {
						case 0:
							race = Race.ELYOS;
							break;
						case 1:
							race = Race.ASMODIANS;
							break;
						default:
							race = Race.PC_ALL;
					}

					boolean useCategory = buffer.get() == 1 ? true : false;
					String groupName = names.get(buffer.getShort());
					int newMaxItems = buffer.getInt();
					int oldMaxItems = 1;
					int maxItems = DropConfig.DROP_ENABLE_SUPPORT_NEW_NPCDROPS_FILES ? newMaxItems : oldMaxItems;
					
					int dropCount = buffer.getInt();
					List<Drop> dropList = new ArrayList<Drop>(dropCount);
					for (int dropIndex = 0; dropIndex < dropCount; dropIndex++) {
						dropList.add(drops.get(buffer.getInt()));
					}
					DropGroup dropGroup = new DropGroup(dropList, race, useCategory, groupName, maxItems);
					dropGroupList.add(dropGroup);
				}
				NpcDrop npcDrop = new NpcDrop(dropGroupList, npcId);
				npcDrops.add(npcDrop);
				
				NpcDrop customDrop = DataManager.CUSTOM_NPC_DROP.getNpcDrop(npcId);
				if(customDrop != null)
					mergeWithCustomDrop(npcDrop, customDrop);
				
				NpcTemplate npcTemplate = DataManager.NPC_DATA.getNpcTemplate(npcId);
				if (npcTemplate != null) {
					npcTemplate.setNpcDrop(npcDrop);
				}
			}
			drops.clear();
			drops = null;
			names.clear();
			names = null;
		}
		catch (FileNotFoundException e) {
			log.error("Drop loader: Missing npc_drop.dat!!!");
		}
		catch (IOException e) {
			log.error("Drop loader: IO error in drop Loading.");
		}
		NpcDropData dropData = new NpcDropData();
		log.info("Drop loader: Npc drops loading done.");
		dropData.setNpcDrop(npcDrops);
		return dropData;

	}
	
	private static void mergeWithCustomDrop(NpcDrop originalDrop, NpcDrop customDrop) {
		if(customDrop.getReplaceType() == ReplaceType.FULL) {
			originalDrop.getDropGroup().clear();
			originalDrop.getDropGroup().addAll(customDrop.getDropGroup());
		}
		else if(customDrop.getReplaceType() == ReplaceType.PARTIAL) {
			List<DropGroup> toDel = new ArrayList<DropGroup>();
			for(DropGroup customDg : customDrop.getDropGroup()) {
				for(DropGroup originalDg : originalDrop.getDropGroup()) {
					if(originalDg.getGroupName().equals(customDg.getGroupName())) {
						toDel.add(originalDg);
					}
				}
			}
			originalDrop.getDropGroup().removeAll(toDel);
			originalDrop.getDropGroup().addAll(customDrop.getDropGroup());
			toDel.clear();
			toDel = null;
		}
	}
	
}
