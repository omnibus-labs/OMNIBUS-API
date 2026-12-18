package umonaz.omnibus.usercode.port.out;

import java.util.List;

public interface UserCodeLoader {

    public List<Integer> loadAssignedSuffixes(final String prefix);
}
