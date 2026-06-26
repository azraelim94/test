package org.lightning.digital.game.services.custom;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.lightning.digital.game.configs.main.CustomConfig;
import org.lightning.digital.game.configs.main.PremiumConfig;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.dataholders.OnlineBonusData;
import org.lightning.digital.game.managers.ThreadPoolManager;
import org.lightning.digital.game.model.OnlineReward;
import org.lightning.digital.game.model.gameobjects.LetterType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.money.MoneyController;
import org.lightning.digital.game.model.templates.onlinebonus.Bonus;
import org.lightning.digital.game.model.templates.onlinebonus.RewardItem;
import org.lightning.digital.game.services.item.ItemService;
import org.lightning.digital.game.services.mail.SystemMailService;
import org.lightning.digital.game.services.points.AbyssPointsService;
import org.lightning.digital.game.services.points.GloryPointsService;
import org.lightning.digital.game.tasks.OnlineRewardsUpdateTask;
import org.lightning.digital.game.tasks.OnlineUpdateTask;
import org.lightning.digital.game.utils.PacketSendUtility;
import org.lightning.digital.game.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aionemu.commons.utils.Rnd;


/**
 * 
 * @author WeRn
 *
 */
public class OnlineBonusService {
	
	private static final Logger log = LoggerFactory.getLogger(OnlineBonusService.class);
	private static final String SENDER = "Bonus Service";
	private static final String TITLE = "Reward";
	private static final String MESSAGE = "Thanks for staying on our server!";
	private static final String ONLINE_VAR = "online";
	private static final String TOTAL_ONLINE_VAR = "account_online";
	private static final int MAXIMUM_ONLINE = OnlineBonusData.MAXIMUM_ONLINE;
	/**
	 * playerObjId, onlineReward
	 */
	private Map<Integer, OnlineReward> rewards;
	
	private OnlineBonusService() {
		if(CustomConfig.ONLINE_BONUSES_ENABLED) {
			log.info("OnlineBonusService enabled.");
			this.rewards = new ConcurrentHashMap<>();
			ThreadPoolManager.getInstance().scheduleAtFixedRate(new OnlineRewardsUpdateTask(), 60 * 1000, 60 * 1000);
			ThreadPoolManager.getInstance().scheduleAtFixedRate(new OnlineUpdateTask(), 60 * 1000, 60 * 1000);
		}
		else {
			log.info("OnlineBonusService disabled.");
		}
	}
	
	public Map<Integer, OnlineReward> getRewards( ){
		return rewards;
	}
	
	public void onLogout(Player player) {
		if(CustomConfig.ONLINE_BONUSES_ENABLED) {
			int playerOnline = getOnlineTime(player);
			saveOnlineTime(player, playerOnline);
			int totalPlayerOnline = getTotalOnlineTime(player);
			saveTotalOnlineTime(player, totalPlayerOnline);
			this.rewards.remove(player.getObjectId());
		}
	}
	
	private int getOnlineTime(Player player) {
		return player.getAccountVarInt(ONLINE_VAR);
	}
	
	private void setOnlineTime(Player player, int onlineTime) {
		player.setAccountVar(ONLINE_VAR, onlineTime, false);
	}
	
	private void saveOnlineTime(Player player, int onlineTime) {
		player.setAccountVar(ONLINE_VAR, onlineTime, true);
	}
	
	private int getTotalOnlineTime(Player player) {
		return player.getAccountVarInt(TOTAL_ONLINE_VAR);
	}
	
	private void setTotalOnlineTime(Player player, int onlineTime) {
		player.setAccountVar(TOTAL_ONLINE_VAR, onlineTime, false);
	}
	
	private void saveTotalOnlineTime(Player player, int onlineTime) {
		player.setAccountVar(TOTAL_ONLINE_VAR, onlineTime, true);
	}
	
	public void checkPlayer(Player player) {
		updateOnlineTime(player);
		int playerOnline = getOnlineTime(player);
		if(canReward(player, playerOnline)) {
			reward(player, playerOnline);
			resetTwinkTime(player);
		}
		if(playerOnline > MAXIMUM_ONLINE)
			setOnlineTime(player, 1);
	}
	
	private void updateOnlineTime(Player player) {
		int playerOnline = getOnlineTime(player);
		int newOnlineTime = playerOnline + 1;
		setOnlineTime(player, newOnlineTime);
		int playerTotalOnline = getTotalOnlineTime(player);
		int newTotalOnlineTime = playerTotalOnline + 1;
		setTotalOnlineTime(player, newTotalOnlineTime);
	}
	
	private boolean canReward(Player player, int playerOnline) {
		if(DataManager.ONLINE_BONUS_DATA.getBonusForTime(playerOnline) == null)
			return false;
		return true;
	}
	
	public int premiumRate(int count, float rate) {
		return Math.round(count * rate);
	}
	
