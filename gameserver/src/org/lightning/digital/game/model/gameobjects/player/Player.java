/*
 * This file is part of aion-lightning <aion-lightning.com>.
 *
 * aion-lightning is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * aion-lightning is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with aion-lightning. If not, see <http://www.gnu.org/licenses/>.
 */
package org.lightning.digital.game.model.gameobjects.player;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.configs.administration.AdminConfig;
import org.lightning.digital.game.configs.main.GSConfig;
import org.lightning.digital.game.configs.main.PlayerConfig;
import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.PvpServerConfig;
import org.lightning.digital.game.configs.main.SecurityConfig;
import org.lightning.digital.game.controllers.FlyController;
import org.lightning.digital.game.controllers.PlayerController;
import org.lightning.digital.game.controllers.attack.AggroList;
import org.lightning.digital.game.controllers.attack.AttackStatus;
import org.lightning.digital.game.controllers.attack.PlayerAggroList;
import org.lightning.digital.game.controllers.effect.PlayerEffectController;
import org.lightning.digital.game.controllers.movement.PlayerMoveController;
import org.lightning.digital.game.controllers.observer.ActionObserver;
import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.AccountEventCooldownsDAO;
import org.lightning.digital.game.database.dao.AccountVarsDAO;
import org.lightning.digital.game.database.dao.EventPortalCooldownsDAO;
import org.lightning.digital.game.database.dao.PlayerEventRatingDAO;
import org.lightning.digital.game.database.dao.PlayerVarsDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.engines.events.models.AccountEventCooldown;
import org.lightning.digital.game.engines.events.models.EventPortalCooldown;
import org.lightning.digital.game.engines.events.models.EventRating;
import org.lightning.digital.game.engines.events.models.EventSettings;
import org.lightning.digital.game.engines.instance.handler.InstanceHandler;
import org.lightning.digital.game.engines.quests.models.QuestState;
import org.lightning.digital.game.engines.quests.models.QuestStatus;
import org.lightning.digital.game.model.CreatureType;
import org.lightning.digital.game.model.Gender;
import org.lightning.digital.game.model.PlayerClass;
import org.lightning.digital.game.model.Race;
import org.lightning.digital.game.model.TribeClass;
import org.lightning.digital.game.model.account.AccessLevelType;
import org.lightning.digital.game.model.account.Account;
import org.lightning.digital.game.model.actions.PlayerActions;
import org.lightning.digital.game.model.actions.PlayerMode;
import org.lightning.digital.game.model.gameobjects.Creature;
import org.lightning.digital.game.model.gameobjects.Item;
import org.lightning.digital.game.model.gameobjects.Kisk;
import org.lightning.digital.game.model.gameobjects.Npc;
import org.lightning.digital.game.model.gameobjects.PersistentState;
import org.lightning.digital.game.model.gameobjects.Pet;
import org.lightning.digital.game.model.gameobjects.Summon;
import org.lightning.digital.game.model.gameobjects.SummonedObject;
import org.lightning.digital.game.model.gameobjects.Trap;
import org.lightning.digital.game.model.gameobjects.player.AbyssRank.AbyssRankUpdateType;
import org.lightning.digital.game.model.gameobjects.player.FriendList.Status;
import org.lightning.digital.game.model.gameobjects.player.emotion.EmotionList;
import org.lightning.digital.game.model.gameobjects.player.motion.MotionList;
import org.lightning.digital.game.model.gameobjects.player.npcFaction.NpcFactions;
import org.lightning.digital.game.model.gameobjects.player.title.TitleList;
import org.lightning.digital.game.model.gameobjects.state.CreatureState;
import org.lightning.digital.game.model.gameobjects.state.CreatureVisualState;
import org.lightning.digital.game.model.gameobjects.state.FlyState;
import org.lightning.digital.game.model.house.House;
import org.lightning.digital.game.model.house.HouseRegistry;
import org.lightning.digital.game.model.house.HouseStatus;
import org.lightning.digital.game.model.items.ItemCooldown;
import org.lightning.digital.game.model.items.storage.IStorage;
import org.lightning.digital.game.model.items.storage.LegionStorageProxy;
import org.lightning.digital.game.model.items.storage.Storage;
import org.lightning.digital.game.model.items.storage.StorageType;
import org.lightning.digital.game.model.skill.PlayerSkillList;
import org.lightning.digital.game.model.stats.container.PlayerGameStats;
import org.lightning.digital.game.model.stats.container.PlayerLifeStats;
import org.lightning.digital.game.model.team.legion.Legion;
import org.lightning.digital.game.model.team.legion.LegionMember;
import org.lightning.digital.game.model.team2.TeamMember;
import org.lightning.digital.game.model.team2.TemporaryPlayerTeam;
import org.lightning.digital.game.model.team2.alliance.PlayerAlliance;
import org.lightning.digital.game.model.team2.alliance.PlayerAllianceGroup;
import org.lightning.digital.game.model.team2.common.legacy.LootGroupRules;
import org.lightning.digital.game.model.team2.group.PlayerGroup;
import org.lightning.digital.game.model.templates.BoundRadius;
import org.lightning.digital.game.model.templates.flypath.FlyPathEntry;
import org.lightning.digital.game.model.templates.item.ItemAttackType;
import org.lightning.digital.game.model.templates.item.ItemTemplate;
import org.lightning.digital.game.model.templates.item.ItemUseLimits;
import org.lightning.digital.game.model.templates.ride.RideInfo;
import org.lightning.digital.game.model.templates.stats.PlayerStatsTemplate;
import org.lightning.digital.game.model.templates.windstreams.WindstreamPath;
import org.lightning.digital.game.model.templates.zone.ZoneType;
import org.lightning.digital.game.network.aion.AionConnection;
import org.lightning.digital.game.network.aion.serverpackets.SM_STATS_INFO;
import org.lightning.digital.game.services.HousingService;
import org.lightning.digital.game.services.WorldActionService;
import org.lightning.digital.game.services.custom.ForItSelfModeService;
import org.lightning.digital.game.services.custom.legionwars.LegionWarsService;
import org.lightning.digital.game.services.custom.playerSet.EquipmentSet;
import org.lightning.digital.game.services.serialkillers.SerialKiller;
import org.lightning.digital.game.skillengine.condition.ChainCondition;
import org.lightning.digital.game.skillengine.effect.AbnormalState;
import org.lightning.digital.game.skillengine.effect.EffectTemplate;
import org.lightning.digital.game.skillengine.effect.RebirthEffect;
import org.lightning.digital.game.skillengine.effect.ResurrectBaseEffect;
import org.lightning.digital.game.skillengine.model.ChainSkills;
import org.lightning.digital.game.skillengine.model.Effect;
import org.lightning.digital.game.skillengine.model.SkillTemplate;
import org.lightning.digital.game.skillengine.task.CraftingTask;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.utils.rates.Rates;
import org.lightning.digital.game.utils.rates.RegularRates;
import org.lightning.digital.game.world.WorldPosition;
import org.lightning.digital.game.world.models.InstanceType;

/**
 * This class is representing Player object, it contains all needed data.
 * 
 * @author -Nemesiss-
 * @author SoulKeeper
 * @author alexa026
 * @author cura
 */
public class Player extends Creature {

	private RideInfo ride;
	private InRoll inRoll;
	private WindstreamPath windstreamPath;
	private PlayerAppearance playerAppearance;
	private PlayerAppearance savedPlayerAppearance;
	private PlayerCommonData playerCommonData;
	private Account playerAccount;
	private LegionMember legionMember;

	private MacroList macroList;
	private PlayerSkillList skillList;
	private FriendList friendList;
	private BlockList blockList;
	private PetList toyPetList;
	private Mailbox mailbox;
	private PrivateStore store;
	private TitleList titleList;
	private QuestStateList questStateList;
	private RecipeList recipeList;
	private List<House> houses;

	private ResponseRequester requester;
	private boolean lookingForGroup = false;
	private Storage inventory;
	private Storage[] petBag = new Storage[StorageType.PET_BAG_MAX - StorageType.PET_BAG_MIN + 1];
	private Storage[] cabinets = new Storage[StorageType.HOUSE_WH_MAX - StorageType.HOUSE_WH_MIN + 1];
	private Storage regularWarehouse;
	private Storage accountWarehouse;
	private Equipment equipment;
	private HouseRegistry houseRegistry;

	private PlayerStatsTemplate playerStatsTemplate;
	private final AbsoluteStatOwner absStatsHolder;
	private PlayerSettings playerSettings;

	private org.lightning.digital.game.model.team2.group.PlayerGroup playerGroup2;
	private PlayerAllianceGroup playerAllianceGroup;

	private AbyssRank abyssRank;
	private NpcFactions npcFactions;
	private Rates rates;

