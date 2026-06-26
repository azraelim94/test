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
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with aion-emu.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.templates.npc;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlID;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import org.lightning.digital.game.engines.ai.models.AiNames;
import org.lightning.digital.game.model.DialogAction;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.drop.NpcDrop;
import org.lightning.digital.game.model.items.NpcEquippedGear;
import org.lightning.digital.game.model.templates.BoundRadius;
import org.lightning.digital.game.model.templates.VisibleObjectTemplate;
import org.lightning.digital.game.model.templates.stats.KiskStatsTemplate;
import org.lightning.digital.game.model.templates.stats.NpcStatsTemplate;

/**
 * @author Luno
 */
@XmlAccessorType(XmlAccessType.NONE)
@XmlRootElement(name = "npc_template")
public class NpcTemplate extends VisibleObjectTemplate {

	private int npcId;

	@XmlAttribute(name = "level", required = true)
	private byte level;

	@XmlAttribute(name = "name_id", required = true)
	private int nameId;

	@XmlAttribute(name = "title_id")
	private int titleId;

	@XmlAttribute(name = "name")
	private String name;

	@XmlAttribute(name = "group_drop")
	private GroupDropType groupDrop;

	@XmlAttribute(name = "height")
	private float height = 1;
	
	@XmlElement(name = "stats")
	private NpcStatsTemplate statsTemplate;

	@XmlElement(name = "equipment")
	private NpcEquippedGear equipment;

	@XmlElement(name = "kisk_stats")
	private KiskStatsTemplate kiskStatsTemplate;

	@XmlElement(name = "ammo_speed")
	private int ammoSpeed = 0;

	@XmlAttribute(name = "rank")
	private NpcRank rank;

	@XmlAttribute(name = "rating")
	private NpcRating rating;

	@XmlAttribute(name = "srange")
	private int aggrorange;

	@XmlAttribute(name = "arange")
	private int attackRange;

	@XmlAttribute(name = "arate")
	private int attackRate;

	@XmlAttribute(name = "adelay")
	private int attackDelay;
	
	@XmlAttribute(name = "mobile_event")
	private int mobileEvent;
	
	@XmlAttribute(name = "flag_type")
	private int flagType;
	
	@XmlAttribute(name = "war_flag")
	private int warFlagGroupId;
	
	/*	@XmlAttribute(name = "item_upgrade")
	private int itemUpgrade;*/

	@XmlAttribute(name = "hpgauge")
	private int hpGauge;

	@XmlAttribute(name = "tribe")
	private TribeClass tribe;

	@XmlAttribute(name = "ai")
	private String ai = AiNames.DUMMY_NPC.getName();

	@XmlAttribute
	private Race race = Race.NONE;

	@XmlAttribute
	private int state;

	@XmlAttribute
	private boolean floatcorpse;

	@XmlAttribute(name = "on_mist")
	private Boolean onMist;	

	@XmlElement(name = "bound_radius")
	private BoundRadius boundRadius;

	@XmlAttribute(name = "type")
	private NpcTemplateType npcTemplateType;

	@XmlAttribute(name = "abyss_type")
	private AbyssNpcType abyssNpcType;

	@XmlElement(name = "talk_info")
	private TalkInfo talkInfo;

	@XmlElement(name = "massive_loot")
	private MassiveLoot massiveLoot;
	
	@XmlTransient
	private NpcDrop npcDrop;

	@Override
	public int getTemplateId() {
		return npcId;
	}

	@Override
	public int getNameId() {
		return nameId;
	}

	public int getTitleId() {
		return titleId;
	}
	
	public void setTitleId(int value) {
		this.titleId = value;
	}

	@Override
	public String getName() {
		return name;
	}

	public float getHeight() {
		return height;
	}

	public NpcEquippedGear getEquipment() {
		return equipment;
	}

	public byte getLevel() {
		return level;
	}
	
	public void setLevel(byte value) {
		this.level = value;
	}

	public NpcStatsTemplate getStatsTemplate() {
		return statsTemplate;
	}

	public void setStatsTemplate(NpcStatsTemplate statsTemplate) {
		this.statsTemplate = statsTemplate;
	}

	public KiskStatsTemplate getKiskStatsTemplate() {
		return kiskStatsTemplate;
	}

	public TribeClass getTribe() {
		return tribe;
	}

	public String getAi() {
		// TODO: npc_template repars
		return (!"noaction".equals(ai) && level > 1 && getAbyssNpcType().equals(AbyssNpcType.TELEPORTER)) ? "siege_teleporter" : ai;
	}

	@Override
	public String toString() {
		return "Npc Template id: " + npcId + " name: " + name;
	}

