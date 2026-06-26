/*
 * This file is part of Lightning Digital <lightning-digital.ru>.
 *
 *  Lightning Digital is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Lightning Digital is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with Lightning Digital.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.lightning.digital.login.configs.database;

import com.lightning.digital.sdk.configurator.annotations.Property;
import com.lightning.digital.sdk.configurator.transformer.StringT;

/**
 * @author WeRn
 */
public class AccountMySQLConfig {

	@Property(key = "account.for.name", defaultValue = "SELECT * FROM `login_account_data` WHERE name=?;", propertyTransformer = StringT.class)
	public static String ACCOUNT_FOR_NAME;

	@Property(key = "account.for.id", defaultValue = "SELECT * FROM `login_account_data` WHERE id=?;", propertyTransformer = StringT.class)
	public static String ACCOUNT_FOR_ID;
}