	public void reward(Player player, int playerOnline) {
		Bonus bonus = DataManager.ONLINE_BONUS_DATA.getBonusForTime(playerOnline);
		int rewardLetters[];
		TranslationService.getInstance().sendTranslationMessage(player, 100041);
		float rate = PremiumConfig.PREMIUM_ONLINE_BONUS_RATE;
		
		if(bonus.isInventoryBonus()) {
			if(bonus.isRandomReward() && bonus.getRewardItems() != null) {
				int randomIndex = Rnd.get(0, bonus.getRewardItems().size()-1);
				RewardItem rewardItem = bonus.getRewardItems().get(randomIndex);
				ItemService.addItem(player, rewardItem.getItemId(), player.isPremium() ? premiumRate(rewardItem.getCount(), rate) : rewardItem.getCount());
			}
			else {
				for(int i = 0; i < bonus.getRewardItems().size(); i++) {
					RewardItem rewardItem = bonus.getRewardItems().get(i);
					ItemService.addItem(player, rewardItem.getItemId(), player.isPremium() ? premiumRate(rewardItem.getCount(), rate) : rewardItem.getCount());
				}
			}
			if(bonus.getToll() > 0) {
				MoneyController.increaseMoney(player, player.isPremium() ? premiumRate(bonus.getToll(), rate) : bonus.getToll());
			}
			
			if (bonus.getAp() > 0) {
				AbyssPointsService.getInstance().increase(player, player.isPremium() ? premiumRate(bonus.getAp(), rate) : bonus.getAp());
			}
			
			if (bonus.getGp() > 0) {
				GloryPointsService.getInstance().increase(player, player.isPremium() ? premiumRate(bonus.getGp(), rate) : bonus.getGp());
			}
				
			if(bonus.isResetTime())
				setOnlineTime(player, 0);
			return;
		}
		if(bonus.isRandomReward() && bonus.getRewardItems() != null) {
			rewardLetters = new int[1];
			int randomIndex = Rnd.get(0, bonus.getRewardItems().size()-1);
			RewardItem rewardItem = bonus.getRewardItems().get(randomIndex);
			rewardLetters[0] = SystemMailService.getInstance().sendMail(SENDER, player.getName(), TITLE, MESSAGE, rewardItem.getItemId(), player.isPremium() ? Math.round(rewardItem.getCount() * rate) : rewardItem.getCount(), player.isPremium() ? Math.round(bonus.getKinah() * rate) : bonus.getKinah(), LetterType.EXPRESS);
		}
		else {
			rewardLetters = new int[bonus.getRewardItems().size()];
			for(int i = 0; i < bonus.getRewardItems().size(); i++) {
				RewardItem rewardItem = bonus.getRewardItems().get(i);
				if(i == 0)
					rewardLetters[i] = SystemMailService.getInstance().sendMail(SENDER, player.getName(), TITLE, MESSAGE, rewardItem.getItemId(), player.isPremium() ? Math.round(rewardItem.getCount() * rate) : rewardItem.getCount(), player.isPremium() ? Math.round(bonus.getKinah() * rate) : bonus.getKinah(), LetterType.EXPRESS);
				else
					rewardLetters[i] = SystemMailService.getInstance().sendMail(SENDER, player.getName(), TITLE, MESSAGE, rewardItem.getItemId(), player.isPremium() ? Math.round(rewardItem.getCount() * rate) : rewardItem.getCount(), 0, LetterType.EXPRESS);
			}
		}
		
		OnlineReward bonusEntry = new OnlineReward(player, 
				player.isPremium() ? Math.round(bonus.getToll() * rate) : bonus.getToll(),
				player.isPremium() ? Math.round(bonus.getAp() * rate) : bonus.getAp(),
				player.isPremium() ? Math.round(bonus.getGp() * rate) : bonus.getGp(), rewardLetters);
		rewards.put(player.getObjectId(), bonusEntry);
		if(bonus.isResetTime())
			setOnlineTime(player, 0);
	}
	
	private void resetTwinkTime(Player player) {
		try {
			String hwid = player.getClientConnection().getHddSerial();
			String ip = player.getClientConnection().getIP();
			String mac = player.getClientConnection().getMacAddress();
			
			if(hwid == null || hwid.isEmpty() || ip == null || ip.isEmpty() || mac == null || mac.isEmpty())
				return;
			
			for(Player p : World.getInstance().getAllPlayers()) {
				if(p.getObjectId() == player.getObjectId())
					continue;
				
				if(hwid.equals(p.getClientConnection().getHddSerial()) && ip.equals(p.getClientConnection().getIP()) && mac.equals(p.getClientConnection().getMacAddress())) {
					if(getOnlineTime(player) > getOnlineTime(p)) {
						setOnlineTime(p, 0);
						String msg = ColoredMessagesService.getColoredText("Время нахождения в онлайне обнулено т.к. в игре находится с твинк с большим временем в сети: "+player.getName(), 1, 0, 0);
						PacketSendUtility.sendMessage(p, msg);
					}
					else {
						setOnlineTime(player, 0);
						String msg = ColoredMessagesService.getColoredText("Время нахождения в онлайне обнулено т.к. в игре находится с твинк с большим временем в сети: "+p.getName(), 1, 0, 0);
						PacketSendUtility.sendMessage(player, msg);
					}
				}
					
			};
		}
		catch(Exception e) {
			log.error("Error in OnlineBonusService.resetTwinkTime", e);
		}
	}
	
	public void updateRewardStatus(Player player, int letterId) {
		if(rewards.containsKey(player.getObjectId())) {
			OnlineReward reward = rewards.get(player.getObjectId());
			boolean isRewardMatches = false;
			for(int rewardLetterId : reward.getLetterIds()) {
				if(rewardLetterId == letterId) {
					isRewardMatches = true;
					break;
				}
			}
			if(isRewardMatches)
				reward.setRewarded(true);;
		}
	}
	
    public static OnlineBonusService getInstance() {
        return SingletonHolder.instance;
    }
    
    private static final class SingletonHolder {
        protected static final OnlineBonusService instance = new OnlineBonusService();
    }
}