	private int flyState = 0;
	private int arcadeUpgradeFrenzy = 0;
	private int arcadeUpgradeLevel = 1;
	private boolean arcadeUpgradeIsFrenzy = false;
	private boolean isTrading;
	private long prisonTimer = 0;
	private long startPrison;
	private boolean invul;
	private FlyController flyController;
	private CraftingTask craftingTask;
	private int flightTeleportId;
	private int flightDistance;
	private Summon summon;
	private SummonedObject<?> summonedObj;
	private Pet toyPet;
	private Kisk kisk;
	private boolean isResByPlayer = false;
	private int resurrectionSkill = 0;
	private boolean isFlyingBeforeDeath = false;
	private boolean isGagged = false;
	private boolean edit_mode = false;
	private Npc postman = null;
	private boolean isInResurrectPosState = false;
	private float resPosX = 0;
	private float resPosY = 0;
	private float resPosZ = 0;
	private boolean underNoFPConsum = false;
	private boolean isAdminTeleportation = false;
	private boolean cooldownZero = false;
	private boolean isUnderInvulnerableWing = false;
	private boolean isWispable = true;
	private boolean isCommandUsed = false;

	private int abyssRankListUpdateMask = 0;

	private BindPointPosition bindPoint;

	private Map<Integer, ItemCooldown> itemCoolDowns;
	private PortalCooldownList portalCooldownList;
	private CraftCooldownList craftCooldownList;
	private HouseObjectCooldownList houseObjectCooldownList;
	private long nextSkillUse;
	private ChainSkills chainSkills;
	private Map<AttackStatus, Long> lastCounterSkill = new HashMap<AttackStatus, Long>();

	private int dualEffectValue = 0;
	/**
	 * Static information for players
	 */
	private boolean isAttackMode = false;

	private long gatherableTimer = 0;
	private long stopGatherable;
	private String captchaWord;
	private byte[] captchaImage;

	private int rebirthResurrectPercent = 1;
	private int rebirthSkill = 0;

	/**
	 * Connection of this Player.
	 */
	private AionConnection clientConnection;
	private FlyPathEntry flyLocationId;
	private long flyStartTime;

	private EmotionList emotions;
	private MotionList motions;

	private long flyReuseTime;

	private boolean isMentor;

	private long lastMsgTime = 0;
	private int floodMsgCount = 0;

	private int lootingNpcOid;
	private boolean rebirthRevive;

	// Needed to remove supplements queue
	private int subtractedSupplementsCount;
	private int subtractedSupplementId;
	private int portAnimation;
	private boolean isInSprintMode;
	private List<ActionObserver> rideObservers;
	private SerialKiller skList;

	byte buildingOwnerStates = PlayerHouseOwnerFlags.BUY_STUDIO_ALLOWED.getId();
	private int battleReturnMap;
	private float[] battleReturnCoords;
	private int robotId;

	private Language language = Language.valueOf(GSConfig.DEFAULT_LANGUAGE);
	private AchievementsStateList achievementsStateList;
	private Map<String, EquipmentSet> equipmentSets;
	private boolean isBandit = false;
	private EventRating playerEventRating;
	private AccessLevelType accessLevelType;
	private EventSettings eventSettings;
	private AnticheatSettings anticheatSettings;
	private Map<String, CommandCooldown> commandColldowns;
	private boolean isOnFastTrack = false;
	public int FAST_TRACK_TYPE = 0;// 0 = nothing,1 = moved exact current,2 = already moved;

	private Map<Integer, EventPortalCooldown> eventPortalCooldown;
	private Map<Integer, AccountEventCooldown> accountEventCooldown;
	private boolean stumbleBug;

	public Player(PlayerController controller, PlayerCommonData plCommonData, PlayerAppearance appereance,
			Account account) {
		super(plCommonData.getPlayerObjId(), controller, null, plCommonData, plCommonData.getPosition());
		this.daoVars = MySQLDataBaseLoader.get(PlayerVarsDAO.class);
		this.playerCommonData = plCommonData;
		this.playerAppearance = appereance;
		this.playerAccount = account;
		this.requester = new ResponseRequester(this);
		this.questStateList = new QuestStateList();
		this.titleList = new TitleList();
		this.portalCooldownList = new PortalCooldownList(this);
		this.craftCooldownList = new CraftCooldownList(this);
		this.houseObjectCooldownList = new HouseObjectCooldownList(this);
		this.toyPetList = new PetList(this);
		controller.setOwner(this);
		moveController = new PlayerMoveController(this);
		plCommonData.setBoundingRadius(new BoundRadius(0.5f, 0.5f, getPlayerAppearance().getHeight()));
		setPlayerStatsTemplate(DataManager.PLAYER_STATS_DATA.getTemplate(this));
		setGameStats(new PlayerGameStats(this));
		setLifeStats(new PlayerLifeStats(this));
		skList = new SerialKiller(this);
		absStatsHolder = new AbsoluteStatOwner(this, 0);

		this.equipmentSets = new HashMap<>();
		this.playerEventRating = MySQLDataBaseLoader.get(PlayerEventRatingDAO.class).loadRating(this);
		this.accessLevelType = account.getAccessLevelType();
		this.eventSettings = new EventSettings(this);
		this.anticheatSettings = new AnticheatSettings();
		this.commandColldowns = new HashMap<>();
		this.eventPortalCooldown = MySQLDataBaseLoader.get(EventPortalCooldownsDAO.class).load(this);
		this.accountEventCooldown = MySQLDataBaseLoader.get(AccountEventCooldownsDAO.class).load(this);
	}

	public boolean isInPlayerMode(PlayerMode mode) {
		return PlayerActions.isInPlayerMode(this, mode);
	}

	public void setPlayerMode(PlayerMode mode, Object obj) {
		PlayerActions.setPlayerMode(this, mode, obj);
	}

	public void unsetPlayerMode(PlayerMode mode) {
		PlayerActions.unsetPlayerMode(this, mode);
	}

	@Override
	public PlayerMoveController getMoveController() {
		return (PlayerMoveController) super.getMoveController();
	}

	@Override
	protected final AggroList createAggroList() {
		return new PlayerAggroList(this);
	}

	public PlayerCommonData getCommonData() {
		return playerCommonData;
	}

	@Override
	public String getName() {
		return playerCommonData.getName();
	}

	public PlayerAppearance getPlayerAppearance() {
		return playerAppearance;
	}

	public void setPlayerAppearance(PlayerAppearance playerAppearance) {
		this.playerAppearance = playerAppearance;
	}

	/**
	 * Only use for the Size admin command
	 * 
	 * @return PlayerAppearance : The saved player's appearance, to rollback his
	 *         appearance
	 */
	public PlayerAppearance getSavedPlayerAppearance() {
		return savedPlayerAppearance;
	}

	/**
	 * Only use for the Size admin command
	 * 
	 * @param playerAppearance PlayerAppearance : The saved player's appearance, to
	 *                         rollback his appearance
	 */
	public void setSavedPlayerAppearance(PlayerAppearance savedPlayerAppearance) {
		this.savedPlayerAppearance = savedPlayerAppearance;
	}

	/**
	 * Set connection of this player.
	 * 
	 * @param clientConnection
	 */
	public void setClientConnection(AionConnection clientConnection) {
		this.clientConnection = clientConnection;
	}

	/**
	 * Get connection of this player.
	 * 
	 * @return AionConnection of this player.
	 */
	public AionConnection getClientConnection() {
		return this.clientConnection;
	}

	public MacroList getMacroList() {
		return macroList;
	}

	public void setMacroList(MacroList macroList) {
		this.macroList = macroList;
	}

	public PlayerSkillList getSkillList() {
		return skillList;
	}

	public void setSkillList(PlayerSkillList skillList) {
		this.skillList = skillList;
	}

	/**
	 * @return the toyPet
	 */
	public Pet getPet() {
		return toyPet;
	}

	/**
	 * @param toyPet the toyPet to set
	 */
	public void setToyPet(Pet toyPet) {
		this.toyPet = toyPet;
	}

	/**
	 * Gets this players Friend List
	 * 
	 * @return FriendList
	 */
	public FriendList getFriendList() {
		return friendList;
	}

	/**
	 * Is this player looking for a group
	 * 
	 * @return true or false
	 */
	public boolean isLookingForGroup() {
		return lookingForGroup;
	}

	/**
	 * Sets whether or not this player is looking for a group
	 * 
	 * @param lookingForGroup
	 */
	public void setLookingForGroup(boolean lookingForGroup) {
		this.lookingForGroup = lookingForGroup;
	}

	public boolean isAttackMode() {
		return isAttackMode;
	}

	public void setAttackMode(boolean isAttackMode) {
		this.isAttackMode = isAttackMode;
	}

	public boolean isNotGatherable() {
		return gatherableTimer != 0;
	}

	public void setGatherableTimer(long gatherableTimer) {
		if (gatherableTimer < 0)
			gatherableTimer = 0;

		this.gatherableTimer = gatherableTimer;
	}

	public long getGatherableTimer() {
		return gatherableTimer;
	}

	public long getStopGatherable() {
		return stopGatherable;
	}

	public void setStopGatherable(long stopGatherable) {
		this.stopGatherable = stopGatherable;
	}

	public String getCaptchaWord() {
		return captchaWord;
	}

	public void setCaptchaWord(String captchaWord) {
		this.captchaWord = captchaWord;
	}

