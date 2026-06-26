package org.lightning.digital.game.engines.achievements.templates;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementItem;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
public class Craft extends GeneralAchievementHandler {

	private final FastMap<Integer, AchievementItem> items;

	public Craft(int achievementId, FastMap<Integer, AchievementItem> items) {
		super(achievementId);
		this.items = items;
	}

	@Override
	public void register() {
		for (AchievementItem item : items.values()) {
			ae.registerCraftItem(item.getId(), achievementId);
		}
	}

	@Override
	public boolean onCraftItemEvent(AchievementEnv env, int itemId, int count) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as != null && as.getStatus() == AchievementStatus.START) {
			if (items.containsKey(itemId)) {
				AchievementItem item = items.get(itemId);
				int value = as.getAchievementVarById(item.getVar());

				if (value + count > item.getCount()) {
					count = (int) item.getCount() - value;
				}

				if (value >= 0 && value < (item.getCount() - count)) {
					changeStep(env, item.getVar(), value, value + count, false);
					return true;
				}
				else if (value >= (item.getCount() - count)) {
					as.setAchievementVarById(item.getVar(), value + count);

					//chk all items
					int completeVars = 0;
					for (AchievementItem craftItem : items.values()) {
						value = as.getAchievementVarById(craftItem.getVar());
						if (value >= craftItem.getCount())
							completeVars++;
					}
					if (completeVars == items.size()) {
						as.setStatus(AchievementStatus.REWARD);
						updateAchievementStatus(env);
					}

					return true;
				}
			}
		}
		return false;
	}

}
