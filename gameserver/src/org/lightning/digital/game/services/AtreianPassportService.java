/**
 * This file is part of Aion-Lightning <aion-lightning.org>.
 *
 * Aion-Lightning is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation, either version 2 of the License, or (at your option) any later version.
 *
 * Aion-Lightning is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty
 * of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details. *
 *
 * You should have received a copy of the GNU General Public License along with Aion-Lightning. If not, see
 * <http://www.gnu.org/licenses/>.
 *
 *
 * Credits goes to all Open Source Core Developer Groups listed below Please do not change here something, ragarding the
 * developer credits, except the "developed by XXXX". Even if you edit a lot of files in this source, you still have no rights
 * to call it as "your Core". Everybody knows that this Emulator Core was developed by Aion Lightning
 *
 * @-Aion-Unique-
 * @-Aion-Lightning
 * @Aion-Engine
 * @Aion-Extreme
 * @Aion-NextGen
 * @Aion-Core Dev.
 */
package org.lightning.digital.game.services;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.AccountPassportsDAO;
import org.lightning.digital.game.dataholders.AtreianPassportData;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.model.account.Passport;
import org.lightning.digital.game.model.account.PassportsList;
import org.lightning.digital.game.model.account.PlayerAccountData;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.templates.event.AtreianPassport;
import org.lightning.digital.game.network.aion.serverpackets.SM_ATREIAN_PASSPORT;
import org.lightning.digital.game.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import org.lightning.digital.game.services.item.ItemPacketService.ItemAddType;
import org.lightning.digital.game.services.item.ItemPacketService.ItemUpdateType;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.item.ItemService.ItemUpdatePredicate;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;

import com.aionemu.commons.services.CronService;

/**
 * @author ViAl
 * @rework Luzien
 */
public class AtreianPassportService {

   private static final AtreianPassportData DATA = DataManager.ATREIAN_PASSPORT_DATA;
   private static final Calendar calendar = Calendar.getInstance();

   private AtreianPassportService() {
	  CronService.getInstance().schedule(() -> {
		 MySQLDataBaseLoader.get(AccountPassportsDAO.class).resetAllPassports();
		 if (calendar.get(Calendar.DAY_OF_MONTH) == 1) {
			MySQLDataBaseLoader.get(AccountPassportsDAO.class).resetAllStamps();
		 }

		 World.getInstance().doOnAllPlayers((Player) -> {
			 if (Player.getCommonData() != null) {
				 Player.getPlayerAccount().setLastStamp(null);

				 if (calendar.get(Calendar.DAY_OF_MONTH) == 1)
					 Player.getPlayerAccount().setPassportStamps(0);

				 onLogin(Player);
			 }
		});
	  }, "0 0 9 ? * *");
   }