	public byte[] getCaptchaImage() {
		return captchaImage;
	}

	public void setCaptchaImage(byte[] captchaImage) {
		this.captchaImage = captchaImage;
	}

	/**
	 * Sets this players friend list. <br />
	 * Remember to send the player the <tt>SM_FRIEND_LIST</tt> packet.
	 * 
	 * @param list
	 */
	public void setFriendList(FriendList list) {
		this.friendList = list;
	}

	public BlockList getBlockList() {
		return blockList;
	}

	public void setBlockList(BlockList list) {
		this.blockList = list;
	}

	public final PetList getPetList() {
		return toyPetList;
	}

	@Override
	public PlayerLifeStats getLifeStats() {
		return (PlayerLifeStats) super.getLifeStats();
	}

	@Override
	public PlayerGameStats getGameStats() {
		return (PlayerGameStats) super.getGameStats();
	}

	/**
	 * Gets the ResponseRequester for this player
	 * 
	 * @return ResponseRequester
	 */
	public ResponseRequester getResponseRequester() {
		return requester;
	}

	public boolean isOnline() {
		return getClientConnection() != null;
	}

	public int getQuestExpands() {
		return this.playerCommonData.getQuestExpands();
	}

	public int getNpcExpands() {
		return this.playerCommonData.getNpcExpands();
	}

	public int getItemExpands() {
		return this.playerCommonData.getItemExpands();
	}

	public void setCubeLimit() {
		getInventory().setLimit(StorageType.CUBE.getLimit()
				+ (getNpcExpands() + getQuestExpands() + getItemExpands()) * getInventory().getRowLength());
	}

	public PlayerClass getPlayerClass() {
		return playerCommonData.getPlayerClass();
	}

	public Gender getGender() {
		return playerCommonData.getGender();
	}

	/**
	 * Return PlayerController of this Player Object.
	 * 
	 * @return PlayerController.
	 */
	@Override
	public PlayerController getController() {
		return (PlayerController) super.getController();
	}

	@Override
	public byte getLevel() {
		return (byte) playerCommonData.getLevel();
	}

	/**
	 * @return the inventory
	 */

	public Equipment getEquipment() {
		return equipment;
	}

	public void setEquipment(Equipment equipment) {
		this.equipment = equipment;
	}

	/**
	 * @return the player private store
	 */
	public PrivateStore getStore() {
		return store;
	}

	/**
	 * @param store the store that needs to be set
	 */
	public void setStore(PrivateStore store) {
		this.store = store;
	}

	/**
	 * @return the questStatesList
	 */
	public QuestStateList getQuestStateList() {
		return questStateList;
	}

	/**
	 * @param questStateList the QuestStateList to set
	 */
	public void setQuestStateList(QuestStateList questStateList) {
		this.questStateList = questStateList;
		QuestState ceremonyQuestState = null;
		switch (getRace()) {
			case ELYOS:
				ceremonyQuestState = questStateList.getQuestState(1007);
				break;
			case ASMODIANS:
				ceremonyQuestState = questStateList.getQuestState(2009);
				break;
			}
		if (ceremonyQuestState == null)
			return;
		playerCommonData.setDaeva(ceremonyQuestState.getStatus() == QuestStatus.COMPLETE);
	}

	/**
	 * @return the playerStatsTemplate
	 */
	public PlayerStatsTemplate getPlayerStatsTemplate() {
		return playerStatsTemplate;
	}

	/**
	 * @param playerStatsTemplate the playerStatsTemplate to set
	 */
	public void setPlayerStatsTemplate(PlayerStatsTemplate playerStatsTemplate) {
		this.playerStatsTemplate = playerStatsTemplate;
	}

	public RecipeList getRecipeList() {
		return recipeList;
	}

	public void setRecipeList(RecipeList recipeList) {
		this.recipeList = recipeList;
	}

	/**
	 * @param inventory the inventory to set Inventory should be set right after
	 *                  player object is created
	 */
	public void setStorage(Storage storage, StorageType storageType) {
		if (storageType == StorageType.CUBE) {
			this.inventory = storage;
		}
		if (storageType.getId() >= StorageType.PET_BAG_MIN && storageType.getId() <= StorageType.PET_BAG_MAX) {
			this.petBag[storageType.getId() - StorageType.PET_BAG_MIN] = storage;
		}
		if (storageType.getId() >= StorageType.HOUSE_WH_MIN && storageType.getId() <= StorageType.HOUSE_WH_MAX) {
			this.cabinets[storageType.getId() - StorageType.HOUSE_WH_MIN] = storage;
		}
		if (storageType == StorageType.REGULAR_WAREHOUSE) {
			this.regularWarehouse = storage;
		}
		if (storageType == StorageType.ACCOUNT_WAREHOUSE) {
			this.accountWarehouse = storage;
		}
		storage.setOwner(this);
	}

	/**
	 * @param storageType
	 * @return
	 */
	public IStorage getStorage(int storageType) {
		if (storageType == StorageType.REGULAR_WAREHOUSE.getId())
			return regularWarehouse;

		if (storageType == StorageType.ACCOUNT_WAREHOUSE.getId())
			return accountWarehouse;

		if (storageType == StorageType.LEGION_WAREHOUSE.getId() && getLegion() != null) {
			return new LegionStorageProxy(getLegion().getLegionWarehouse(), this);
		}

		if (storageType >= StorageType.PET_BAG_MIN && storageType <= StorageType.PET_BAG_MAX)
			return petBag[storageType - StorageType.PET_BAG_MIN];

		if (storageType >= StorageType.HOUSE_WH_MIN && storageType <= StorageType.HOUSE_WH_MAX)
			return cabinets[storageType - StorageType.HOUSE_WH_MIN];

		if (storageType == StorageType.CUBE.getId())
			return inventory;
		return null;
	}

	public Storage[] getPetBag() {
		return this.petBag;
	}

	/**
	 * Items from UPDATE_REQUIRED storages and equipment
	 * 
	 * @return
	 */
	public List<Item> getDirtyItemsToUpdate() {
		List<Item> dirtyItems = new ArrayList<Item>();

		IStorage cubeStorage = getStorage(StorageType.CUBE.getId());
		if (cubeStorage.getPersistentState() == PersistentState.UPDATE_REQUIRED) {
			dirtyItems.addAll(cubeStorage.getItemsWithKinah());
			dirtyItems.addAll(cubeStorage.getDeletedItems());
			cubeStorage.setPersistentState(PersistentState.UPDATED);
		}

		IStorage regularWhStorage = getStorage(StorageType.REGULAR_WAREHOUSE.getId());
		if (regularWhStorage.getPersistentState() == PersistentState.UPDATE_REQUIRED) {
			dirtyItems.addAll(regularWhStorage.getItemsWithKinah());
			dirtyItems.addAll(regularWhStorage.getDeletedItems());
			regularWhStorage.setPersistentState(PersistentState.UPDATED);
		}

		IStorage accountWhStorage = getStorage(StorageType.ACCOUNT_WAREHOUSE.getId());
		if (accountWhStorage.getPersistentState() == PersistentState.UPDATE_REQUIRED) {
			dirtyItems.addAll(accountWhStorage.getItemsWithKinah());
			dirtyItems.addAll(accountWhStorage.getDeletedItems());
			accountWhStorage.setPersistentState(PersistentState.UPDATED);
		}

		IStorage legionWhStorage = getStorage(StorageType.LEGION_WAREHOUSE.getId());
		if (legionWhStorage != null) {
			if (legionWhStorage.getPersistentState() == PersistentState.UPDATE_REQUIRED) {
				dirtyItems.addAll(legionWhStorage.getItemsWithKinah());
				dirtyItems.addAll(legionWhStorage.getDeletedItems());
				legionWhStorage.setPersistentState(PersistentState.UPDATED);
			}
		}

		for (int petBagId = StorageType.PET_BAG_MIN; petBagId <= StorageType.PET_BAG_MAX; petBagId++) {
			IStorage petBag = getStorage(petBagId);
			if (petBag != null && petBag.getPersistentState() == PersistentState.UPDATE_REQUIRED) {
				dirtyItems.addAll(petBag.getItemsWithKinah());
				dirtyItems.addAll(petBag.getDeletedItems());
				petBag.setPersistentState(PersistentState.UPDATED);
			}
		}

		for (int houseWhId = StorageType.HOUSE_WH_MIN; houseWhId <= StorageType.HOUSE_WH_MAX; houseWhId++) {
			IStorage cabinet = getStorage(houseWhId);
			if (cabinet != null && cabinet.getPersistentState() == PersistentState.UPDATE_REQUIRED) {
				dirtyItems.addAll(cabinet.getItemsWithKinah());
				dirtyItems.addAll(cabinet.getDeletedItems());
				cabinet.setPersistentState(PersistentState.UPDATED);
			}
		}

		Equipment equipment = getEquipment();
		if (equipment.getPersistentState() == PersistentState.UPDATE_REQUIRED) {
			dirtyItems.addAll(equipment.getEquippedItems());
			equipment.setPersistentState(PersistentState.UPDATED);
		}

		return dirtyItems;
	}

