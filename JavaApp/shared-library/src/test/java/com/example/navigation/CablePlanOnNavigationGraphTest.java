package com.example.navigation;

import com.example.navigation.cable.CablePlan;
import com.example.navigation.cable.CablePlanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * USEI14 (#381), AC1: the cable plan on the navigation graph built by USEI11, using the small mall of
 * {@link NavFixture} (this test is in this package because the fixture is package-private).
 *
 * <p>Part 1 is the path V1-V2-V3-V4-V5-V6 (lengths 2, 3, 1.5, 4, 5), part 2 is V7-V8 (1) and part 3 is V9.</p>
 */
class CablePlanOnNavigationGraphTest {

    private static final double DELTA = 1e-9;

    @Test
    @DisplayName("AC1 AC3 Given the original graph of USEI11, when planned, then one tree per part, numbered like USEI11")
    void givenOriginalGraph_whenPlanned_thenOneTreePerPartLikeUsei11() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        CablePlan plan = CablePlanner.plan(nav.originalGraph());

        assertEquals(nav.components().size(), plan.numberOfParts());
        for (int i = 0; i < plan.numberOfParts(); i++) {
            assertEquals(nav.components().get(i).vertices(), plan.parts().get(i).vertices().size(),
                    "part " + (i + 1));
        }
        assertEquals(List.of(3, 1, 2, 5, 6),
                plan.parts().get(0).segments().stream().map(NavEdge::edgeId).toList(),
                "shortest first: 3-4 (1.5), 1-2 (2), 2-3 (3), 4-5 (4), 5-6 (5)");
        assertEquals(15.5, plan.parts().get(0).lengthM(), DELTA);
        assertEquals(1.0, plan.parts().get(1).lengthM(), DELTA);
        assertEquals(0.0, plan.parts().get(2).lengthM(), DELTA);
        assertEquals(16.5, plan.totalLengthM(), DELTA);
    }

    @Test
    @DisplayName("AC1 Given the reference graph of USEI11, when planned, then one part")
    void givenReferenceGraph_whenPlanned_thenOnePart() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        CablePlan plan = CablePlanner.plan(nav.referenceGraph());

        assertEquals(1, plan.numberOfParts());
        assertEquals(nav.referenceGraph().numVertices() - 1, plan.segments().size());
        assertEquals(15.5, plan.totalLengthM(), DELTA);
    }
}
