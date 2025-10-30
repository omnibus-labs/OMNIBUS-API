package com.omnibus.infrastructure.repository.alias;

import com.omnibus.domain.users.QUsers;

public class QUsersAlias {

    public static QUsers qUser = new QUsers("user");
    public static QUsers qRelationUser = new QUsers("relationUser");
    
}