   public void takeReward(Player player, List<Integer> timestamps, List<Integer> passportIds) {
	  List<Passport> toRemove = new ArrayList<>();
	  PassportsList ppl = player.getPlayerAccount().getPassportsList();
	  for (int i = 0; i < passportIds.size(); i++) {
		 int passId = passportIds.get(i);
		 int time = timestamps.get(i);
		 Passport passport = ppl.getPassport(passId, time);
		 if (passport == null) {
			//AuditLogger.info(player, "Trying to get non-existing passport!");
			continue;
		 }
		 if (passport.isRewarded() || passport.getState().equals(PersistentState.DELETED)) {
			//AuditLogger.info(player, "Trying to get passport which is already rewarded!");
			continue;
		 }

		 if (player.getInventory().isFull()) {
			PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_WAREHOUSE_FULL_INVENTORY);
			break;
		 }

		 AtreianPassport atp = DATA.getAtreianPassportId(passId);
		 ItemService.addItem(player, atp.getRewardItem(), atp.getRewardItemNum(), new ItemUpdatePredicate(ItemAddType.ITEM_COLLECT, ItemUpdateType.INC_PASSPORT_ADD));
		 passport.setRewarded(true);
		 passport.setState(PersistentState.DELETED);
		 ppl.removePassport(passport);
		 toRemove.add(passport);
	  }
	  if (!toRemove.isEmpty()) {
		  MySQLDataBaseLoader.get(AccountPassportsDAO.class).store(player.getPlayerAccount().getId(), toRemove);
		 toRemove.clear();
	  }
	  onLogin(player);
   }

   public void onLogin(Player player) {
	  Account pa = player.getPlayerAccount();
	  
	  if (!PvpServerConfig.ATREIAN_PASSPORT_ONLY_PREMIUM) {
		  return;
	  }
	  
	  if (!pa.isPremium() && CustomConfig.ATREIAN_PASSPORT_ENABLE) {
		  return;
	  }
	  
	  boolean doReward = checkOnlineDate(pa) && pa.getPassportStamps() < 28;

	  for (AtreianPassport atp : DATA.getAll().values()) {
		 if (atp.getPeriodStart().isBeforeNow() && atp.getPeriodEnd().isAfterNow()) {
			switch (atp.getAttendType()) {
			   case DAILY: {
				  if (doReward) {
					 Passport passport = new Passport(atp.getId(), false, new Timestamp(System.currentTimeMillis()));
					 passport.setState(PersistentState.NEW);
					 pa.getPassportsList().addPassport(passport);
				  }
				  break;
			   }
			   case CUMULATIVE: {
				  if (doReward && atp.getAttendNum() == pa.getPassportStamps() + 1) {
					 Passport passport = new Passport(atp.getId(), false, new Timestamp(System.currentTimeMillis()));
					 passport.setState(PersistentState.NEW);
					 pa.getPassportsList().addPassport(passport);
				  }
				  else {
					 if (!pa.getPassportsList().isPassportPresent(atp.getId())) {
						Passport passport = new Passport(atp.getId(), false, new Timestamp(System.currentTimeMillis()));
						passport.setFakeStamp(true);
						if (atp.getAttendNum() <= pa.getPassportStamps())
						   passport.setRewarded(true);
						pa.getPassportsList().addPassport(passport);
					 }
				  }
				  break;
			   }
			   case ANNIVERSARY:
				  // TODO
				  break;
			}
		 }
	  }
	  if (doReward) {
		 pa.increasePassportStamps();
		 pa.setLastStamp(new Timestamp(System.currentTimeMillis()));
		 checkPassportLimit(player);
		 MySQLDataBaseLoader.get(AccountPassportsDAO.class).store(pa); //save account
		 PacketSendUtility.sendPacket(player, SM_SYSTEM_MESSAGE.STR_MSG_NEW_PASSPORT_AVAIBLE);
	  }
	  sendPassport(player);
   }

   private void sendPassport(Player player) {
	  Account pa = player.getPlayerAccount();
	  PlayerAccountData pad = pa.getPlayerAccountData(player.getObjectId());
	  LocalDateTime createDate = pad.getCreationDate().toLocalDateTime();
	  PacketSendUtility.sendPacket(player, new SM_ATREIAN_PASSPORT(pa.getPassportsList(), pa.getPassportStamps(), createDate.getYear(), createDate.getMonth().getValue()));
   }

   private boolean checkOnlineDate(Account pa) {
	  return pa.getLastStamp() == null;
   }

   /*
    * Maximum 50 Passports are saved
    */
   private void checkPassportLimit(Player player) {
	  List<Passport> pl = player.getPlayerAccount().getPassportsList().getAllPassports();
	  if (pl.size() <= 50)
		 return;

	  List<Passport> toRemove = new ArrayList<>();

	  int realSize = 0;
	  for (int i = pl.size() - 1; i >= 0; i--) {
		 Passport pp = pl.get(i);
		 if (!pp.isFakeStamp() && !pp.isRewarded()) {
			if (++realSize > 50) {
			   pp.setState(PersistentState.DELETED);
			   toRemove.add(pp);
			}
		 }
	  }
	  if (!toRemove.isEmpty()) {
		 pl.removeAll(toRemove);
		 MySQLDataBaseLoader.get(AccountPassportsDAO.class).store(player.getPlayerAccount().getId(), toRemove);
		 toRemove.clear();
	  }

   }

   private static class SingletonHolder {

	  protected static final AtreianPassportService instance = new AtreianPassportService();
   }

   public static final AtreianPassportService getInstance() {
	  return SingletonHolder.instance;
   }

}