	/**
	 * //TODO probably need to optimize here
	 * 
	 * @return
	 */
	public List<Item> getAllItems() {
		List<Item> items = new ArrayList<>();
		items.addAll(this.inventory.getItemsWithKinah());
		if (this.regularWarehouse != null)
			items.addAll(this.regularWarehouse.getItemsWithKinah());
		if (this.accountWarehouse != null)
			items.addAll(this.accountWarehouse.getItemsWithKinah());

		for (int petBagId = StorageType.PET_BAG_MIN; petBagId <= StorageType.PET_BAG_MAX; petBagId++) {
			IStorage petBag = getStorage(petBagId);
			if (petBag != null)
				items.addAll(petBag.getItemsWithKinah());
		}

		for (int houseWhId = StorageType.HOUSE_WH_MIN; houseWhId <= StorageType.HOUSE_WH_MAX; houseWhId++) {
			IStorage cabinet = getStorage(houseWhId);
			if (cabinet != null)
				items.addAll(cabinet.getItemsWithKinah());
		}

		items.addAll(getEquipment().getEquippedItems());
		return items;
	}

	public Storage getInventory() {
		return inventory;
	}

	/**
	 * @return the playerSettings
	 */
	public PlayerSettings getPlayerSettings() {
		return playerSettings;
	}

	/**
	 * @param playerSettings the playerSettings to set
	 */
	public void setPlayerSettings(PlayerSettings playerSettings) {
		this.playerSettings = playerSettings;
	}

	public TitleList getTitleList() {
		return titleList;
	}

	public void setTitleList(TitleList titleList) {
		this.titleList = titleList;
		titleList.setOwner(this);
	}

	public org.lightning.digital.game.model.team2.group.PlayerGroup getPlayerGroup2() {
		return playerGroup2;
	}

	public void setPlayerGroup2(org.lightning.digital.game.model.team2.group.PlayerGroup playerGroup) {
		this.playerGroup2 = playerGroup;
	}

	/**
	 * @return the abyssRank
	 */
	public AbyssRank getAbyssRank() {
		return abyssRank;
	}

	/**
	 * @param abyssRank the abyssRank to set
	 */
	public void setAbyssRank(AbyssRank abyssRank) {
		this.abyssRank = abyssRank;
	}

	@Override
	public PlayerEffectController getEffectController() {
		return (PlayerEffectController) super.getEffectController();
	}

	public void onLoggedIn() {
		friendList.setStatus(Status.ONLINE, getCommonData());
	}

	public void onLoggedOut() {
		requester.denyAll();
		friendList.setStatus(FriendList.Status.OFFLINE, getCommonData());
	}

	/**
	 * Returns true if has valid LegionMember
	 */
	public boolean isLegionMember() {
		return legionMember != null;
	}

	/**
	 * @param legionMember the legionMember to set
	 */
	public void setLegionMember(LegionMember legionMember) {
		this.legionMember = legionMember;
	}

	/**
	 * @return the legionMember
	 */
	public LegionMember getLegionMember() {
		return legionMember;
	}

	/**
	 * @return the legion
	 */
	public Legion getLegion() {
		return legionMember != null ? legionMember.getLegion() : null;
	}

	/**
	 * Checks if object id's are the same
	 * 
	 * @return true if the object id is the same
	 */
	public boolean sameObjectId(int objectId) {
		return this.getObjectId() == objectId;
	}

	/**
	 * @return true if a player has a store opened
	 */
	public boolean hasStore() {
		if (getStore() != null)
			return true;
		return false;
	}

	/**
	 * Removes legion from player
	 */
	public void resetLegionMember() {
		setLegionMember(null);
	}

	public boolean isInGroup2() {
		return playerGroup2 != null;
	}

	/**
	 * Access level of this player
	 * 
	 * @return byte
	 */
	public byte getAccessLevel() {
		return playerAccount.getAccessLevel();
	}

	/**
	 * accountName of this player
	 * 
	 * @return int
	 */
	public String getAcountName() {
		return playerAccount.getName();
	}

	/**
	 * @return the rates
	 */
	public Rates getRates() {
		if (rates == null)
			rates = new RegularRates();
		return rates;
	}

	/**
	 * @param rates the rates to set
	 */
	public void setRates(Rates rates) {
		this.rates = rates;
	}

	public int getWarehouseSize() {
		return this.playerCommonData.getWhNpcExpands() + this.playerCommonData.getWhBonusExpands();
	}

	public int getWhNpcExpands() {
		return this.playerCommonData.getWhNpcExpands();
	}

	public int getWhBonusExpands() {
		return this.playerCommonData.getWhBonusExpands();
	}

	public void setWarehouseLimit() {
		getWarehouse().setLimit(
				StorageType.REGULAR_WAREHOUSE.getLimit() + (getWarehouseSize() * getWarehouse().getRowLength()));
	}

	/**
	 * @return regularWarehouse
	 */
	public Storage getWarehouse() {
		return regularWarehouse;
	}

	/**
	 * 0: regular, 1: fly, 2: glide its bitset
	 */
	public int getFlyState() {
		return this.flyState;
	}

	public void setFlyState(FlyState flyState) {
		this.flyState |= flyState.getId();
	}

	public void unsetFlyState(FlyState flyState) {
		this.flyState &= ~flyState.getId();
	}

	public boolean isInFlyState(FlyState flyState) {
		int isState = this.flyState & flyState.getId();

		if (isState == flyState.getId())
			return true;

		return false;
	}

	/**
	 * CreatureState is unreliable for players returns true if player is flying or
	 * gliding
	 * 
	 * @return boolean
	 */
	@Override
	public boolean isFlying() {
		return (flyState >= 1);
	}

	/**
	 * CreatureState is unreliable for players returns true if player is flying
	 * 
	 * @return boolean
	 */
	@Override
	public boolean isInFlyingState() {
		return this.isInFlyState(FlyState.FLYING);
	}

	public boolean isInGlidingState() {
		return this.isInFlyState(FlyState.GLIDING);
	}

	public int getArcadeUpgradeFrenzy() {
		return this.arcadeUpgradeFrenzy;
	}

	public void setArcadeUpgradeFrenzy(int arcadeUpgradeFrenzy) {
		this.arcadeUpgradeFrenzy = arcadeUpgradeFrenzy;
	}

	public int getArcadeUpgradeLevel() {
		return this.arcadeUpgradeLevel;
	}

	public void setArcadeUpgradeLevel(int arcadeUpgradeLevel) {
		this.arcadeUpgradeLevel = arcadeUpgradeLevel;
	}

	public boolean getArcadeUpgradeIsFrenzy() {
		return this.arcadeUpgradeIsFrenzy;
	}

	public void setArcadeUpgradeIsFrenzy(boolean arcadeUpgradeIsFrenzy) {
		this.arcadeUpgradeIsFrenzy = arcadeUpgradeIsFrenzy;
	}

	/**
	 * @return the isTrading
	 */
	public boolean isTrading() {
		return isTrading;
	}

	/**
	 * @param isTrading the isTrading to set
	 */
	public void setTrading(boolean isTrading) {
		this.isTrading = isTrading;
	}

	/**
	 * @return the isInPrison
	 */
	public boolean isInPrison() {
		return prisonTimer != 0;
	}

	/**
	 * @param prisonTimer the prisonTimer to set
	 */
	public void setPrisonTimer(long prisonTimer) {
		if (prisonTimer < 0)
			prisonTimer = 0;

		this.prisonTimer = prisonTimer;
	}

	/**
	 * @return the prisonTimer
	 */
	public long getPrisonTimer() {
		return prisonTimer;
	}

	/**
	 * @return the time in ms of start prison
	 */
	public long getStartPrison() {
		return startPrison;
	}

	/**
	 * @param start : The time in ms of start prison
	 */
	public void setStartPrison(long start) {
		this.startPrison = start;
	}

	/**
	 * @return
	 */
	public boolean isProtectionActive() {
		return isInVisualState(CreatureVisualState.BLINKING);
	}

	/**
	 * Check is player is invul
	 * 
	 * @return boolean
	 **/
	public boolean isInvul() {
		return invul;
	}

	/**
	 * Sets invul on player
	 * 
	 * @param invul - boolean
	 **/
	public void setInvul(boolean invul) {
		this.invul = invul;
	}

	public void setMailbox(Mailbox mailbox) {
		this.mailbox = mailbox;
	}

	public Mailbox getMailbox() {
		return mailbox;
	}

	/**
	 * @return the flyController
	 */
	public FlyController getFlyController() {
		return flyController;
	}

	/**
	 * @param flyController the flyController to set
	 */
	public void setFlyController(FlyController flyController) {
		this.flyController = flyController;
	}

	public int getLastOnline() {
		Timestamp lastOnline = playerCommonData.getLastOnline();
		if (lastOnline == null || isOnline())
			return 0;

		return (int) (lastOnline.getTime() / 1000);
	}