	@XmlID
	@XmlAttribute(name = "npc_id", required = true)
	private void setXmlUid(String uid) {
		/*
		 * This method is used only by JAXB unmarshaller. I couldn't set annotations at field, because ID must be a string.
		 */
		npcId = Integer.parseInt(uid);
	}

	public final NpcRank getRank() {
		return rank;
	}

	public final NpcRating getRating() {
		return rating;
	}

	public int getAggroRange() {
		return aggrorange;
	}

	public int getMinimumShoutRange() {
		if (aggrorange < 10)
			return 10;
		return aggrorange;
	}

	public int getAttackRange() {
		return attackRange;
	}

	public void setAttackRange(int value) {
		this.attackRange = value;
	}

	public int getAttackRate() {
		return attackRate;
	}

	public int getAttackDelay() {
		return attackDelay;
	}
	
	public int getMobileEvent() {
		return mobileEvent;
	}
	
	public int getFlagType() {
		return flagType;
	}
	
	public int getWarFlag() {
		return warFlagGroupId;
	}
	/*
	public int getItemUpgrade() {
		return itemUpgrade;
	}*/

	public int getHpGauge() {
		return hpGauge;
	}

	public Race getRace() {
		return race;
	}
	
	public void setRace(Race value) {
		this.race = value;
	}

	@Override
	public int getState() {
		return state;
	}

	@Override
	public BoundRadius getBoundRadius() {
		// TODO all npcs should have BR in xml
		return boundRadius != null ? boundRadius : super.getBoundRadius();
	}

	public NpcTemplateType getNpcTemplateType() {
		return npcTemplateType != null ? npcTemplateType : NpcTemplateType.NONE;
	}

	public AbyssNpcType getAbyssNpcType() {
		return abyssNpcType != null ? abyssNpcType : AbyssNpcType.NONE;
	}

	public final int getTalkDistance() {
		if (talkInfo == null)
			return 2;
		return talkInfo.getDistance();
	}

	public int getTalkDelay() {
		if (talkInfo == null)
			return 0;
		return talkInfo.getDelay();
	}

	public List<Integer> getFuncDialogIds() {
		if (talkInfo == null)
			return null;
		return talkInfo.getFuncDialogIds();
	}

	public boolean hasBuyList() {
		if (getFuncDialogIds() == null)
			return false;
		return getFuncDialogIds().contains(DialogAction.BUY.id());
	}

	public boolean hasSellList() {
		if (getFuncDialogIds() == null)
			return false;
		return getFuncDialogIds().contains(DialogAction.SELL.id()) || getFuncDialogIds().contains(DialogAction.BUY.id());
	}

	public boolean hasTradeInList() {
		if (getFuncDialogIds() == null)
			return false;
		return getFuncDialogIds().contains(DialogAction.TRADE_IN.id());
	}

	public boolean hasPurchaseList() {
		if (getFuncDialogIds() == null)
			return false;
		return getFuncDialogIds().contains(DialogAction.TRADE_SELL_LIST.id());
	}

	public final int getMassiveLootCount() {
		if (massiveLoot == null)
			return 0;
		return MassiveLoot.getMLootCount();
	}
 
	public int getMassiveLootItem() {
		if (massiveLoot == null)
			return 0;
		return MassiveLoot.getMLootItem();
	}

	public int getMassiveLootMinLevel() {
		if (massiveLoot == null)
			return 0;
		return MassiveLoot.getMLootMinLevel();
	}
	
	public int getMassiveLootMaxLevel() {
		if (massiveLoot == null)
			return 0;
		return MassiveLoot.getMLootMaxLevel();
	}
	
	/**
	 * @return the npcDrop
	 */
	public NpcDrop getNpcDrop() {
		return npcDrop;
	}

	/**
	 * @param npcDrop
	 *          the npcDrop to set
	 */
	public void setNpcDrop(NpcDrop npcDrop) {
		this.npcDrop = npcDrop;
	}

	/**
	 * @return if no data is present for the talk
	 */
	public boolean canInteract() {
		return talkInfo != null;
	}

	/**
	 * @return the hasDialog
	 */
	public boolean isDialogNpc() {
		if (talkInfo == null)
			return false;
		return talkInfo.isDialogNpc();
	}

	public TalkInfo getTalkInfo() {
		return talkInfo;
	}
	
	public MassiveLoot getMassiveLoot() {
		return massiveLoot;
	}

	/**
	 * @return the floatcorpse
	 */
	public boolean isFloatCorpse() {
		return floatcorpse;
	}

	public Boolean getMistSpawnCondition() {
		return onMist;
	}
	
	public GroupDropType getGroupDrop() {
			return groupDrop;
		}
	

}
