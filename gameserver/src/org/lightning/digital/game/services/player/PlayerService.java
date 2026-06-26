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
package org.lightning.digital.game.services.player;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.lightning.digital.game.controllers.FlyController;
import org.lightning.digital.game.controllers.PlayerController;
import org.lightning.digital.game.controllers.effect.PlayerEffectController;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.AbyssRankDAO;
import org.lightning.digital.game.database.dao.AccountVarsDAO;
import org.lightning.digital.game.database.dao.BlockListDAO;
import org.lightning.digital.game.database.dao.CraftCooldownsDAO;
import org.lightning.digital.game.database.dao.FriendListDAO;
import org.lightning.digital.game.database.dao.HouseObjectCooldownsDAO;
import org.lightning.digital.game.database.dao.HousesDAO;
import org.lightning.digital.game.database.dao.InventoryDAO;
import org.lightning.digital.game.database.dao.ItemCooldownsDAO;
import org.lightning.digital.game.database.dao.ItemStoneListDAO;
import org.lightning.digital.game.database.dao.MailDAO;
import org.lightning.digital.game.database.dao.MotionDAO;
import org.lightning.digital.game.database.dao.PlayerAchievementsListDAO;
import org.lightning.digital.game.database.dao.PlayerAppearanceDAO;
import org.lightning.digital.game.database.dao.PlayerBindPointDAO;
import org.lightning.digital.game.database.dao.PlayerCooldownsDAO;
import org.lightning.digital.game.database.dao.PlayerDAO;
import org.lightning.digital.game.database.dao.PlayerEffectsDAO;
import org.lightning.digital.game.database.dao.PlayerEmotionListDAO;
import org.lightning.digital.game.database.dao.PlayerLifeStatsDAO;
import org.lightning.digital.game.database.dao.PlayerMacrossesDAO;
import org.lightning.digital.game.database.dao.PlayerNpcFactionsDAO;
import org.lightning.digital.game.database.dao.PlayerPunishmentsDAO;
import org.lightning.digital.game.database.dao.PlayerQuestListDAO;
import org.lightning.digital.game.database.dao.PlayerRecipesDAO;
import org.lightning.digital.game.database.dao.PlayerRegisteredItemsDAO;
import org.lightning.digital.game.database.dao.PlayerSettingsDAO;
import org.lightning.digital.game.database.dao.PlayerSkillListDAO;
import org.lightning.digital.game.database.dao.PlayerTitleListDAO;
import org.lightning.digital.game.database.dao.PlayerVarsDAO;
import org.lightning.digital.game.database.dao.PortalCooldownsDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.PlayerInitialData;
import org.lightning.digital.game.dataholders.PlayerInitialData.LocationData;
import org.lightning.digital.game.dataholders.PlayerInitialData.PlayerCreationData;
import org.lightning.digital.game.dataholders.PlayerInitialData.PlayerCreationData.ItemType;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.model.account.PlayerAccountData;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.player.Equipment;
import org.lightning.digital.game.model.gameobjects.player.MacroList;
import org.lightning.digital.game.model.gameobjects.player.Mailbox;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.gameobjects.player.PlayerAppearance;
import org.lightning.digital.game.model.gameobjects.player.PlayerCommonData;
import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.model.house.HouseRegistry;
import org.lightning.digital.game.model.house.HouseStatus;
import org.lightning.digital.game.model.items.ItemSlot;
import org.lightning.digital.game.model.items.storage.PlayerStorage;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.model.items.storage.StorageType;
import org.lightning.digital.game.model.skill.PlayerSkillList;
import org.lightning.digital.game.model.stats.calc.functions.PlayerStatFunctions;
import org.lightning.digital.game.model.team.legion.LegionMember;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.services.LegionService;
import org.lightning.digital.game.services.PunishmentService.PunishmentType;
import org.lightning.digital.game.services.SkillLearnService;
import org.lightning.digital.game.services.custom.LadersService;
import org.lightning.digital.game.services.item.ItemFactory;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.world.World;
import org.lightning.digital.game.world.WorldPosition;
import org.lightning.digital.game.world.knownlist.KnownList;
import org.lightning.digital.game.world.knownlist.Visitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.GenericValidator;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