	/**
	 * @param craftingTask
	 */
	public void setCraftingTask(CraftingTask craftingTask) {
		this.craftingTask = craftingTask;
	}

	/**
	 * @return
	 */
	public CraftingTask getCraftingTask() {
		return craftingTask;
	}

	/**
	 * @param flightTeleportId
	 */
	public void setFlightTeleportId(int flightTeleportId) {
		this.flightTeleportId = flightTeleportId;
	}

	/**
	 * @return flightTeleportId
	 */
	public int getFlightTeleportId() {
		return flightTeleportId;
	}

	/**
	 * @param flightDistance
	 */
	public void setFlightDistance(int flightDistance) {
		this.flightDistance = flightDistance;

	}

	/**
	 * @param path
	 */
	public void setCurrentFlypath(FlyPathEntry path) {
		this.flyLocationId = path;
		if (path != null)
			this.flyStartTime = System.currentTimeMillis();
		else
			this.flyStartTime = 0;
	}

	/**
	 * @return flightDistance
	 */
	public int getFlightDistance() {
		return flightDistance;
	}

	/**
	 * @return
	 */
	public boolean isUsingFlyTeleport() {
		return isInState(CreatureState.FLIGHT_TELEPORT) && flightTeleportId != 0;
	}

	public boolean isGM() {
		return getAccessLevel() >= AdminConfig.GM_LEVEL;
	}

	@Override
	public boolean isEnemy(Creature creature) {
		return creature.isEnemyFrom(this) || this.isEnemyFrom(creature);
	}

	@Override
	public boolean isEnemyFrom(Npc enemy) {
		switch (CreatureType.getCreatureType(enemy.getType(this))) {
		case AGGRESSIVE:
		case ATTACKABLE:
			return true;
		}
		return false;
	}

	/**
	 * Player enemies:<br>
	 * - different race<br>
	 * - duel partner<br>
	 * - in pvp zone
	 * 
	 * @param enemy
	 * @return
	 */
	@Override
	public boolean isEnemyFrom(Player enemy) {
		if (this.getObjectId() == enemy.getObjectId())
			return false;
		else if (ForItSelfModeService.isHermit(enemy) && !isInSameTeam(enemy)
				|| ForItSelfModeService.isHermit(this) && !isInSameTeam(enemy))
			return true;
		else if (ForItSelfModeService.isHermit(enemy) && isInSameTeam(enemy)
				|| ForItSelfModeService.isHermit(this) && isInSameTeam(enemy))
			return false;
		else if ((this.getAdminEnmity() > 1 || enemy.getAdminEnmity() > 1))
			return false;
		else if (InstanceType.isInPeace(enemy) && !this.getController().isDueling(enemy))
			return false;
		else if (InstanceType.isInTVT(enemy) && isInSameTeam(enemy))
			return false;
		else if (InstanceType.isInTVT(enemy) && !isInSameTeam(enemy))
			return true;
		else if (InstanceType.isInFFA(enemy))
			return true;
		else if (enemy.isBandit()) {
			return true;
		} else if (InstanceType.isInLegionWar(enemy)) {
			if (!enemy.isLegionMember())
				return true;
			if (!this.isLegionMember())
				return true;
			if (enemy.getLegion().getLegionId() == this.getLegion().getLegionId())
				return false;
			else
				return true;
		} else if (canPvP(enemy) || this.getController().isDueling(enemy))
			return true;
		else
			return false;
	}

	public boolean isAggroIconTo(Player player) {
		if (getAdminEnmity() > 1 || player.getAdminEnmity() > 1)
			return true;
		else if (LegionWarsService.getInstance().isEnemy(this, player))
			return true;
		return !player.getRace().equals(getRace()) && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE; //Validator race
	}

	private boolean canPvP(Player enemy) {
		int worldId = enemy.getWorldId();
		if (!enemy.getRace().equals(getRace()) && !PlayerConfig.PLAYER_RACE_VALIDATE_OFF_ENABLE) { //Validator race
			return isInsidePvPZone() && enemy.isInsidePvPZone();
		} else if (worldId == 110010000 || worldId == 120010000 || isInInstance()) {
			return isInsideZoneType(ZoneType.PVP) && enemy.isInsideZoneType(ZoneType.PVP) && !isInSameTeam(enemy);
		}
		return false;
	}

	public boolean isInSameTeam(Player player) {
		if (WorldActionService.getInstance().isInSameTeamOverriden(player)) {
			return WorldActionService.getInstance().isInSameTeam(this, player);
		} else if (isInGroup2() && player.isInGroup2()) {
			return getPlayerGroup2().getTeamId().equals(player.getPlayerGroup2().getTeamId());
		} else if (isInAlliance2() && player.isInAlliance2()) {
			return getPlayerAlliance2().getObjectId().equals(player.getPlayerAlliance2().getObjectId());
		} else if (isInLeague() && player.isInLeague()) {
			return getPlayerAllianceGroup2().getObjectId().equals(player.getPlayerAllianceGroup2().getObjectId());
		}
		return false;
	}

	@Override
	public boolean canSee(Creature creature) {
		if (creature.isInVisualState(CreatureVisualState.BLINKING))
			return true;

		if (creature instanceof Player && isInSameTeam((Player) creature))
			return true;

		if (creature instanceof Trap && ((Trap) creature).getCreator().getObjectId() == this.getObjectId())
			return true;

		return creature.getVisualState() <= getSeeState();
	}

	@Override
	public TribeClass getTribe() {
		TribeClass transformTribe = getTransformModel().getTribe();
		if (transformTribe != null) {
			return transformTribe;
		}
		if (WorldActionService.getInstance().getTribe(this) != null)
			return WorldActionService.getInstance().getTribe(this);
		return getRace() == Race.ELYOS ? TribeClass.PC : TribeClass.PC_DARK;
	}

	@Override
	public TribeClass getBaseTribe() {
		TribeClass transformTribe = getTransformModel().getTribe();
		if (transformTribe != null) {
			return DataManager.TRIBE_RELATIONS_DATA.getBaseTribe(transformTribe);
		}
		return getTribe();
	}

	/**
	 * @return the summon
	 */
	public Summon getSummon() {
		return summon;
	}

	/**
	 * @param summon the summon to set
	 */
	public void setSummon(Summon summon) {
		this.summon = summon;
	}

	/**
	 * @return the summoned object
	 */
	public SummonedObject<?> getSummonedObj() {
		return summonedObj;
	}

	/**
	 * @param summonedObj the summoned object to set
	 */
	public void setSummonedObj(SummonedObject<?> summonedObj) {
		this.summonedObj = summonedObj;
	}

	/**
	 * @param new kisk to bind to (null if unbinding)
	 */
	public void setKisk(Kisk newKisk) {
		this.kisk = newKisk;
	}

	/**
	 * @return
	 */
	public Kisk getKisk() {
		return this.kisk;
	}

	/**
	 * @param delayId
	 * @return
	 */
	public boolean isItemUseDisabled(ItemUseLimits limits) {
		if (limits == null)
			return false;

		if (itemCoolDowns == null || !itemCoolDowns.containsKey(limits.getDelayId()))
			return false;

		Long coolDown = itemCoolDowns.get(limits.getDelayId()).getReuseTime();
		if (coolDown < System.currentTimeMillis()) {
			itemCoolDowns.remove(limits.getDelayId());
			return false;
		}

		return true;
	}

	/**
	 * @param delayId
	 * @return
	 */
	public long getItemCoolDown(int delayId) {
		if (itemCoolDowns == null || !itemCoolDowns.containsKey(delayId))
			return 0;

		return itemCoolDowns.get(delayId).getReuseTime();
	}

	/**
	 * @return the itemCoolDowns
	 */
	public Map<Integer, ItemCooldown> getItemCoolDowns() {
		return itemCoolDowns;
	}

	/**
	 * @param delayId
	 * @param time
	 * @param useDelay
	 */
	public void addItemCoolDown(int delayId, long time, int useDelay) {
		if (itemCoolDowns == null)
			itemCoolDowns = new ConcurrentHashMap<>();

		itemCoolDowns.put(delayId, new ItemCooldown(time, useDelay));
	}

	/**
	 * @param itemMask
	 */
	public void removeItemCoolDown(int itemMask) {
		if (itemCoolDowns == null)
			return;
		itemCoolDowns.remove(itemMask);
	}

	/**
	 * @param isGagged the isGagged to set
	 */
	public void setGagged(boolean isGagged) {
		this.isGagged = isGagged;
	}

	/**
	 * @return the isGagged
	 */
	public boolean isGagged() {
		return isGagged;
	}

	/**
	 * @return isAdminTeleportation
	 */
	public boolean getAdminTeleportation() {
		return isAdminTeleportation;
	}

	/**
	 * @param isAdminTeleportation
	 */
	public void setAdminTeleportation(boolean isAdminTeleportation) {
		this.isAdminTeleportation = isAdminTeleportation;
	}

	public final boolean isCoolDownZero() {
		return cooldownZero;
	}

	public final void setCoolDownZero(boolean cooldownZero) {
		this.cooldownZero = cooldownZero;
	}

