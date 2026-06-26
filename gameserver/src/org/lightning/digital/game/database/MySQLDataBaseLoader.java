package org.lightning.digital.game.database;

import org.lightning.digital.game.database.dao.AbyssRankDAO;
import org.lightning.digital.game.database.dao.AccountEventCooldownsDAO;
import org.lightning.digital.game.database.dao.AccountPassportsDAO;
import org.lightning.digital.game.database.dao.AccountVarsDAO;
import org.lightning.digital.game.database.dao.AnnouncementsDAO;
import org.lightning.digital.game.database.dao.AnticheatDAO;
import org.lightning.digital.game.database.dao.BlockListDAO;
import org.lightning.digital.game.database.dao.BrokerDAO;
import org.lightning.digital.game.database.dao.ChallengeTasksDAO;
import org.lightning.digital.game.database.dao.CommandsAccessDAO;
import org.lightning.digital.game.database.dao.CraftCooldownsDAO;
import org.lightning.digital.game.database.dao.EventPortalCooldownsDAO;
import org.lightning.digital.game.database.dao.FriendListDAO;
import org.lightning.digital.game.database.dao.HTMLQuestionsDAO;
import org.lightning.digital.game.database.dao.HTMLQuestionsUsageDAO;
import org.lightning.digital.game.database.dao.HouseBidsDAO;
import org.lightning.digital.game.database.dao.HouseObjectCooldownsDAO;
import org.lightning.digital.game.database.dao.HouseScriptsDAO;
import org.lightning.digital.game.database.dao.HousesDAO;
import org.lightning.digital.game.database.dao.InGameShopLogDAO;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.database.dao.ItemCooldownsDAO;
import org.lightning.digital.game.database.dao.ItemStoneListDAO;
import org.lightning.digital.game.database.dao.LegionDAO;
import org.lightning.digital.game.database.dao.LegionMemberDAO;
import org.lightning.digital.game.database.dao.LegionWarsDAO;
import org.lightning.digital.game.database.dao.LegionWarsHistoryDAO;
import org.lightning.digital.game.database.dao.LegionWarsRequestsDAO;
import org.lightning.digital.game.database.dao.MailDAO;
import org.lightning.digital.game.database.dao.MotionDAO;
import org.lightning.digital.game.database.dao.OldNamesDAO;
import org.lightning.digital.game.database.dao.PlayerAchievementDataDAO;
import org.lightning.digital.game.database.dao.PlayerAchievementsListDAO;
import org.lightning.digital.game.database.dao.PlayerAppearanceDAO;
import org.lightning.digital.game.database.dao.PlayerBindPointDAO;
import org.lightning.digital.game.database.dao.PlayerCooldownsDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.PlayerDeletingDAO;
import org.lightning.digital.game.database.dao.PlayerEffectsDAO;
import org.lightning.digital.game.database.dao.PlayerEmotionListDAO;
import org.lightning.digital.game.database.dao.PlayerEquipmentSetsDAO;
import org.lightning.digital.game.database.dao.PlayerEventRatingDAO;
import org.lightning.digital.game.database.dao.PlayerLifeStatsDAO;
import org.lightning.digital.game.database.dao.PlayerMacrossesDAO;
import org.lightning.digital.game.database.dao.PlayerNpcFactionsDAO;
import org.lightning.digital.game.database.dao.PlayerPasskeyDAO;
import org.lightning.digital.game.database.dao.PlayerPetsDAO;
import org.lightning.digital.game.database.dao.PlayerPunishmentsDAO;
import org.lightning.digital.game.database.dao.PlayerQuestListDAO;
import org.lightning.digital.game.database.dao.PlayerRecipesDAO;
import org.lightning.digital.game.database.dao.PlayerRegisteredItemsDAO;
import org.lightning.digital.game.database.dao.PlayerSettingsDAO;
import org.lightning.digital.game.database.dao.PlayerSkillListDAO;
import org.lightning.digital.game.database.dao.PlayerStartDAO;
import org.lightning.digital.game.database.dao.PlayerTasksDAO;
import org.lightning.digital.game.database.dao.PlayerTitleListDAO;
import org.lightning.digital.game.database.dao.PlayerVarsDAO;
import org.lightning.digital.game.database.dao.PortalCooldownsDAO;
import org.lightning.digital.game.database.dao.ReportsDAO;
import org.lightning.digital.game.database.dao.RewardServiceDAO;
import org.lightning.digital.game.database.dao.ServerVariablesDAO;
import org.lightning.digital.game.database.dao.SiegeDAO;
import org.lightning.digital.game.database.dao.SiegeMercenariesDAO;
import org.lightning.digital.game.database.dao.TownDAO;
import org.lightning.digital.game.database.dao.WebshopDAO;
import org.lightning.digital.game.database.mysql.AbyssRankMySQL;
import org.lightning.digital.game.database.mysql.AccountEventCooldownsMySQL;
import org.lightning.digital.game.database.mysql.AccountPassportsMySQL;
import org.lightning.digital.game.database.mysql.AccountVarsMySQL;
import org.lightning.digital.game.database.mysql.AnnouncementsMySQL;
import org.lightning.digital.game.database.mysql.AnticheatMySQL;
import org.lightning.digital.game.database.mysql.BlockListMySQL;
import org.lightning.digital.game.database.mysql.BrokerMySQL;
import org.lightning.digital.game.database.mysql.ChallengeTasksMySQL;
import org.lightning.digital.game.database.mysql.CommandsAccessMySQL;
import org.lightning.digital.game.database.mysql.CraftCooldownsMySQL;
import org.lightning.digital.game.database.mysql.EventPortalCooldownsMySQL;
import org.lightning.digital.game.database.mysql.FriendListMySQL;
import org.lightning.digital.game.database.mysql.HTMLQuestionsMySQL;
import org.lightning.digital.game.database.mysql.HTMLQuestionsUsageMySQL;
import org.lightning.digital.game.database.mysql.HouseBidsMySQL;
import org.lightning.digital.game.database.mysql.HouseObjectCooldownsMySQL;
import org.lightning.digital.game.database.mysql.HouseScriptsMySQL;
import org.lightning.digital.game.database.mysql.HousesMySQL;
import org.lightning.digital.game.database.mysql.InGameShopLogMySQL;
import org.lightning.digital.game.database.mysql.InventoryMySQL;
import org.lightning.digital.game.database.mysql.ItemCooldowns;
import org.lightning.digital.game.database.mysql.ItemStoneList;
import org.lightning.digital.game.database.mysql.LegionMemberMySQL;
import org.lightning.digital.game.database.mysql.LegionMySQL;
import org.lightning.digital.game.database.mysql.LegionWarsHistoryMySQL;
import org.lightning.digital.game.database.mysql.LegionWarsMySQL;
import org.lightning.digital.game.database.mysql.LegionWarsRequestsMySQL;
import org.lightning.digital.game.database.mysql.MailMySQL;
import org.lightning.digital.game.database.mysql.MotionMySQL;
import org.lightning.digital.game.database.mysql.OldNamesMySQL;
import org.lightning.digital.game.database.mysql.PlayerAchievementDataMySQL;
import org.lightning.digital.game.database.mysql.PlayerAchievementsListMySQL;
import org.lightning.digital.game.database.mysql.PlayerAppearanceMySQL;
import org.lightning.digital.game.database.mysql.PlayerBindPointMySQL;
import org.lightning.digital.game.database.mysql.PlayerCooldownsMySQL;
import org.lightning.digital.game.database.mysql.PlayerDeletingMySQL;
import org.lightning.digital.game.database.mysql.PlayerEffectsMySQL;
import org.lightning.digital.game.database.mysql.PlayerEmotionListMySQL;
import org.lightning.digital.game.database.mysql.PlayerEquipmentSetsMySQL;
import org.lightning.digital.game.database.mysql.PlayerEventRatingMySQL;
import org.lightning.digital.game.database.mysql.PlayerLifeStatsMySQL;
import org.lightning.digital.game.database.mysql.PlayerMacrossesMySQL;
import org.lightning.digital.game.database.mysql.PlayerMySQL;
import org.lightning.digital.game.database.mysql.PlayerNpcFactionsMySQL;
import org.lightning.digital.game.database.mysql.PlayerPasskeyMySQL;
import org.lightning.digital.game.database.mysql.PlayerPetsMySQL;
import org.lightning.digital.game.database.mysql.PlayerPunishmentsMySQL;
import org.lightning.digital.game.database.mysql.PlayerQuestListMySQL;
import org.lightning.digital.game.database.mysql.PlayerRecipesMySQL;
import org.lightning.digital.game.database.mysql.PlayerRegisteredItemsMySQL;
import org.lightning.digital.game.database.mysql.PlayerSettingsMySQL;
import org.lightning.digital.game.database.mysql.PlayerSkillListMySQL;
import org.lightning.digital.game.database.mysql.PlayerStartMySQL;
import org.lightning.digital.game.database.mysql.PlayerTasksMySQL;
import org.lightning.digital.game.database.mysql.PlayerTitleListMySQL;
import org.lightning.digital.game.database.mysql.PlayerVarsMySQL;
import org.lightning.digital.game.database.mysql.PortalCooldownsMySQL;
import org.lightning.digital.game.database.mysql.ReportsMySQL;
import org.lightning.digital.game.database.mysql.RewardServiceMySQL;
import org.lightning.digital.game.database.mysql.ServerVariablesMySQL;
import org.lightning.digital.game.database.mysql.SiegeMercenariesMySQL;
import org.lightning.digital.game.database.mysql.SiegeMySQL;
import org.lightning.digital.game.database.mysql.TownMySQL;
import org.lightning.digital.game.database.mysql.WebshopMySQL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.database.DatabaseContainer;
import com.aionemu.commons.news.DataBaseType;

