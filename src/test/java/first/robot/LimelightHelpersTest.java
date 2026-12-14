package first.robot;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.wpilib.networktables.NetworkTablesJNI;

class LimelightHelpersTest {
    @Test void converts2027NanosecondsAndSubtractsCameraLatency() {
        String camera = "limelight-unit-test";
        var entry = LimelightHelpers.getLimelightDoubleArrayEntry(camera, "botpose_wpiblue");
        // Pose header followed by one raw fiducial (ID, tx, ty, area, distances, ambiguity).
        double[] data = {2, 3, 0, 0, 0, 45, 30, 1, 0, 2, 1, 1, 0, 0, 1, 2, 2, 0.1};
        long timestamp = NetworkTablesJNI.now();
        entry.set(data, timestamp);
        var estimate = LimelightHelpers.getBotPoseEstimate_wpiBlue(camera);
        assertEquals(timestamp / 1e9 - 0.030, estimate.timestampSeconds, 1e-6);
        assertEquals(2, estimate.pose.getX(), 1e-9);
        assertEquals(45, estimate.pose.getRotation().getDegrees(), 1e-9);
        assertEquals(1, estimate.tagCount);
        assertEquals(1, estimate.rawFiducials[0].id);
    }
}