	public void setPlayerResActivate(boolean isActivated) {
		this.isResByPlayer = isActivated;
	}

	public boolean getResStatus() {
		return isResByPlayer;
	}

	public int getResurrectionSkill() {
		return resurrectionSkill;
	}

	public void setResurrectionSkill(int resurrectionSkill) {
		this.resurrectionSkill = resurrectionSkill;
	}

	public void setIsFlyingBeforeDeath(boolean isActivated) {
		this.isFlyingBeforeDeath = isActivated;
	}

	public boolean getIsFlyingBeforeDeath() {
		return isFlyingBeforeDeath;
	}

	public org.lightning.digital.game.model.team2.alliance.PlayerAlliance getPlayerAlliance2() {
		return playerAllianceGroup != null ? playerAllianceGroup.getAlliance() : null;
	}

	public PlayerAllianceGroup getPlayerAllianceGroup2() {
		return playerAllianceGroup;
	}

	public boolean isInAlliance2() {
		return playerAllianceGroup != null;
	}

	public void setPlayerAllianceGroup2(PlayerAllianceGroup playerAllianceGroup) {
		this.playerAllianceGroup = playerAllianceGroup;
	}

	public final boolean isInLeague() {
		return isInAlliance2() && getPlayerAlliance2().isInLeague();
	}

	public final boolean isInTeam() {
		return isInGroup2() || isInAlliance2();
	}

	/**
	 * @return current {@link PlayerGroup}, {@link PlayerAlliance} or null
	 */
	public final TemporaryPlayerTeam<? extends TeamMember<Player>> getCurrentTeam() {
		return isInGroup2() ? getPlayerGroup2() : getPlayerAlliance2();
	}

	/**
	 * @return current {@link PlayerGroup}, {@link PlayerAllianceGroup} or null
	 */
	public final TemporaryPlayerTeam<? extends TeamMember<Player>> getCurrentGroup() {
		return isInGroup2() ? getPlayerGroup2() : getPlayerAllianceGroup2();
	}

	/**
	 * @return current team id
	 */
	public final int getCurrentTeamId() {
		return isInTeam() ? getCurrentTeam().getTeamId() : 0;
	}

	/**
	 * @param worldId
	 * @return
	 */
	public PortalCooldownList getPortalCooldownList() {
		return portalCooldownList;
	}

	public CraftCooldownList getCraftCooldownList() {
		return craftCooldownList;
	}

	public HouseObjectCooldownList getHouseObjectCooldownList() {
		return houseObjectCooldownList;
	}

	public SerialKiller getSKInfo() {
		return skList;
	}

	public void setSKInfo(SerialKiller serialKiller) {
		skList = serialKiller;
	}

	/**
	 * @author IlBuono
	 */
	public void setEditMode(boolean edit_mode) {
		this.edit_mode = edit_mode;
	}

	/**
	 * @author IlBuono
	 */
	public boolean isInEditMode() {
		return edit_mode;
	}

	public Npc getPostman() {
		return postman;
	}

	public void setPostman(Npc postman) {
		this.postman = postman;
	}

	public Account getPlayerAccount() {
		return playerAccount;
	}

	/**
	 * Quest completion
	 * 
	 * @param questId
	 * @return
	 */
	public boolean isCompleteQuest(int questId) {
		QuestState qs = getQuestStateList().getQuestState(questId);

		if (qs == null)
			return false;

		return qs.getStatus() == QuestStatus.COMPLETE;
	}

	public long getNextSkillUse() {
		return nextSkillUse;
	}

	public void setNextSkillUse(long nextSkillUse) {
		this.nextSkillUse = nextSkillUse;
	}

	/**
	 * chain skills
	 */
	public ChainSkills getChainSkills() {
		if (this.chainSkills == null)
			this.chainSkills = new ChainSkills();
		return this.chainSkills;
	}

	public void setLastCounterSkill(AttackStatus status) {
		long time = System.currentTimeMillis();
		AttackStatus result = AttackStatus.getBaseStatus(status);

		switch (result) {
		case DODGE:
			this.lastCounterSkill.put(AttackStatus.DODGE, time);
			break;
		case PARRY:
			this.lastCounterSkill.put(AttackStatus.PARRY, time);
			break;
		case BLOCK:
			this.lastCounterSkill.put(AttackStatus.BLOCK, time);
			break;
		case RESIST:
			this.lastCounterSkill.put(AttackStatus.RESIST, time);
		}
	}

	public long getLastCounterSkill(AttackStatus status) {
		if (this.lastCounterSkill.get(status) == null)
			return 0;

		return this.lastCounterSkill.get(status);
	}

	/**
	 * @return the dualEffectValue
	 */
	public int getDualEffectValue() {
		return dualEffectValue;
	}

	/**
	 * @param dualEffectValue the dualEffectValue to set
	 */
	public void setDualEffectValue(int dualEffectValue) {
		this.dualEffectValue = dualEffectValue;
	}

	/**
	 * @return the Resurrection Positional State
	 */
	public boolean isInResPostState() {
		return this.isInResurrectPosState;
	}

	/**
	 * @param the Resurrection Positional State to set
	 */
	public void setResPosState(boolean value) {
		this.isInResurrectPosState = value;
	}

	/**
	 * @param the Resurrection Positional X value to set
	 */
	public void setResPosX(float value) {
		this.resPosX = value;
	}

	/**
	 * @return the Resurrection Positional X value
	 */
	public float getResPosX() {
		return this.resPosX;
	}

	/**
	 * @param the Resurrection Positional Y value to set
	 */
	public void setResPosY(float value) {
		this.resPosY = value;
	}

	/**
	 * @return the Resurrection Positional Y value
	 */
	public float getResPosY() {
		return this.resPosY;
	}

	/**
	 * @param the Resurrection Positional Z value to set
	 */
	public void setResPosZ(float value) {
		this.resPosZ = value;
	}

	/**
	 * @return the Resurrection Positional Z value
	 */
	public float getResPosZ() {
		return this.resPosZ;
	}

	public boolean isInSiegeWorld() {
		switch (getWorldId()) {
		case 210050000:
		case 220070000:
		case 400010000:
			return true;
		default:
			return false;
		}
	}

	/**
	 * @return true if player is under NoFly Effect
	 */
	public boolean isUnderNoFly() {
		return this.getEffectController().isAbnormalSet(AbnormalState.NOFLY);
	}

	/**
	 * @param the status of NoFpConsum Effect
	 */
	public void setUnderNoFPConsum(boolean value) {
		this.underNoFPConsum = value;
	}

	/**
	 * @return true if player is under NoFpConsumEffect
	 */
	public boolean isUnderNoFPConsum() {
		return this.underNoFPConsum;
	}

	/**
	 * @return Returns the emotions.
	 */
	public EmotionList getEmotions() {
		return emotions;
	}

	/**
	 * @param emotions The emotions to set.
	 */
	public void setEmotions(EmotionList emotions) {
		this.emotions = emotions;
	}

	public int getRebirthResurrectPercent() {
		return rebirthResurrectPercent;
	}

	public void setRebirthResurrectPercent(int rebirthResurrectPercent) {
		this.rebirthResurrectPercent = rebirthResurrectPercent;
	}

	public int getRebirthSkill() {
		return rebirthSkill;
	}

	public void setRebirthSkill(int rebirthSkill) {
		this.rebirthSkill = rebirthSkill;
	}

	public BindPointPosition getBindPoint() {
		return bindPoint;
	}

	public void setBindPoint(BindPointPosition bindPoint) {
		this.bindPoint = bindPoint;
	}

	public int speedHackCounter;
	public int abnormalHackCounter;
	public long prevPosUT;
	public byte prevMoveType;
	private WorldPosition prevPos;

	@Override
	public ItemAttackType getAttackType() {
		Item weapon = getEquipment().getMainHandWeapon();
		if (weapon != null)
			return weapon.getItemTemplate().getAttackType();
		return ItemAttackType.PHYSICAL;
	}

	public long getFlyStartTime() {
		return this.flyStartTime;
	}

	public FlyPathEntry getCurrentFlyPath() {
		return flyLocationId;
	}

	public void setUnWispable() {
		this.isWispable = false;
	}

	public void setWispable() {
		this.isWispable = true;
	}

	public boolean isWispable() {
		return isWispable;
	}

	public boolean isInvulnerableWing() {
		return this.isUnderInvulnerableWing;
	}

	public void setInvulnerableWing(boolean value) {
		this.isUnderInvulnerableWing = value;
	}

	public void resetAbyssRankListUpdated() {
		this.abyssRankListUpdateMask = 0;
	}

	public void setAbyssRankListUpdated(AbyssRankUpdateType type) {
		this.abyssRankListUpdateMask |= type.value();
	}

	public boolean isAbyssRankListUpdated(AbyssRankUpdateType type) {
		return (this.abyssRankListUpdateMask & type.value()) == type.value();
	}

	public void addSalvationPoints(long points) {
		this.playerCommonData.addSalvationPoints(points);
		PacketSendUtility.sendPacket(this, new SM_STATS_INFO(this));
	}

