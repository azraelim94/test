package org.lightning.digital.game.database.mysql;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.lightning.digital.game.database.dao.AccountVarsDAO;

import com.aionemu.commons.database.DB;
import com.aionemu.commons.database.IUStH;
import com.aionemu.commons.database.ParamReadStH;

/**
 * @author ViAl
 * 
 */
public class AccountVarsMySQL extends AccountVarsDAO {

	@Override
	public Map<String, Object> load(final int accountId) {
		final Map<String, Object> map = new HashMap<>();
		DB.select("SELECT param,value FROM account_vars WHERE account_id=?", new ParamReadStH() {

			@Override
			public void handleRead(ResultSet rset) throws SQLException {
				while (rset.next()) {
					String key = rset.getString("param");
					String value = rset.getString("value");
					map.put(key, value);
				}
			}

			@Override
			public void setParams(PreparedStatement st) throws SQLException {
				st.setInt(1, accountId);
			}
		});

		return map;
	}

	@Override
	public boolean set(final int accountId, final String key, final Object value) {
		boolean result = DB.insertUpdate(
			"REPLACE INTO account_vars (`account_id`, `param`, `value`, `time`) VALUES (?,?,?,NOW())", new IUStH() {

				@Override
				public void handleInsertUpdate(PreparedStatement stmt) throws SQLException {
					stmt.setInt(1, accountId);
					stmt.setString(2, key);
					stmt.setString(3, value.toString());
					stmt.execute();
				}
			});

		return result;
	}

	@Override
	public boolean remove(final int accountId, final String key) {
		boolean result = DB.insertUpdate("DELETE FROM account_vars WHERE account_id=? AND param=?", new IUStH() {

			@Override
			public void handleInsertUpdate(PreparedStatement stmt) throws SQLException {
				stmt.setInt(1, accountId);
				stmt.setString(2, key);
				stmt.execute();
			}
		});

		return result;
	}
}
