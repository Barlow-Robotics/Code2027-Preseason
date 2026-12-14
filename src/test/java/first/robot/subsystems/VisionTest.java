package first.robot.subsystems;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import first.robot.LimelightHelpers.PoseEstimate;

class VisionTest {
    private PoseEstimate measurement() {
        var estimate = new PoseEstimate();
        estimate.pose = new Pose2d(2, 3, Rotation2d.fromDegrees(45));
        estimate.timestampSeconds = 9.95;
        estimate.latency = 30;
        estimate.tagCount = 1;
        return estimate;
    }

    @Test void acceptsFreshSingleTagPoseIncludingFieldOrigin() {
        var estimate = measurement();
        assertTrue(Vision.isUsablePose(estimate, 10));
        // Small NT time-sync error must not flicker the connected/valid indicators.
        assertTrue(Vision.isUsablePose(estimate, 9.94));
        estimate.pose = new Pose2d();
        assertTrue(Vision.isUsablePose(estimate, 10));
    }

    @Test void rejectsAbsentStaleFutureAndNonfiniteMeasurements() {
        assertFalse(Vision.isUsablePose(null, 10));
        assertFalse(Vision.isUsablePose(new PoseEstimate(), 10));
        assertFalse(Vision.isUsablePose(measurement(), 11));
        assertFalse(Vision.isUsablePose(measurement(), 9));
        var estimate = measurement();
        estimate.tagCount = 0;
        assertFalse(Vision.isUsablePose(estimate, 10));
        estimate = measurement();
        estimate.pose = new Pose2d(Double.NaN, 3, new Rotation2d());
        assertFalse(Vision.isUsablePose(estimate, 10));
        estimate = measurement();
        estimate.timestampSeconds = Double.NaN;
        assertFalse(Vision.isUsablePose(estimate, 10));
        estimate = measurement();
        estimate.latency = -1;
        assertFalse(Vision.isUsablePose(estimate, 10));
    }
}
