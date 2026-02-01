package umonaz.omnibus.users.projection;
import umonaz.omnibus.users.domain.model.entity.QUsers;

public class QUsersAlias {

    public static QUsers qUser = new QUsers("user");
    public static QUsers qRelationUser = new QUsers("relationUser");
    
}
