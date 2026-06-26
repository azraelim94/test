package org.lightning.digital.game.engines.achievements.templates;

import java.util.Collection;

import org.lightning.digital.game.engines.achievements.handler.GeneralAchievementHandler;
import org.lightning.digital.game.engines.achievements.handler.models.AchievementItem;
import org.lightning.digital.game.engines.achievements.models.AchievementEnv;
import org.lightning.digital.game.engines.achievements.models.AchievementState;
import org.lightning.digital.game.engines.achievements.models.AchievementStatus;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemId;
import org.lightning.digital.game.model.items.storage.Storage;

import javolution.util.FastMap;

/**
 *
 * @author Source
 */
public class Collect extends GeneralAchievementHandler {

	private final FastMap<Integer, AchievementItem> items;
	private final boolean isAll;

	public Collect(int achievementId, FastMap<Integer, AchievementItem> items, boolean isAll) {
		super(achievementId);
		this.items = items;
		this.isAll = isAll;
	}

	@Override
	public void register() {
		for (AchievementItem item : items.values()) {
			ae.registerGetingItem(item.getId(), achievementId);
		}
	}

	@Override
	public boolean onGetItemEvent(AchievementEnv env, int itemId) {
		Player player = env.getPlayer();
		AchievementState as = player.getAchievementsStateList().getAchievementState(achievementId);
		if (as == null || as.getStatus() != AchievementStatus.START) {
			return false;
		}

		if (items.containsKey(itemId)) {
			Storage storage = player.getInventory();
			long count = itemId == ItemId.KINAH.value() ? storage.getKinah() : storage.getItemCountByItemId(itemId);
			if (isAll) {
				for (AchievementItem item : items.values()) {
					if (count < item.getCount()) {
						return false;
					}
				}
			}
			else {
				if (count < items.get(itemId).getCount()) {
					return false;
				}
			}
		}

		as.setStatus(AchievementStatus.REWARD);
		updateAchievementStatus(env);
		return true;
	}

	@Override
	public Collection<AchievementItem> getItems() {
		return items.values();
	}

}