/**
 * @author WeRn
 */
public class PlayerService {
	
	private static final Logger log = LoggerFactory.getLogger(PlayerService.class);
	private static final PlayerService instance = new PlayerService();
	
	public PlayerService() {
		log.info("[PlayerService]: load service.");
		stPlayersOffline();
	}
	
	public void stPlayersOffline() {
		MySQLDataBaseLoader.get(PlayerDAO.class).setPlayersOffline(false);
	}

	/**
	 * Checks if name is already taken or not
	 *
	 * @param name character name
	 * @return true if is free, false in other case
	 */
	public static boolean isFreeName(String name) {
		return !MySQLDataBaseLoader.get(PlayerDAO.class).isNameUsed(name);
	}

	/**
	 * Stores newly created player
	 *
	 * @param player player to store
	 * @return true if character was successful saved.
	 */
	public static boolean storeNewPlayer(Player player, String accountName, int accountId) {
		return MySQLDataBaseLoader.get(PlayerDAO.class).saveNewPlayer(player, accountId, accountName)
			&& MySQLDataBaseLoader.get(PlayerAppearanceDAO.class).store(player)
			&& MySQLDataBaseLoader.get(PlayerSkillListDAO.class).storeSkills(player)
			&& MySQLDataBaseLoader.get(InventoryDAO.class).store(player);
	}

