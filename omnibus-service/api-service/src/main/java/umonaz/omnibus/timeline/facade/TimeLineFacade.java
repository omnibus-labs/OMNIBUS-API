package umonaz.omnibus.timeline.facade;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import umonaz.omnibus.timeline.TimeLineService;
import umonaz.omnibus.timeline.rdb.command.TimeLineCommand;
import umonaz.omnibus.timeline.rdb.command.TimeLineFavoriteCommand;
import umonaz.omnibus.timeline.rdb.command.TimeLineOrderCommand;
import umonaz.omnibus.timeline.rdb.entity.TimeLine;
import umonaz.omnibus.users.domain.model.entity.Users;

@Component
@RequiredArgsConstructor
public class TimeLineFacade {

    private final TimeLineService timeLineService;

    public TimeLine createTimeLine(final Users user, final TimeLineCommand timeLineCommand) {
        return timeLineService.createTimeLine(user, timeLineCommand);
    }

    public List<TimeLine> findTimeLines(final UUID userId) {
        return timeLineService.findTimeLines(userId);
    }

    public List<TimeLine> findTImeLinesOrderSorted(final UUID userId) {
        return timeLineService.findTimeLinesOrderSorted(userId);
    }

    public TimeLine findTimeLine(final UUID userId, final String id) {
        return timeLineService.findTimeLine(userId, id);
    }

    public List<TimeLine> findFavoriteTimeLine(final UUID userId) {
        return timeLineService.findFavoriteTimeLine(userId);
    }

    public boolean existTimeLines(final UUID userId, final Collection<UUID> timeLineIds) {
        return timeLineService.existTimeLines(userId, timeLineIds);
    }

    public boolean existFavoriteTimeLines(final UUID userId, final Collection<UUID> timeLineIds) {
        return timeLineService.existFavoriteTimeLines(userId, timeLineIds);
    }

    public TimeLine createTimeLine(final Users user, final TimeLine timeLine) {
        return timeLineService.createTimeLine(user, timeLine);
    }

    public List<TimeLine> updateTimeLines(final UUID userId, final TimeLineOrderCommand timeLineOrderCommand) {
        return timeLineService.updateTimeLines(userId, timeLineOrderCommand);
    }

    public List<TimeLine> updateTimeLines(final UUID userId, final TimeLineFavoriteCommand timeLineFavoriteCommand) {
        return timeLineService.updateTimeLines(userId, timeLineFavoriteCommand.toTimeLineOrderCommand());
    }

    public TimeLine updateTimeLine(final UUID userId, final String id, final TimeLineCommand timeLineCommand) {
        return timeLineService.updateTimeLine(userId, id, timeLineCommand);
    }

    public TimeLine patchTimeLine(final UUID userId, final String id, final TimeLineCommand timeLineCommand) {
        return timeLineService.patchTimeLine(userId, id, timeLineCommand);
    }

    public void deleteTimeLine(final UUID userId, final String id) {
        timeLineService.deleteTimeLine(userId, id);
    }
}