	@Override
	public byte isPlayer() {
		if (this.isGM())
			return 2;
		else
			return 1;
	}

	/**
	 * @return the motions
	 */
	public MotionList getMotions() {
		return motions;
	}

	/**
	 * @param motions the motions to set
	 */
	public void setMotions(MotionList motions) {
		this.motions = motions;
	}

	/**
	 * @return the npcFactions
	 */
	public NpcFactions getNpcFactions() {
		return npcFactions;
	}

	/**
	 * @param npcFactions the npcFactions to set
	 */
	public void setNpcFactions(NpcFactions npcFactions) {
		this.npcFactions = npcFactions;
	}

	/**
	 * @return the flyReuseTime
	 */
	public long getFlyReuseTime() {
		return flyReuseTime;
	}

	/**
	 * @param flyReuseTime the flyReuseTime to set
	 */
	public void setFlyReuseTime(long flyReuseTime) {
		this.flyReuseTime = flyReuseTime;
	}

	/**
	 * Stone Use Order determined by highest inventory slot. :( If player has two
	 * types, wrong one might be used.
	 * 
	 * @param player
	 * @return selfRezItem
	 */
	public Item getSelfRezStone() {
		Item item = null;
		item = getReviveStone(161001001);
		if (item == null)
			item = getReviveStone(161000003);
		if (item == null)
			item = getReviveStone(161000004);
		if (item == null)
			item = getReviveStone(161000001);
		return item;
	}

	/**
	 * @param stoneItemId
	 * @return stoneItem or null
	 */
	private Item getReviveStone(int stoneId) {
		Item item = getInventory().getFirstItemByItemId(stoneId);
		if (item != null && isItemUseDisabled(item.getItemTemplate().getUseLimits()))
			item = null;
		return item;
	}

	/**
	 * Need to find how an item is determined as able to self-rez.
	 * 
	 * @return boolean can self rez with item
	 */
	public boolean haveSelfRezItem() {
		return (getSelfRezStone() != null);
	}

	/**
	 * Rebirth Effect is id 160.
	 * 
	 * @return
	 */
	public boolean haveSelfRezEffect() {
		if (getAccessLevel() >= AdminConfig.ADMIN_AUTO_RES)
			return true;

		// Store the effect info.
		List<Effect> effects = getEffectController().getAbnormalEffects();
		for (Effect effect : effects) {
			for (EffectTemplate template : effect.getEffectTemplates()) {
				if (template.getEffectid() == 160 && template instanceof RebirthEffect) {
					RebirthEffect rebirthEffect = (RebirthEffect) template;
					setRebirthResurrectPercent(rebirthEffect.getResurrectPercent());
					setRebirthSkill(rebirthEffect.getSkillId());
					return true;
				}
			}
		}
		return false;
	}

	public boolean hasResurrectBase() {
		List<Effect> effects = getEffectController().getAbnormalEffects();
		for (Effect effect : effects) {
			for (EffectTemplate template : effect.getEffectTemplates()) {
				if (template.getEffectid() == 160 && template instanceof ResurrectBaseEffect) {
					return true;
				}
			}
		}
		return false;
	}

	public void unsetResPosState() {
		if (isInResPostState()) {
			setResPosState(false);
			setResPosX(0);
			setResPosY(0);
			setResPosZ(0);
		}
	}

	public LootGroupRules getLootGroupRules() {
		if (isInGroup2()) {
			return getPlayerGroup2().getLootGroupRules();
		}
		if (isInAlliance2()) {
			return getPlayerAlliance2().getLootGroupRules();
		}
		return null;
	}

	public boolean isLooting() {
		return lootingNpcOid != 0;
	}

	public void setLootingNpcOid(int lootingNpcOid) {
		this.lootingNpcOid = lootingNpcOid;
	}

	public int getLootingNpcOid() {
		return lootingNpcOid;
	}

	public final boolean isMentor() {
		return isMentor;
	}

	public final void setMentor(boolean isMentor) {
		this.isMentor = isMentor;
	}

	@Override
	public Race getRace() {
		return playerCommonData.getRace();
	}

	private PlayerVarsDAO daoVars;
	private Map<String, Object> vars = new HashMap<>();

	public Map<String, Object> getVars() {
		return vars;
	}

	public boolean hasVar(String key) {
		return vars.containsKey(key);
	}

	public void setVar(String key, Object value, boolean sql) {
		vars.put(key, value);
		if (sql)
			daoVars.set(this.getObjectId(), key, value);
	}

	public Object getVar(String key) {
		return this.vars.get(key);
	}

	public int getVarInt(String key) {
		Object o = this.vars.get(key);
		if (o != null)
			return Integer.parseInt(o.toString());
		return 0;
	}

	public long getVarLong(String key) {
		Object o = this.vars.get(key);
		if (o != null)
			return Long.parseLong(o.toString());
		return 0;
	}

	public String getVarStr(String key) {
		Object o = this.vars.get(key);
		if (o != null)
			return o.toString();
		return null;
	}

	public void setVars(Map<String, Object> map) {
		this.vars = map;
	}

	private Map<String, Object> accountVars = new HashMap<>();

	public boolean hasAccountVar(String key) {
		return accountVars.containsKey(key);
	}

	public void setAccountVar(String key, Object value, boolean sql) {
		accountVars.put(key, value);
		if (sql)
			MySQLDataBaseLoader.get(AccountVarsDAO.class).set(getPlayerAccount().getId(), key, value);
	}

	public Object getAccountVar(String key) {
		return this.accountVars.get(key);
	}

	public int getAccountVarInt(String key) {
		Object o = this.accountVars.get(key);
		if (o != null)
			return Integer.parseInt(o.toString());
		return 0;
	}

	public String getAccountVarStr(String key) {
		Object o = this.accountVars.get(key);
		if (o != null)
			return o.toString();
		return null;
	}

	public void setAccountVars(Map<String, Object> map) {
		this.accountVars = map;
	}

	public Map<String, Object> getAccountVars() {
		return this.accountVars;
	}

	@Override
	public int getSkillCooldown(SkillTemplate template) {
		if (isCoolDownZero())
			return 0;
		if (this.getPosition() != null && this.getPosition().getWorldMapInstance() != null)
			return (int) (template.getCooldown()
					* WorldActionService.getInstance().getSkillUseCooldownRate(this, template));
		return template.getCooldown();
	}

	@Override
	public int getItemCooldown(ItemTemplate template) {
		if (isCoolDownZero())
			return 0;
//		if (this.getPosition() != null && this.getPosition().getWorldMapInstance() != null)
//			return (int) (template.getUseLimits().getDelayTime() * this.getPosition().getWorldMapInstance().getInstanceHandler().getItemUseCooldownRate(template));
		return template.getUseLimits().getDelayTime();
	}

	public void setLastMessageTime() {
		if ((System.currentTimeMillis() - lastMsgTime) / 1000 < SecurityConfig.FLOOD_DELAY)
			floodMsgCount++;
		else
			floodMsgCount = 0;
		lastMsgTime = System.currentTimeMillis();
	}

	public int floodMsgCount() {
		return floodMsgCount;
	}

	/**
	 * Set Player command Used
	 */
	public void setCommandUsed(boolean value) {
		this.isCommandUsed = value;
	}

	/**
	 * @return true if player has used command
	 */
	public boolean isCommandInUse() {
		return this.isCommandUsed;
	}

	public void setRebirthRevive(boolean result) {
		rebirthRevive = result;
	}

	public boolean canUseRebirthRevive() {
		return rebirthRevive;
	}

	/**
	 * Put up supplements to subtraction queue, so that when moving they would not
	 * decrease, need update as confirmation To update use updateSupplements()
	 */
	public void subtractSupplements(int count, int supplementId) {
		subtractedSupplementsCount = count;
		subtractedSupplementId = supplementId;
	}

	/**
	 * Update supplements in queue and clear the queue
	 */
	public void updateSupplements() {
		if (subtractedSupplementId == 0 || subtractedSupplementsCount == 0)
			return;
		this.getInventory().decreaseByItemId(subtractedSupplementId, subtractedSupplementsCount);
		subtractedSupplementsCount = 0;
		subtractedSupplementId = 0;
	}

	public int getPortAnimation() {
		return portAnimation;
	}

	public void setPortAnimation(int portAnimation) {
		this.portAnimation = portAnimation;
	}

	@Override
	public boolean isSkillDisabled(SkillTemplate template) {
		ChainCondition cond = template.getChainCondition();
		if (cond != null && cond.getSelfCount() > 0) {// exception for multicast
			int chainCount = this.getChainSkills().getChainCount(this, template, cond.getCategory());
			if (chainCount > 0 && chainCount < cond.getSelfCount()
					&& this.getChainSkills().chainSkillEnabled(cond.getCategory(), cond.getTime())) {
				return false;
			}
		}
		return super.isSkillDisabled(template);
	}

	/**
	 * @return the houses
	 */
	public List<House> getHouses() {
		if (houses == null) {
			List<House> found = HousingService.getInstance().searchPlayerHouses(this.getObjectId());
			if (found.size() > 0)
				houses = found;
			else
				return found;
		}
		return houses;
	}

