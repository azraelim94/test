/*
 *   Lightning Digital - Login Server Aion - core Aion emulator emu.
 *   Copyright (C) 2018-2019  Lightning Digital <lightning-digital.ru>
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.lightning.digital.login.configs;

import java.io.IOException;

import com.lightning.digital.login.configs.database.AccountMySQLConfig;
import com.lightning.digital.sdk.config.CommonsConfig;
import com.lightning.digital.sdk.config.DatabaseConfig;
import com.lightning.digital.sdk.configurator.loader.ConfigLoader;
import com.lightning.digital.sdk.configurator.utils.PropertiesUtils;

/**
 * @author WeRn
 *
 */
public class LoginServerConfigLoader extends ConfigLoader {
	
    private static LoginServerConfigLoader instance = new LoginServerConfigLoader();

    public static LoginServerConfigLoader getInstance() {
    	return instance;
    }

    protected void init() {
    	loadDataBase();
		try {

			
			String path = "./config";
			this.addConfig("admin.properties", PropertiesUtils.loadAllFromDirectory(path), CommonsConfig.class);
			this.addConfig("database.properties", PropertiesUtils.loadAllFromDirectory(path), DatabaseConfig.class);
			this.addConfig("network.properties", PropertiesUtils.loadAllFromDirectory(path), NetworkConfig.class);
		} 
		catch (IOException e) {
		    throw new Error("Error loading configurations server.");
		}	
    }
    
    private void loadDataBase() {
		try {
			String path = "./config/database";
			this.addConfig("account.properties", PropertiesUtils.loadAllFromDirectory(path), AccountMySQLConfig.class);
		} 
		catch (IOException e) {
		    throw new Error("Error loading configurations server.");
		}
    }
}
