/*
 *   Lightning Digital - Aion Game Server.
 *   Copyright (C) 2017 - 2019 Lightning Digital <lightning-digital.ru>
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
package com.lightning.digital.login.database;

import com.lightning.digital.login.database.dao.AccountBalanceDAO;
import com.lightning.digital.login.database.dao.AccountDAO;
import com.lightning.digital.login.database.dao.AccountPrivilegesDAO;
import com.lightning.digital.login.database.dao.AccountTimeDAO;
import com.lightning.digital.login.database.dao.AccountsLogDAO;
import com.lightning.digital.login.database.dao.BannedAccountDAO;
import com.lightning.digital.login.database.dao.BannedHddDAO;
import com.lightning.digital.login.database.dao.BannedIpDAO;
import com.lightning.digital.login.database.dao.BannedMacDAO;
import com.lightning.digital.login.database.dao.GameServersDAO;
import com.lightning.digital.login.database.mysql.AccountBalanceMySQL;
import com.lightning.digital.login.database.mysql.AccountMySQL;
import com.lightning.digital.login.database.mysql.AccountPrivilegesMySQL;
import com.lightning.digital.login.database.mysql.AccountTimeMySQL;
import com.lightning.digital.login.database.mysql.AccountsLogMySQL;
import com.lightning.digital.login.database.mysql.BannedAccountMySQL;
import com.lightning.digital.login.database.mysql.BannedHddMySQL;
import com.lightning.digital.login.database.mysql.BannedIpMySQL;
import com.lightning.digital.login.database.mysql.BannedMacMySQL;
import com.lightning.digital.login.database.mysql.GameServersMySQL;
import com.lightning.digital.sdk.database.DatabaseContainer;
import com.lightning.digital.sdk.models.DataBaseType;

/**
 * @author WeRn
 *
 */
public class DatabaseLoader extends DatabaseContainer {
    
    private static DatabaseLoader instance = new DatabaseLoader(DataBaseType.MYSQL);
    
    public static DatabaseLoader getInstance() {
	return instance;
    }

    public DatabaseLoader(DataBaseType dbType) {
        switch (dbType){
            case MYSQL:
                loadMysql();
                break;
            default:
        	throw new Error("Database type " + dbType.toString() + " not supported.");
        }
    }

    public static <T> T get(Class<T> clazz){
        T index = instance.resolve(clazz);
        if(index == null)
            throw new Error("No any instance of database class assotiated with " + clazz.getName().toString() + " class");
        return index;
    }

    private void loadMysql(){
        try {
        	bind(AccountPrivilegesDAO.class).to(AccountPrivilegesMySQL.class);
            bind(AccountDAO.class).to(AccountMySQL.class);
            bind(AccountsLogDAO.class).to(AccountsLogMySQL.class);
            bind(AccountTimeDAO.class).to(AccountTimeMySQL.class);
            bind(BannedAccountDAO.class).to(BannedAccountMySQL.class);
            bind(BannedHddDAO.class).to(BannedHddMySQL.class);
            bind(BannedIpDAO.class).to(BannedIpMySQL.class);
            bind(BannedMacDAO.class).to(BannedMacMySQL.class);
            bind(GameServersDAO.class).to(GameServersMySQL.class);
            bind(AccountBalanceDAO.class).to(AccountBalanceMySQL.class);	
        } 
        catch (Exception e) {
            throw new Error(e);
        }
    }
}