	public void resetHouses() {
		if (houses != null) {
			houses.clear();
			houses = null;
		}
	}

	public House getActiveHouse() {
		for (House house : getHouses())
			if (house.getStatus() == HouseStatus.ACTIVE || house.getStatus() == HouseStatus.SELL_WAIT)
				return house;

		return null;
	}

	public int getHouseOwnerId() {
		House house = getActiveHouse();
		if (house != null)
			return house.getAddress().getId();

		return 0;
	}

	public HouseRegistry getHouseRegistry() {
		return houseRegistry;
	}

	public void setHouseRegistry(HouseRegistry houseRegistry) {
		this.houseRegistry = houseRegistry;
	}

	public byte getBuildingOwnerStates() {
		return buildingOwnerStates;
	}

	public boolean isBuildingInState(PlayerHouseOwnerFlags state) {
		return (buildingOwnerStates & state.getId()) != 0;
	}

	public void setBuildingOwnerState(byte state) {
		buildingOwnerStates |= state;
		House house = getActiveHouse();
		if (house != null) {
			house.fixBuildingStates();
		}
	}

	public void unsetBuildingOwnerState(byte state) {
		buildingOwnerStates &= ~state;
		House house = getActiveHouse();
		if (house != null) {
			house.fixBuildingStates();
		}
	}

	public float[] getBattleReturnCoords() {
		return this.battleReturnCoords;
	}

	public void setBattleReturnCoords(int mapId, float[] coords) {
		this.battleReturnMap = mapId;
		this.battleReturnCoords = coords;
	}

	public int getBattleReturnMap() {
		return battleReturnMap;
	}

	public boolean isInSprintMode() {
		return isInSprintMode;
	}

	public void setSprintMode(boolean isInSprintMode) {
		this.isInSprintMode = isInSprintMode;
	}

	public void setRideObservers(ActionObserver observer) {
		if (rideObservers == null)
			rideObservers = new ArrayList<ActionObserver>(3);

		rideObservers.add(observer);
	}

	public List<ActionObserver> getRideObservers() {
		return rideObservers;
	}

	public AbsoluteStatOwner getAbsoluteStats() {
		return absStatsHolder;
	}

	public boolean isNoob() {
		if (!PvpServerConfig.NOOBS_ENABLED)
			return false;
		if (this.getPlayerAccount().getPlayerAccountData(this.getObjectId()) == null)
			return true;
		if (this.getPlayerAccount().getPlayerAccountData(this.getObjectId()).getCreationDate() == null)
			return true;
		Timestamp creationDate = this.getPlayerAccount().getPlayerAccountData(this.getObjectId()).getCreationDate();
		Calendar expire = Calendar.getInstance();
		expire.setTime(creationDate);
		expire.add(Calendar.DAY_OF_YEAR, PvpServerConfig.NOOBS_STATUS_DURATION_DAYS);
		Calendar now = Calendar.getInstance();
		now.setTimeInMillis(System.currentTimeMillis());
		if (now.before(expire)) {
			return true;
		}
		return false;
	}
	
	  public boolean isNewPlayer() {
		    if (getPlayerAccount().getPlayerAccountData(getObjectId().intValue()) == null)
		      return true; 
		    if (getPlayerAccount().getPlayerAccountData(getObjectId().intValue()).getCreationDate() == null)
		      return true; 
		    Timestamp creationDate = getPlayerAccount().getPlayerAccountData(getObjectId().intValue()).getCreationDate();
		    Calendar expire = Calendar.getInstance();
		    expire.setTime(creationDate);
		    expire.add(12, CustomConfig.BAN_EVENT_FOR_NEW_PLAYERS_MINUTES);
		    Calendar now = Calendar.getInstance();
		    now.setTimeInMillis(System.currentTimeMillis());
		    if (now.before(expire)) {
		      return true;
		    }
		    return false;
	  }

	public Language getLanguage() {
		return language;
	}

	public void setLanguage(Language language) {
		this.language = language;
	}

	public AchievementsStateList getAchievementsStateList() {
		return achievementsStateList;
	}

	public void setAchievementsStateList(AchievementsStateList achievementsStateList) {
		this.achievementsStateList = achievementsStateList;
	}

	public WorldPosition getPrevPos() {
		if (getPosition() == null || !getPosition().isSpawned())
			return null;
		if (prevPos == null || prevPos.getMapId() != getPosition().getMapId()) {
			prevPos = new WorldPosition(getPosition().getMapId());
			prevPos.setXYZH(getPosition().getX(), getPosition().getY(), getPosition().getZ(),
					getPosition().getHeading());
		}
		return prevPos;
	}

	@Override
	public WorldPosition getPosition() {
		return playerCommonData.getPosition();
	}

	public InstanceHandler getInstanceHandler() {
		return getPosition().getWorldMapInstance().getInstanceHandler();
	}

	@Override
	public void setPosition(WorldPosition position) {
		playerCommonData.setPosition(position);
	}

	public int getRobotId() {
		return robotId;
	}

	public void setRobotId(int robotId) {
		this.robotId = robotId;
	}

	public boolean isInRobotMode() {
		return this.robotId != 0;
	}

	@Override
	public boolean canPerformMove() {
		// player cannot move is transformed
		if (this.getTransformModel().getBanMovement() == 1)
			return false;

		return super.canPerformMove();
	}

	/**
	 * @return
	 */
	public boolean isMagicalClass() {
		switch (this.getPlayerClass()) {
		case MAGE:
		case ARTIST:
		case PRIEST:
		case BARD:
		case CLERIC:
		case SORCERER:
		case SPIRIT_MASTER:
			return true;

		}
		return false;
	}

	public int getMmr() {
		if (isInAlliance2())
			return getPlayerAlliance2().getMmr();
		if (isInGroup2())
			return getPlayerGroup2().getMmr();
		else
			return 0;
	}

	public RideInfo getRide() {
		return ride;
	}

	public void setRide(RideInfo ride) {
		this.ride = ride;
	}

	public InRoll getInRoll() {
		return inRoll;
	}

	public void setInRoll(InRoll inRoll) {
		this.inRoll = inRoll;
	}

	public WindstreamPath getWindstreamPath() {
		return windstreamPath;
	}

	public void setWindstreamPath(WindstreamPath windstreamPath) {
		this.windstreamPath = windstreamPath;
	}

	public Map<String, EquipmentSet> getEquipmentSets() {
		return equipmentSets;
	}

	public void deleteEquiomentSet(String name) {
		if (equipmentSets.containsKey(name)) {
			equipmentSets.remove(name);
		}
	}

	public void addEquiomentSet(String name, EquipmentSet set) {
		if (!equipmentSets.containsKey(name)) {
			equipmentSets.put(name, set);
		}
	}

	public boolean isBandit() {
		return isBandit;
	}

	public void setBandit(boolean value) {
		this.isBandit = value;
	}

	public EventRating getEventRating() {
		return playerEventRating;
	}

	public void setEventRating(EventRating value) {
		this.playerEventRating = value;
	}

	public AccessLevelType getAccessLevelType() {
		return accessLevelType;
	}

	public boolean isSpecialZone(String name) {
		return isInsideZoneClassName(name);
	}

	public boolean isPremium() {
		return this.getPlayerAccount().isPremium();
	}

	public EventSettings getEventSettings() {
		return eventSettings;
	}

	public Map<String, CommandCooldown> getCommandColldowns() {
		return commandColldowns;
	}

	public void createNewCommandCooldown(String commandName, long cooldownSecond, long startTime) {
		this.commandColldowns.put(commandName, new CommandCooldown(this, commandName, cooldownSecond, startTime));
	}

	public void removeCommandCooldown(String commandName) {
		this.commandColldowns.remove(commandName);
	}

	public CommandCooldown getCommandCooldown(String commandName) {
		return this.commandColldowns.get(commandName);
	}

	public boolean isOnFastTrack() {
		return isOnFastTrack;
	}

	public void setOnFastTrack(boolean isOnFastTrack) {
		this.isOnFastTrack = isOnFastTrack;
	}

	public Map<Integer, EventPortalCooldown> getEventPortalCooldown() {
		return eventPortalCooldown;
	}

	public void setNewEventPortalCooldown(int eventId, EventPortalCooldown epc) {
		this.eventPortalCooldown.put(eventId, epc);
	}

	public Map<Integer, AccountEventCooldown> getAccountEventCooldown() {
		return accountEventCooldown;
	}

	public void setNewAccountEventCooldown(int eventId, AccountEventCooldown aec) {
		this.accountEventCooldown.put(eventId, aec);
	}

	public AnticheatSettings getAnticheatSettings() {
		return anticheatSettings;
	}
	
	public boolean isStumbleBug() {
		return stumbleBug;
	}

	/**
	 * @param stumbleBug the stumbleBug to set
	 */
	public void setStumbleBug(boolean stumbleBug) {
		this.stumbleBug = stumbleBug;
	}
}
