package de.paulh.zoommod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ZoomHandlerTest {
    @Test
    void fourTimesZoomMagnifiesExactlyFourTimes() {
        for (double fov : new double[]{70.0, 110.0}) {
            double zoomed = ZoomHandler.magnifyFov(fov, 4.0);
            assertEquals(4.0, halfWidth(fov) / halfWidth(zoomed), 1.0e-9);
        }
    }

    /** Half the width of the visible area at distance 1. */
    private static double halfWidth(double fov) {
        return Math.tan(Math.toRadians(fov) / 2.0);
    }
}
