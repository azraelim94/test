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
package org.lightning.digital.game.network.aion.clientpackets;

import java.sql.Timestamp;
import java.util.List;

import org.lightning.digital.game.configs.main.AntiHackConfig;
import org.lightning.digital.game.configs.main.GSConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.model.ChatType;
import org.lightning.digital.game.model.Gender;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.model.account.PlayerAccountData;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerAppearance;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.network.aion.AionClientPacket;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.AionConnection.State;
import org.lightning.digital.game.network.aion.serverpackets.SM_CREATE_CHARACTER;
import org.lightning.digital.game.network.aion.serverpackets.SM_MESSAGE;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.NameRestrictionService;
import org.lightning.digital.game.services.player.PlayerDeletingService;
import org.lightning.digital.game.services.player.PlayerService;
import org.lightning.digital.game.utils.Util;
import org.lightning.digital.game.utils.idfactory.IDFactory;

/**
 *
 * @author WeRn
 */
public class CM_CREATE_CHARACTER extends AionClientPacket {

    private PlayerAppearance playerAppearance;
  	private PlayerCommonData playerCommonData;
  	private int type;
  	private String characterName;

  	public CM_CREATE_CHARACTER(int opcode, State state, State... restStates) {
  		super(opcode, state, restStates);
  	}

  	@Override
  	protected void readImpl() {
  		readD(); // ignored for now
  		readS(); // something + accointId

  		characterName = Util.convertName(readS(52));

  		playerCommonData = new PlayerCommonData(IDFactory.getInstance().nextId());
  		playerCommonData.setName(characterName);
  		playerCommonData.setLevel(1);
  		playerCommonData.setGender(readD() == 0 ? Gender.MALE : Gender.FEMALE);
  		playerCommonData.setRace(readD() == 0 ? Race.ELYOS : Race.ASMODIANS);
  		playerCommonData.setPlayerClass(PlayerClass.getPlayerClassById((byte) readD()));

  		playerAppearance = new PlayerAppearance();
  		playerAppearance.setVoice(readD());
  		playerAppearance.setSkinRGB(readD());
  		playerAppearance.setHairRGB(readD());
  		playerAppearance.setEyeRGB(readD());
  		playerAppearance.setLipRGB(readD());
  		playerAppearance.setFace(readC());
  		playerAppearance.setHair(readC());
  		playerAppearance.setDeco(readC());
  		playerAppearance.setTattoo(readC());
  		playerAppearance.setFaceContour(readC());
  		playerAppearance.setExpression(readC());
  		readC(); // always 4 o0 // 5 in 1.5.x
  		playerAppearance.setJawLine(readC());
  		playerAppearance.setForehead(readC());
  		playerAppearance.setEyeHeight(readC());
  		playerAppearance.setEyeSpace(readC());
  		playerAppearance.setEyeWidth(readC());
  		playerAppearance.setEyeSize(readC());
  		playerAppearance.setEyeShape(readC());
  		playerAppearance.setEyeAngle(readC());
  		playerAppearance.setBrowHeight(readC());
  		playerAppearance.setBrowAngle(readC());
  		playerAppearance.setBrowShape(readC());
  		playerAppearance.setNose(readC());
    	playerAppearance.setNoseBridge(readC());
    	playerAppearance.setNoseWidth(readC());
    	playerAppearance.setNoseTip(readC());
    	playerAppearance.setCheek(readC());
    	playerAppearance.setLipHeight(readC());
    	playerAppearance.setMouthSize(readC());
    	playerAppearance.setLipSize(readC());
    	playerAppearance.setSmile(readC());
    	playerAppearance.setLipShape(readC());
    	playerAppearance.setJawHeigh(readC());
    	playerAppearance.setChinJut(readC());
    	playerAppearance.setEarShape(readC());
    	playerAppearance.setHeadSize(readC());
    	playerAppearance.setNeck(readC());
    	playerAppearance.setNeckLength(readC());
    	playerAppearance.setShoulderSize(readC());
    	playerAppearance.setTorso(readC());
    	playerAppearance.setChest(readC()); // only woman
    	playerAppearance.setWaist(readC());
    	playerAppearance.setHips(readC());
    	playerAppearance.setArmThickness(readC());	
    	playerAppearance.setHandSize(readC());
    	playerAppearance.setLegThicnkess(readC());
    	playerAppearance.setFootSize(readC());
    	playerAppearance.setFacialRate(readC());
    	readC(); // always 0
    	playerAppearance.setArmLength(readC());
    	playerAppearance.setLegLength(readC()); // wrong??
    	playerAppearance.setShoulders(readC()); // 1.5.x May be ShoulderSize
    	playerAppearance.setFaceShape(readC());
    	readC();
    	readC();
    	readC();
    	playerAppearance.setHeight(readF());
    	type = readC();
  	}

