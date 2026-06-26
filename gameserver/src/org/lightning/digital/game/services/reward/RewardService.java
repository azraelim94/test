package org.lightning.digital.game.services.reward;

import java.util.ArrayList;
import java.util.List;

import org.lightning.digital.game.database.MySQLDataBaseLoader;
import org.lightning.digital.game.database.dao.RewardServiceDAO;
import org.lightning.digital.game.dataholders.DataManager;
import org.lightning.digital.game.model.gameobjects.LetterType;
import org.lightning.digital.game.model.gameobjects.player.Player;
import org.lightning.digital.game.model.items.ItemId;
import org.lightning.digital.game.model.templates.rewards.RewardEntryItem;
import org.lightning.digital.game.services.mail.SystemMailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 
 * @author KID
 * 
 */
public class RewardService {

	private static RewardService controller = new RewardService();
	private static final Logger log = LoggerFactory.getLogger(RewardService.class);
	private RewardServiceDAO dao;

	public static RewardService getInstance() {
		return controller;
	}

	public RewardService() {
		dao = MySQLDataBaseLoader.get(RewardServiceDAO.class);
	}

	public void verify(Player player) {
		List<RewardEntryItem> list = dao.getAvailable(player.getObjectId());
		if (list.size() == 0 || player.getMailbox() == null)
			return;

		List<Integer> rewarded = new ArrayList<>();

		for (RewardEntryItem item : list) {
			if (DataManager.ITEM_DATA.getItemTemplate(item.id) == null) {
				log.warn("[RewardController]["+item.unique+"] null template for item " + item.id + " on player " + player.getObjectId() + ".");
				continue;
			}

			try {
				int itemId, kinahCount, itemCount;
				if (item.id == ItemId.KINAH.value()) {
					itemId = 0;
					itemCount = 0;
					kinahCount = (int) item.count;
				}
				else {
					itemId = item.id;
					itemCount = (int) item.count;
					kinahCount = 0;
				}

				if (SystemMailService.getInstance().sendMail("$$CASH_ITEM_MAIL", player.getName(), item.id + ", " + item.count,
					"0, " + (System.currentTimeMillis() / 1000) + ",", itemId, itemCount, kinahCount, LetterType.BLACKCLOUD) == -1) {
					continue;
				}

				log.info("[RewardController][" + item.unique + "] player " + player.getName() + " has received (" + item.count + ")" + item.id
					+ ".");
				rewarded.add(item.unique);
			}
			catch (Exception e) {
				log.error(
					"[RewardController][" + item.unique + "] failed to add item (" + item.count + ")" + item.id + " to " + player.getObjectId(), e);
				continue;
			}
		}

		if (rewarded.size() > 0) {
			dao.uncheckAvailable(rewarded);
		}
	}
}
