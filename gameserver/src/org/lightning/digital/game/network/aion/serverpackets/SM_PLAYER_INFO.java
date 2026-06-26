/**
 * This file is part of aion-unique <aion-unique.com>.
 *
 * aion-emu is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-emu is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-emu. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.network.aion.serverpackets;

import java.util.List;

import org.lightning.digital.game.configs.administration.AdminConfig;
import org.lightning.digital.game.model.actions.PlayerMode;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerAppearance;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.model.items.GodStone;
import org.lightning.digital.game.model.items.ItemSlot;
import org.lightning.digital.game.model.stats.calc.Stat2;
import org.lightning.digital.game.model.team.legion.LegionEmblemType;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionServerPacket;
import org.lightning.digital.game.services.SerialKillerService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.world.models.InstanceType;

/**
 * This packet is displaying visible players.
 *
 * @author -Nemesiss-, Avol, srx47 modified cura
 * @modified -Enomine- -Artur-
 */
public class SM_PLAYER_INFO extends AionServerPacket {

	/**
	 * Visible player
	 */
	private final Player player;
	private boolean enemy;

	/**
	 * Constructs new <tt>SM_PLAYER_INFO </tt> packet
	 *
	 * @param player actual player.
	 * @param enemy
	 */
	public SM_PLAYER_INFO(Player player, boolean enemy) {
		this.player = player;
		this.enemy = enemy;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected void writeImpl(AionConnection con) {
		Player activePlayer = con.getActivePlayer();
		if (activePlayer == null || player == null) {
			return;
		}
		PlayerCommonData pcd = player.getCommonData();

		final int raceId;
		if (player.getAdminNeutral() > 1 || activePlayer.getAdminNeutral() > 1) {
			raceId = activePlayer.getRace().getRaceId();
		}
		else if (activePlayer.isBandit()) {
			if (player.getRace() == activePlayer.getRace() && player != activePlayer) {
				raceId = (player.getRace().getRaceId() == 0 ? 1 : 0);
			} 
			else if (player != activePlayer) {
				raceId = player.getRace().getRaceId();
			} 
			else {
				raceId = activePlayer.getRace().getRaceId();
			}
		}
		else if (activePlayer.isEnemy(player)) {
			raceId = (activePlayer.getRace().getRaceId() == 0 ? 1 : 0);
		}
		else if (InstanceType.isInPeace(player))
			raceId = activePlayer.getRace().getRaceId();
		//TODO Race validation
		else
			raceId = player.getRace().getRaceId();

		final int genderId = pcd.getGender().getGenderId();
		final PlayerAppearance playerAppearance = player.getPlayerAppearance();

		writeF(player.getX());// x
		writeF(player.getY());// y
		writeF(player.getZ());// z
		writeD(player.getObjectId());
		/**
		 * A3 female asmodian A2 male asmodian A1 female elyos A0 male elyos
		 */
		writeD(pcd.getTemplateId());
		writeD(player.getRobotId());//RobotId
		/**
		 * Transformed state - send transformed model id Regular state - send player model id (from common data)
		 */
		if(WorldActionService.getInstance().isMorphOverride(player) && activePlayer.getObjectId() != player.getObjectId()) {
			writeD(WorldActionService.getInstance().getMorphId(player));
		}
		else {
			int model = player.getTransformModel().getModelId();
			writeD(model != 0 ? model : pcd.getTemplateId());
		}
		writeC(0x00); // new 2.0 Packet --- probably pet info?
		writeD(player.getTransformModel().getType().getId());
		writeC(enemy ? 0x00 : 0x26);

		writeC(raceId); // race
		writeC(pcd.getPlayerClass().getClassId());
		writeC(genderId); // sex
		writeH(player.getState());

		writeD(0);
		writeD(0);

		writeC(player.getHeading());

		if(WorldActionService.getInstance().isPlayerNameOverride(player))
			writeS(WorldActionService.getInstance().getPlayerName(player));
		else
			writeS(player.getName());
		
		if(WorldActionService.getInstance().isTitleOverride(player))
			writeH(WorldActionService.getInstance().getTitleId(player));
		else
			writeH(pcd.getTitleId());
		
		writeH(player.getCommonData().isHaveMentorFlag() ? 1 : 0);

		writeH(player.getCastingSkillId());

		if(WorldActionService.getInstance().isLegionNameOverride(player)) {
			writeD(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeS(WorldActionService.getInstance().getLegionName(activePlayer));
		}
		else if (player.getEventSettings().isBandit()) {
			writeD(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeS("\ue06e Bandit");
		}
		else if (player.getEventSettings().isOutcast()) {
			writeD(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeC(0);
			writeS("\ue022 Outcast");
		}
		else if (player.isLegionMember() && player.getAccessLevel() < AdminConfig.CUSTOMTAG_MIN_ACCESS_LEVEL) {
			writeD(player.getLegion().getLegionId());
			writeC(player.getLegion().getLegionEmblem().getEmblemId());
			writeC(player.getLegion().getLegionEmblem().getEmblemType().getValue());
			writeC(player.getLegion().getLegionEmblem().getEmblemType() == LegionEmblemType.DEFAULT ? 0x00 : 0xFF);
			writeC(player.getLegion().getLegionEmblem().getColor_r());
			writeC(player.getLegion().getLegionEmblem().getColor_g());
			writeC(player.getLegion().getLegionEmblem().getColor_b());
			writeS(player.getLegion().getLegionName());
		}
		else {
            if (player.isLegionMember() && player.getAccessLevel() >= AdminConfig.CUSTOMTAG_MIN_ACCESS_LEVEL && AdminConfig.CUSTOMTAG_ENABLE) {
                writeD(player.getLegion().getLegionId());
                writeC(player.getLegion().getLegionEmblem().getEmblemId());
                writeC(player.getLegion().getLegionEmblem().getEmblemType().getValue());
                writeC(player.getLegion().getLegionEmblem().getEmblemType() == LegionEmblemType.DEFAULT ? 0x00 : 0xFF);
                writeC(player.getLegion().getLegionEmblem().getColor_r());
    			writeC(player.getLegion().getLegionEmblem().getColor_g());
    			writeC(player.getLegion().getLegionEmblem().getColor_b());
                String accessLevelType = String.format("%s%s%s", player.getAccessLevelType().getLeftEmoji(), player.getAccessLevelType().getAccessName(), player.getAccessLevelType().getRightEmoji());
                writeS(accessLevelType);
            } else {
                writeB(new byte[12]);
            }
		}
		
		int maxHp = player.getLifeStats().getMaxHp();
		int currHp = player.getLifeStats().getCurrentHp();
		writeC(100 * currHp / maxHp);// %hp
		writeH(pcd.getDp());// current dp
		writeC(0x00);// unk (0x00)

		List<Item> items = player.getEquipment().getEquippedForApparence();
		int mask = 0;
		for (Item item : items) {
			if (item.getItemTemplate().isTwoHandWeapon()) {
				ItemSlot[] slots = ItemSlot.getSlotsFor(item.getEquipmentSlot());
				mask |= slots[0].getSlotIdMask();
			}
			else {
				mask |= item.getEquipmentSlot();
			}
		}
		
		writeD(mask); // Wrong !!! It's item count, but doesn't work

		for (Item item : items) {
			writeD(item.getItemSkinTemplate().getTemplateId());
			GodStone godStone = item.getGodStone();
			writeD(godStone != null ? godStone.getItemId() : 0);
			writeD(item.getItemColor());
			writeH(item.getItemEnchantParam());// enchat lvl
			writeH(0); // 4.7
		}

		writeD(playerAppearance.getSkinRGB());
		writeD(playerAppearance.getHairRGB());
		writeD(playerAppearance.getEyeRGB());
		writeD(playerAppearance.getLipRGB());
		writeC(playerAppearance.getFace());
		writeC(playerAppearance.getHair());
		writeC(playerAppearance.getDeco());
		writeC(playerAppearance.getTattoo());
		writeC(playerAppearance.getFaceContour());
		writeC(playerAppearance.getExpression());

		writeC(5); // unk 0x05 0x06

		writeC(playerAppearance.getJawLine());
		writeC(playerAppearance.getForehead());

		writeC(playerAppearance.getEyeHeight());
		writeC(playerAppearance.getEyeSpace());
		writeC(playerAppearance.getEyeWidth());
		writeC(playerAppearance.getEyeSize());
		writeC(playerAppearance.getEyeShape());
		writeC(playerAppearance.getEyeAngle());

		writeC(playerAppearance.getBrowHeight());
		writeC(playerAppearance.getBrowAngle());
		writeC(playerAppearance.getBrowShape());

		writeC(playerAppearance.getNose());
		writeC(playerAppearance.getNoseBridge());
		writeC(playerAppearance.getNoseWidth());
		writeC(playerAppearance.getNoseTip());

		writeC(playerAppearance.getCheek());
		writeC(playerAppearance.getLipHeight());
		writeC(playerAppearance.getMouthSize());
		writeC(playerAppearance.getLipSize());
		writeC(playerAppearance.getSmile());
		writeC(playerAppearance.getLipShape());
		writeC(playerAppearance.getJawHeigh());
		writeC(playerAppearance.getChinJut());
		writeC(playerAppearance.getEarShape());
		writeC(playerAppearance.getHeadSize());
		// 1.5.x 0x00, shoulderSize, armLength, legLength (BYTE) after HeadSize

		writeC(playerAppearance.getNeck());
		writeC(playerAppearance.getNeckLength());
		writeC(playerAppearance.getShoulderSize());

		writeC(playerAppearance.getTorso());
		writeC(playerAppearance.getChest()); // only woman
		writeC(playerAppearance.getWaist());

		writeC(playerAppearance.getHips());
		writeC(playerAppearance.getArmThickness());
		writeC(playerAppearance.getHandSize());
		writeC(playerAppearance.getLegThicnkess());

		writeC(playerAppearance.getFootSize());
		writeC(playerAppearance.getFacialRate());

		writeC(0x00); // always 0
		writeC(playerAppearance.getArmLength());
		writeC(playerAppearance.getLegLength());
		writeC(playerAppearance.getShoulders());
		writeC(playerAppearance.getFaceShape());
		writeC(0x00); // always 0

		writeC(playerAppearance.getVoice());

		writeF(playerAppearance.getHeight());
		writeF(0.25f); // scale
		writeF(2.0f); // gravity or slide surface o_O
		writeF(player.getGameStats().getMovementSpeedFloat()); // move speed

		Stat2 attackSpeed = player.getGameStats().getAttackSpeed();
		writeH(attackSpeed.getBase());
		writeH(attackSpeed.getCurrent());
		writeC(player.getPortAnimation());

		writeS(player.hasStore() ? player.getStore().getStoreMessage() : "");// private store message

		/**
		 * Movement
		 */
		writeF(0);
		writeF(0);
		writeF(0);

		writeF(player.getX());// x
		writeF(player.getY());// y
		writeF(player.getZ());// z
		writeC(0x00); // move type

		if (player.isUsingFlyTeleport()) {
			writeD(player.getFlightTeleportId());
			writeD(player.getFlightDistance());
		}
		else if (player.isInPlayerMode(PlayerMode.WINDSTREAM)) {
			writeD(player.getWindstreamPath().teleportId);
			writeD(player.getWindstreamPath().distance);
		}
		writeC(player.getVisualState()); // visualState
		writeS(player.getCommonData().getNote()); // note show in right down windows if your target on player

		writeH(player.getLevel()); // [level]
		writeH(player.getPlayerSettings().getDisplay()); // unk - 0x04
		writeH(player.getPlayerSettings().getDeny()); // unk - 0x00
		
		if(WorldActionService.getInstance().isAbyssRankOverride(player))
			writeH(WorldActionService.getInstance().getAbyssRank(player)); // abyss rank
		else
			writeH(player.getAbyssRank().getRank().getId()); // abyss rank
		
		writeH(0x00); // unk - 0x01
		writeD(player.getTarget() == null ? 0 : player.getTarget().getObjectId());
		writeC(0); // suspect id
		writeD(player.getCurrentTeamId());
		writeC(player.isMentor() ? 1 : 0);
		writeD(player.getHouseOwnerId()); // 3.0

		if (player.isPremium())
			writeD(0x03);// 1 = normal, 2 = new player(ascension boost), 3 = returning player, 4 = vip 1
		else
			writeD(0x01);
		writeD(0x01); //unk 4.7
		writeC(raceId == 0 ? 3 : 5); // Game language Asmo 3 Yly 5

		boolean isEnemyWorld = SerialKillerService.getInstance().isEnemyWorld(player);

		writeC(isEnemyWorld ? player.getSKInfo().getRank() : 0); //Conqueror rank
		writeC(!isEnemyWorld ? player.getSKInfo().getRank() : 0); //Protector rank

		writeC(0); //Officer rank icon
	}

}