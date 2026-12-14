package first.robot.subsystems;

import org.wpilib.command2.SubsystemBase;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.networktables.NetworkTablesJNI;

import first.robot.Constants.VisionConstants;
import first.robot.LimelightHelpers;
import first.robot.LimelightHelpers.PoseEstimate;

/** Reads a real Limelight, including when the robot program runs on a laptop. */
public final class Vision extends SubsystemBase {
    private final String cameraName = VisionConstants.CAMERA_NAME;
    private final TelemetryTable telemetry = Telemetry.getTable("Vision");

    @Override
    public void periodic() {
        // WPILib 2027 NT timestamps use the local nanosecond clock.
        double now = NetworkTablesJNI.now() / 1e9;
        long heartbeatTime = LimelightHelpers.getLimelightNTTableEntry(cameraName, "hb").getLastChange();
        double heartbeatAge = heartbeatTime == 0 ? Double.POSITIVE_INFINITY : now - heartbeatTime / 1e9;
        boolean connected = isFresh(heartbeatAge);
        boolean hasTarget = connected && LimelightHelpers.getTV(cameraName);

        // MegaTag1 needs no gyro input. Do not send simulated heading to a physical camera.
        PoseEstimate estimate = LimelightHelpers.getBotPoseEstimate_wpiBlue(cameraName);
        boolean validPose = connected && isUsablePose(estimate, now);
        telemetry.log("RobotPose", validPose ? new Pose2d[] {estimate.pose} : new Pose2d[0], Pose2d.struct);

        telemetry.log("Connected", connected);
        telemetry.log("HasTarget", hasTarget);
        telemetry.log("PoseValid", validPose);
        telemetry.log("HeartbeatAge_s", heartbeatAge);
        telemetry.log("TagID", hasTarget ? LimelightHelpers.getFiducialID(cameraName) : -1.0);
        telemetry.log("Tx_deg", hasTarget ? LimelightHelpers.getTX(cameraName) : Double.NaN);
        telemetry.log("Ty_deg", hasTarget ? LimelightHelpers.getTY(cameraName) : Double.NaN);
        telemetry.log("TagCount", validPose ? estimate.tagCount : 0);
        telemetry.log("Latency_ms", connected ? estimate.latency : Double.NaN);
        telemetry.log("MeasurementAge_s", estimate.timestampSeconds > 0
            ? now - estimate.timestampSeconds : Double.NaN);
        telemetry.log("X_m", validPose ? estimate.pose.getX() : Double.NaN);
        telemetry.log("Y_m", validPose ? estimate.pose.getY() : Double.NaN);
        telemetry.log("Heading_deg", validPose ? estimate.pose.getRotation().getDegrees() : Double.NaN);
        telemetry.log("AverageTagDistance_m", validPose ? estimate.avgTagDist : Double.NaN);
        telemetry.log("Status", !connected ? "Camera disconnected or stale"
            : validPose ? "MegaTag1 pose available" : hasTarget ? "Tag detected; no field pose" : "No tag visible");
    }

    private static boolean isFresh(double ageSeconds) {
        return ageSeconds >= -VisionConstants.CLOCK_TOLERANCE_SECONDS
            && ageSeconds <= VisionConstants.STALE_AFTER_SECONDS;
    }

    // A fresh estimate is suitable for display, not automatically suitable for odometry fusion.
    static boolean isUsablePose(PoseEstimate estimate, double nowSeconds) {
        return estimate != null && estimate.pose != null && estimate.tagCount > 0
            && estimate.timestampSeconds > 0 && isFresh(nowSeconds - estimate.timestampSeconds)
            && Double.isFinite(estimate.latency) && estimate.latency >= 0
            && Double.isFinite(estimate.pose.getX()) && Double.isFinite(estimate.pose.getY())
            && Double.isFinite(estimate.pose.getRotation().getRadians());
    }
}