	/**
	 * Stores player data into db
	 *
	 * @param player
	 */
	public static void storePlayer(Player player) {
		MySQLDataBaseLoader.get(PlayerDAO.class).storePlayer(player);
		MySQLDataBaseLoader.get(PlayerSkillListDAO.class).storeSkills(player);
		MySQLDataBaseLoader.get(PlayerSettingsDAO.class).saveSettings(player);
		MySQLDataBaseLoader.get(PlayerQuestListDAO.class).store(player);
		MySQLDataBaseLoader.get(AbyssRankDAO.class).storeAbyssRank(player);
		MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).storePlayerPunishments(player, PunishmentType.PRISON);
		MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).storePlayerPunishments(player, PunishmentType.GATHER);
		MySQLDataBaseLoader.get(InventoryDAO.class).store(player);
		for (House house : player.getHouses()) {
			MySQLDataBaseLoader.get(HousesDAO.class).storeHouse(house);
			if (house.getRegistry() != null && house.getRegistry().getPersistentState() == PersistentState.UPDATE_REQUIRED) {
				MySQLDataBaseLoader.get(PlayerRegisteredItemsDAO.class).store(house.getRegistry(),
					player.getCommonData().getPlayerObjId());
			}
		}
		MySQLDataBaseLoader.get(ItemStoneListDAO.class).save(player);
		MySQLDataBaseLoader.get(MailDAO.class).storeMailbox(player);
		MySQLDataBaseLoader.get(PortalCooldownsDAO.class).storePortalCooldowns(player);
		MySQLDataBaseLoader.get(CraftCooldownsDAO.class).storeCraftCooldowns(player);
		MySQLDataBaseLoader.get(PlayerNpcFactionsDAO.class).storeNpcFactions(player);
	}

	/**
	 * Returns the player with given objId (if such player exists)
	 *
	 * @param playerObjId
	 * @param account
	 * @return Player
	 */
	public static Player getPlayer(int playerObjId, Account account) {
		/**
		 * Player common data and appearance should be already loaded in account
		 */
		PlayerAccountData playerAccountData = account.getPlayerAccountData(playerObjId);
		PlayerCommonData pcd = playerAccountData.getPlayerCommonData();
		PlayerAppearance appearance = playerAccountData.getAppereance();

		Player player = new Player(new PlayerController(), pcd, appearance, account);
		LegionMember legionMember = LegionService.getInstance().getLegionMember(player.getObjectId());
		if (legionMember != null) {
			player.setLegionMember(legionMember);
		}

        MacroList macroses = MySQLDataBaseLoader.get(PlayerMacrossesDAO.class).restoreMacrosses(playerObjId);
        player.setMacroList(macroses);
		player.setSkillList(MySQLDataBaseLoader.get(PlayerSkillListDAO.class).loadSkillList(playerObjId));
		player.setKnownlist(new KnownList(player));
		player.setFriendList(MySQLDataBaseLoader.get(FriendListDAO.class).load(player));
		player.setBlockList(MySQLDataBaseLoader.get(BlockListDAO.class).load(player));
		player.setTitleList(MySQLDataBaseLoader.get(PlayerTitleListDAO.class).loadTitleList(playerObjId));
		MySQLDataBaseLoader.get(PlayerSettingsDAO.class).loadSettings(player);
		MySQLDataBaseLoader.get(AbyssRankDAO.class).loadAbyssRank(player);
		MySQLDataBaseLoader.get(PlayerNpcFactionsDAO.class).loadNpcFactions(player);
		MySQLDataBaseLoader.get(MotionDAO.class).loadMotionList(player);
		player.setVars(MySQLDataBaseLoader.get(PlayerVarsDAO.class).load(player.getObjectId()));
		player.setAccountVars(MySQLDataBaseLoader.get(AccountVarsDAO.class).load(player.getPlayerAccount().getId()));
		player.setEffectController(new PlayerEffectController(player));
		player.setFlyController(new FlyController(player));
		PlayerStatFunctions.addPredefinedStatFunctions(player);
		
		
		player.setAchievementsStateList(MySQLDataBaseLoader.get(PlayerAchievementsListDAO.class).load(player));
		player.setQuestStateList(MySQLDataBaseLoader.get(PlayerQuestListDAO.class).load(player));
		player.setRecipeList(MySQLDataBaseLoader.get(PlayerRecipesDAO.class).load(player.getObjectId()));

		/**
		 * Account warehouse should be already loaded in account
		 */
		Storage accWarehouse = account.getAccountWarehouse();
		player.setStorage(accWarehouse, StorageType.ACCOUNT_WAREHOUSE);

		Storage inventory = MySQLDataBaseLoader.get(InventoryDAO.class).loadStorage(playerObjId, StorageType.CUBE);
		ItemService.loadItemStones(inventory.getItems());

		player.setStorage(inventory, StorageType.CUBE);

		Equipment equipment = MySQLDataBaseLoader.get(InventoryDAO.class).loadEquipment(player);
		ItemService.loadItemStones(equipment.getEquippedItemsWithoutStigma());
		equipment.setOwner(player);
		player.setEquipment(equipment);

		for (int petBagId = StorageType.PET_BAG_MIN; petBagId <= StorageType.PET_BAG_MAX; petBagId++) {
			Storage petBag = MySQLDataBaseLoader.get(InventoryDAO.class).loadStorage(playerObjId,
				StorageType.getStorageTypeById(petBagId));
			ItemService.loadItemStones(petBag.getItems());

			player.setStorage(petBag, StorageType.getStorageTypeById(petBagId));
		}

		for (int houseWhId = StorageType.HOUSE_WH_MIN; houseWhId <= StorageType.HOUSE_WH_MAX; houseWhId++) {
			StorageType whType = StorageType.getStorageTypeById(houseWhId);
			if (whType != null) {
				Storage cabinet = MySQLDataBaseLoader.get(InventoryDAO.class).loadStorage(playerObjId,
					StorageType.getStorageTypeById(houseWhId));
				ItemService.loadItemStones(cabinet.getItems());
				player.setStorage(cabinet, StorageType.getStorageTypeById(houseWhId));
			}
		}

		Storage warehouse = MySQLDataBaseLoader.get(InventoryDAO.class).loadStorage(playerObjId, StorageType.REGULAR_WAREHOUSE);
		ItemService.loadItemStones(warehouse.getItems());

		player.setStorage(warehouse, StorageType.REGULAR_WAREHOUSE);

		HouseRegistry houseRegistry = null;
		for (House house : player.getHouses()) {
			if (house.getStatus() == HouseStatus.ACTIVE || house.getStatus() == HouseStatus.SELL_WAIT) {
				houseRegistry = house.getRegistry();
				break;
			}
		}
		player.setHouseRegistry(houseRegistry);

		/**
		 * Apply equipment stats (items and manastones were loaded in account)
		 */
		player.getEquipment().onLoadApplyEquipmentStats();

		MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).loadPlayerPunishments(player, PunishmentType.PRISON);
		MySQLDataBaseLoader.get(PlayerPunishmentsDAO.class).loadPlayerPunishments(player, PunishmentType.GATHER);

		// update passive stats after effect controller, stats and equipment are initialized
		player.getController().updatePassiveStats();
		// load saved effects
		MySQLDataBaseLoader.get(PlayerEffectsDAO.class).loadPlayerEffects(player);
		// load saved player cooldowns
		MySQLDataBaseLoader.get(PlayerCooldownsDAO.class).loadPlayerCooldowns(player);
		// load item cooldowns
		MySQLDataBaseLoader.get(ItemCooldownsDAO.class).loadItemCooldowns(player);
		// load portal cooldowns
		MySQLDataBaseLoader.get(PortalCooldownsDAO.class).loadPortalCooldowns(player);
		// load house object use cooldowns
		MySQLDataBaseLoader.get(HouseObjectCooldownsDAO.class).loadHouseObjectCooldowns(player);
		// load bind point
		MySQLDataBaseLoader.get(PlayerBindPointDAO.class).loadBindPoint(player);
		// load craft cooldowns
		MySQLDataBaseLoader.get(CraftCooldownsDAO.class).loadCraftCooldowns(player);
		MySQLDataBaseLoader.get(PlayerLifeStatsDAO.class).loadPlayerLifeStat(player);
		MySQLDataBaseLoader.get(PlayerEmotionListDAO.class).loadEmotions(player);
		return player;
	}

	/**
	 * This method is used for creating new players
	 *
	 * @param playerCommonData
	 * @param playerAppearance
	 * @param account
	 * @return Player
	 */
	public static Player newPlayer(PlayerCommonData playerCommonData, PlayerAppearance playerAppearance, Account account) {
		PlayerInitialData playerInitialData = DataManager.PLAYER_INITIAL_DATA;
		LocationData ld = playerInitialData.getSpawnLocation(playerCommonData.getRace());
		WorldPosition position = World.getInstance().createPosition(ld.getMapId(), ld.getX(), ld.getY(), ld.getZ(), ld.getHeading(), 0);
		playerCommonData.setPosition(position);

		Player newPlayer = new Player(new PlayerController(), playerCommonData, playerAppearance, account);

		// Starting skills
		newPlayer.setSkillList(new PlayerSkillList());
		SkillLearnService.addNewSkills(newPlayer);

		// Starting items
		PlayerCreationData playerCreationData = playerInitialData.getPlayerCreationData(playerCommonData.getPlayerClass());
		Storage playerInventory = new PlayerStorage(StorageType.CUBE);
		Storage regularWarehouse = new PlayerStorage(StorageType.REGULAR_WAREHOUSE);
		Storage accountWarehouse = new PlayerStorage(StorageType.ACCOUNT_WAREHOUSE);
		newPlayer.setStorage(playerInventory, StorageType.CUBE);
		newPlayer.setStorage(regularWarehouse, StorageType.REGULAR_WAREHOUSE);
		newPlayer.setStorage(accountWarehouse, StorageType.ACCOUNT_WAREHOUSE);

		Equipment equipment = new Equipment(newPlayer);
		if (playerCreationData != null) { // player transfer
			List<ItemType> items = playerCreationData.getItems();
			for (ItemType itemType : items) {
				int itemId = itemType.getTemplate().getTemplateId();
				Item item = ItemFactory.newItem(itemId, itemType.getCount());
				if (item == null) {
					continue;
				}

				// When creating new player - all equipment that has slot values will be equipped
				// Make sure you will not put into xml file more items than possible to equip.
				ItemTemplate itemTemplate = item.getItemTemplate();

				if ((itemTemplate.isArmor() || itemTemplate.isWeapon())
					&& !(equipment.isSlotEquipped(itemTemplate.getItemSlot()))) {
					item.setEquipped(true);
					ItemSlot itemSlot = ItemSlot.getSlotFor(itemTemplate.getItemSlot());
					item.setEquipmentSlot(itemSlot.getSlotIdMask());
					equipment.onLoadHandler(item);
				} else {
					playerInventory.onLoadHandler(item);
				}
			}
		}
		newPlayer.setEquipment(equipment);
		newPlayer.setMailbox(new Mailbox(newPlayer));

		for (int petBagId = StorageType.PET_BAG_MIN; petBagId <= StorageType.PET_BAG_MAX; petBagId++) {
			Storage petBag = new PlayerStorage(StorageType.getStorageTypeById(petBagId));
			newPlayer.setStorage(petBag, StorageType.getStorageTypeById(petBagId));
		}

		for (int houseWhId = StorageType.HOUSE_WH_MIN; houseWhId <= StorageType.HOUSE_WH_MAX; houseWhId++) {
			StorageType whType = StorageType.getStorageTypeById(houseWhId);
			if (whType != null) {
				Storage cabinet = new PlayerStorage(whType);
				newPlayer.setStorage(cabinet, StorageType.getStorageTypeById(houseWhId));
			}
		}

		/**
		 * Mark inventory and equipment as UPDATE_REQUIRED to be saved during
		 * character creation
		 */
		playerInventory.setPersistentState(PersistentState.UPDATE_REQUIRED);
		equipment.setPersistentState(PersistentState.UPDATE_REQUIRED);
		
		//New EventRating class;
		LadersService.getInstance().addNewPlayer(newPlayer);
		
		return newPlayer;
	}

	/**
	 * @param objectId
	 * @param creationDate
	 */
	public static void storeCreationTime(int objectId, Timestamp creationDate) {
		MySQLDataBaseLoader.get(PlayerDAO.class).storeCreationTime(objectId, creationDate);
	}

	/**
	 * Add macro for player
	 *
	 * @param player Player
	 * @param macroOrder Macro order
	 * @param macroXML Macro XML
	 */
	public static void addMacro(Player player, int macroOrder, String macroXML) {
		if (player.getMacroList().addMacro(macroOrder, macroXML)) {
			MySQLDataBaseLoader.get(PlayerMacrossesDAO.class).addMacro(player.getObjectId(), macroOrder, macroXML);
		} else {
			MySQLDataBaseLoader.get(PlayerMacrossesDAO.class).updateMacro(player.getObjectId(), macroOrder, macroXML);
		}
	}

	/**
	 * Remove macro with specified index from specified player
	 *
	 * @param player Player
	 * @param macroOrder Macro order index
	 */
	public static void removeMacro(Player player, int macroOrder) {
		if (player.getMacroList().removeMacro(macroOrder)) {
			MySQLDataBaseLoader.get(PlayerMacrossesDAO.class).deleteMacro(player.getObjectId(), macroOrder);
		}
	}
	
	public static String getPlayerName(Integer objectId) {
		return getPlayerNames(Collections.singleton(objectId)).get(objectId);
	}

	public static Map<Integer, String> getPlayerNames(Collection<Integer> playerObjIds) {

		// if there is no ids - return just empty map
		if (GenericValidator.isBlankOrNull(playerObjIds)) {
			return Collections.emptyMap();
		}

		final Map<Integer, String> result = Maps.newHashMap();

		// Copy ids to separate set
		// It's dangerous to modify input collection, can have side results
		final Set<Integer> playerObjIdsCopy = Sets.newHashSet(playerObjIds);

		// Get names of all online players
		// Certain names can be changed in runtime
		// this should prevent errors
		World.getInstance().doOnAllPlayers(new Visitor<Player>() {
			@Override
			public void visit(Player object) {
				if (playerObjIdsCopy.contains(object.getObjectId())) {
					result.put(object.getObjectId(), object.getName());
					playerObjIdsCopy.remove(object.getObjectId());
				}
			}
		});

		result.putAll(MySQLDataBaseLoader.get(PlayerDAO.class).getPlayerNames(playerObjIdsCopy));
		return result;
	}
	
	public static PlayerService getInstance() {
		return instance;
	}	
}