  	@Override
  	protected void runImpl() {
  		if (getConnection().getActivePlayer() != null) {
  			return;
	    }
  		AionConnection client = getConnection();
  		Account account = client.getAccount();

  		if (account.isHacked() && !AntiHackConfig.HDD_SERIAL_HACKED_ACCOUNTS_ALLOW_CREATE_CHARACTERS) {
  			client.sendPacket(SM_SYSTEM_MESSAGE.STR_L2AUTH_S_KICKED_DOUBLE_LOGIN);
      		client.sendPacket(new SM_MESSAGE(0, null, "Account hacking attempt detected. You can't use this function. Please, contact your server support.", ChatType.GOLDEN_YELLOW));
      		return;
  		}
    
  		if (type == 1) {
  			client.sendPacket(new SM_CREATE_CHARACTER(null, SM_CREATE_CHARACTER.RESPONSE_OPEN_CREATION_WINDOW));
  			return;
  		}

  		if (8 <= account.size()) {
  			client.sendPacket(new SM_CREATE_CHARACTER(null, SM_CREATE_CHARACTER.RESPONSE_SERVER_LIMIT_EXCEEDED));
  			IDFactory.getInstance().releaseId(playerCommonData.getPlayerObjId());
  			return;
  		}
  		
  		if (!PlayerService.isFreeName(playerCommonData.getName())) {
  			if (GSConfig.CHARACTER_CREATION_MODE == 2) {
  				client.sendPacket(new SM_CREATE_CHARACTER(null, SM_CREATE_CHARACTER.RESPONSE_NAME_RESERVED));
  			} 
  			else {
  				client.sendPacket(new SM_CREATE_CHARACTER(null, SM_CREATE_CHARACTER.RESPONSE_NAME_ALREADY_USED));
  			}
  			IDFactory.getInstance().releaseId(playerCommonData.getPlayerObjId());
  			return;
  		}
  		
  		if (!NameRestrictionService.isValidName(playerCommonData.getName())) {
  			client.sendPacket(new SM_CREATE_CHARACTER(null, SM_CREATE_CHARACTER.RESPONSE_INVALID_NAME));
  			IDFactory.getInstance().releaseId(playerCommonData.getPlayerObjId());
  			return;
  		}
  		
  		if (NameRestrictionService.isForbiddenWord(playerCommonData.getName())) {
  			client.sendPacket(new SM_CREATE_CHARACTER(null, SM_CREATE_CHARACTER.RESPONSE_FORBIDDEN_CHAR_NAME));
      		IDFactory.getInstance().releaseId(playerCommonData.getPlayerObjId());
      		return;
  		}
  		
  		if (!playerCommonData.getPlayerClass().isStartingClass()) {
  			client.sendPacket(new SM_CREATE_CHARACTER(null, SM_CREATE_CHARACTER.FAILED_TO_CREATE_THE_CHARACTER));
  			IDFactory.getInstance().releaseId(playerCommonData.getPlayerObjId());
  			return;
  		}
  		
  		if (GSConfig.CHARACTER_CREATION_MODE == 0) {
  			for (PlayerAccountData data : account.getSortedAccountsList()) {
  				if (data.getPlayerCommonData().getRace() != playerCommonData.getRace()) {
  					client.sendPacket(new SM_CREATE_CHARACTER(null, SM_CREATE_CHARACTER.FAILED_TO_CREATE_THE_CHARACTER));
  					IDFactory.getInstance().releaseId(playerCommonData.getPlayerObjId());
  					return;
  				}
  			}
  		}
  		
  		PlayerDeletingService.getInstance().removeDeletedPlayers(account);
  		Player player = PlayerService.newPlayer(playerCommonData, playerAppearance, account);

  		if (!PlayerService.storeNewPlayer(player, account.getName(), account.getId())) {
  			client.sendPacket(new SM_CREATE_CHARACTER(null, SM_CREATE_CHARACTER.RESPONSE_DB_ERROR));
  			IDFactory.getInstance().releaseId(playerCommonData.getPlayerObjId());
  		} 
  		else {
  			List<Item> equipment = MySQLDataBaseLoader.get(InventoryDAO.class).loadEquipment(player.getObjectId());
  			PlayerAccountData accPlData = new PlayerAccountData(playerCommonData, null, playerAppearance, equipment, null);

  			accPlData.setCreationDate(new Timestamp(System.currentTimeMillis()));
  			PlayerService.storeCreationTime(player.getObjectId(), accPlData.getCreationDate());

  			account.addPlayerAccountData(accPlData);
  			client.sendPacket(new SM_CREATE_CHARACTER(accPlData, SM_CREATE_CHARACTER.RESPONSE_OK));
  		}
  	}
}
