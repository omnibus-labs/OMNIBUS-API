package umonaz.omnibus.users.projection;
import umonaz.omnibus.users.rdb.entity.QUsers;

public class QUsersAlias {

    public static QUsers qUser = new QUsers("user");
    public static QUsers qRelationUser = new QUsers("relationUser");
    
}