/**
 * 
 * @author WeRn
 *
 */
public class MySQLDataBaseLoader extends DatabaseContainer {
	
	private static final Logger log = LoggerFactory.getLogger(MySQLDataBaseLoader.class);
    private static MySQLDataBaseLoader instance = new MySQLDataBaseLoader(DataBaseType.MYSQL);
    
    public static MySQLDataBaseLoader getInstance() {
    	return instance;
    }

    public MySQLDataBaseLoader(DataBaseType dbType) {
        switch (dbType){
            case MYSQL:
                loadMysql();
                break;
            default:
        	throw new Error("Database type " + dbType.toString() + " not supported.");
        }
        log.info("[MySQLDataBaseLoader]: load " + getSize() + " DAO.");
    }

    public static <T> T get(Class<T> clazz){
        T index = instance.resolve(clazz);
        if(index == null)
            throw new Error("No any instance of database class assotiated with " + clazz.getName().toString() + " class");
        return index;
    }

    private void loadMysql(){
        try {
            bind(AbyssRankDAO.class).to(AbyssRankMySQL.class);
            bind(AnticheatDAO.class).to(AnticheatMySQL.class);
            bind(AccountEventCooldownsDAO.class).to(AccountEventCooldownsMySQL.class);
            bind(AccountPassportsDAO.class).to(AccountPassportsMySQL.class);
            bind(AccountVarsDAO.class).to(AccountVarsMySQL.class);
            bind(AnnouncementsDAO.class).to(AnnouncementsMySQL.class);
            bind(BlockListDAO.class).to(BlockListMySQL.class);
            bind(BrokerDAO.class).to(BrokerMySQL.class);
            bind(ChallengeTasksDAO.class).to(ChallengeTasksMySQL.class);
            bind(CommandsAccessDAO.class).to(CommandsAccessMySQL.class);
            bind(CraftCooldownsDAO.class).to(CraftCooldownsMySQL.class);
            bind(EventPortalCooldownsDAO.class).to(EventPortalCooldownsMySQL.class);
            bind(FriendListDAO.class).to(FriendListMySQL.class);
            bind(HouseBidsDAO.class).to(HouseBidsMySQL.class);
            bind(HouseObjectCooldownsDAO.class).to(HouseObjectCooldownsMySQL.class);
            bind(HouseScriptsDAO.class).to(HouseScriptsMySQL.class);
            bind(HousesDAO.class).to(HousesMySQL.class);
            bind(InGameShopLogDAO.class).to(InGameShopLogMySQL.class);
            bind(InventoryDAO.class).to(InventoryMySQL.class);
            bind(ItemCooldownsDAO.class).to(ItemCooldowns.class);
            bind(ItemStoneListDAO.class).to(ItemStoneList.class);
            bind(LegionMemberDAO.class).to(LegionMemberMySQL.class);
            bind(LegionDAO.class).to(LegionMySQL.class);
            bind(LegionWarsHistoryDAO.class).to(LegionWarsHistoryMySQL.class);
            bind(LegionWarsDAO.class).to(LegionWarsMySQL.class);
            bind(LegionWarsRequestsDAO.class).to(LegionWarsRequestsMySQL.class);
            bind(MailDAO.class).to(MailMySQL.class);
            bind(MotionDAO.class).to(MotionMySQL.class);
            bind(OldNamesDAO.class).to(OldNamesMySQL.class);
            bind(PlayerAchievementDataDAO.class).to(PlayerAchievementDataMySQL.class);
            bind(PlayerAchievementsListDAO.class).to(PlayerAchievementsListMySQL.class);
            bind(PlayerAppearanceDAO.class).to(PlayerAppearanceMySQL.class);
            bind(PlayerBindPointDAO.class).to(PlayerBindPointMySQL.class);
            bind(PlayerCooldownsDAO.class).to(PlayerCooldownsMySQL.class);
            bind(PlayerDeletingDAO.class).to(PlayerDeletingMySQL.class);
            bind(PlayerEffectsDAO.class).to(PlayerEffectsMySQL.class);
            bind(PlayerEmotionListDAO.class).to(PlayerEmotionListMySQL.class);
            bind(PlayerEquipmentSetsDAO.class).to(PlayerEquipmentSetsMySQL.class);
            bind(PlayerEventRatingDAO.class).to(PlayerEventRatingMySQL.class);
            bind(PlayerLifeStatsDAO.class).to(PlayerLifeStatsMySQL.class);
            bind(PlayerMacrossesDAO.class).to(PlayerMacrossesMySQL.class);
            bind(PlayerDAO.class).to(PlayerMySQL.class);
            bind(PlayerNpcFactionsDAO.class).to(PlayerNpcFactionsMySQL.class);
            bind(PlayerPasskeyDAO.class).to(PlayerPasskeyMySQL.class);
            bind(PlayerPetsDAO.class).to(PlayerPetsMySQL.class);
            bind(PlayerPunishmentsDAO.class).to(PlayerPunishmentsMySQL.class);
            bind(PlayerQuestListDAO.class).to(PlayerQuestListMySQL.class);
            bind(PlayerRecipesDAO.class).to(PlayerRecipesMySQL.class);
            bind(PlayerRegisteredItemsDAO.class).to(PlayerRegisteredItemsMySQL.class);
            bind(PlayerSettingsDAO.class).to(PlayerSettingsMySQL.class);
            bind(PlayerSkillListDAO.class).to(PlayerSkillListMySQL.class);
            bind(PlayerStartDAO.class).to(PlayerStartMySQL.class);
            bind(PlayerTasksDAO.class).to(PlayerTasksMySQL.class);
            bind(PlayerTitleListDAO.class).to(PlayerTitleListMySQL.class);
            bind(PlayerVarsDAO.class).to(PlayerVarsMySQL.class);
            bind(PortalCooldownsDAO.class).to(PortalCooldownsMySQL.class);
            bind(ReportsDAO.class).to(ReportsMySQL.class);
            bind(RewardServiceDAO.class).to(RewardServiceMySQL.class);
            bind(ServerVariablesDAO.class).to(ServerVariablesMySQL.class);
            bind(SiegeDAO.class).to(SiegeMySQL.class);
            bind(SiegeMercenariesDAO.class).to(SiegeMercenariesMySQL.class);
            bind(TownDAO.class).to(TownMySQL.class);
            bind(WebshopDAO.class).to(WebshopMySQL.class);
            bind(HTMLQuestionsDAO.class).to(HTMLQuestionsMySQL.class);
            bind(HTMLQuestionsUsageDAO.class).to(HTMLQuestionsUsageMySQL.class);
        } 
        catch (Exception e) {
            throw new Error(e);
        }
    }
}
