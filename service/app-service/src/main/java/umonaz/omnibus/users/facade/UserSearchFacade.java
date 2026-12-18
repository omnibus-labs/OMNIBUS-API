package umonaz.omnibus.users.facade;

import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import umonaz.omnibus.users.domain.projection.UserSearchResult;
import umonaz.omnibus.users.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserSearchFacade {

    private static final int SEARCH_LIMIT = 20;

    private static final Pattern PHONE_NUMBER = Pattern.compile("^0\\d{8,10}$");

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<UserSearchResult> search(final UUID viewerUserId, final String keyword) {
        final String normalized = keyword.trim();

        return userRepository
                .searchUsers(
                        viewerUserId,
                        toLikePattern(normalized),
                        toPhoneNumberOrNull(normalized),
                        PageRequest.of(0, SEARCH_LIMIT))
                .stream()
                .map(UserSearchResult::of)
                .toList();
    }

    static String toLikePattern(final String keyword) {
        final String escaped =
                keyword.toLowerCase().replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }

    static String toPhoneNumberOrNull(final String keyword) {
        final String digits = keyword.replaceAll("[\\s-]", "");
        return PHONE_NUMBER.matcher(digits).matches() ? digits : null;
    }
}
