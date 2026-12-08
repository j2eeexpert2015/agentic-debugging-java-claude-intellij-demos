package org.learningfromexperience.backoffice.membership;

import org.learningfromexperience.backoffice.web.NotFoundException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/** The points each member collected this year, one entry per purchase. */
@Component
public class PointsLedger {

    private final Map<String, List<Integer>> entries = Map.of(
            "M-1001", List.of(400, 350, 250),
            "M-1002", List.of(600, 150),
            "M-1003", List.of(120, 80));

    public int totalPoints(String memberId) {
        List<Integer> points = entries.get(memberId);
        if (points == null) {
            throw new NotFoundException("Unknown member " + memberId);
        }
        return points.stream().mapToInt(Integer::intValue).sum();
    }
}
