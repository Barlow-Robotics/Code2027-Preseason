# Code2027-Preseason

## [Open walkthroughs](https://barlow-robotics.github.io/Code2027-Preseason/)

Choose a lesson from the walkthroughs page. Start with **Adding a subsystem**
for step-by-step instructions on building an arm or elevator.

Start each lesson from its prepared branch: `walkthrough/1` through `walkthrough/5`.
These branches contain the lesson TODOs. Follow the Setup page to select the branch in GitHub Desktop and create your own working branch from it.
`main` contains the completed arm and elevator and is the base for future walkthroughs.

## Limelight practice (WPILib 2027)

The `LimeLight---practice` branch reads a real Limelight while this robot program runs in desktop simulation. `RobotContainer` owns `Vision`; its `periodic()` reads `LimelightHelpers` and publishes through WPILib Telemetry, even while disabled.

### Connect the camera

1. Connect the Limelight to the laptop and open its camera web UI. With USB index 0 on this Windows laptop, the address is `http://172.28.0.1:5801`.
2. In **Settings**, set **Custom NT Server IP** to the laptop's address on the camera network (`172.28.0.28` on this laptop). Click **Change IP**, then **Restart Vision Client**. This is the server destination, not the camera's own IP address.
3. Run **Simulate Robot Code** in WPILib VS Code. From a WPILib terminal, this 2027 project's Gradle task is `.\gradlew.bat run` (`simulateJava` was removed). Leave the robot disabled; vision needs no enable or joystick input.
4. In AdvantageScope, use **File → Connect to Simulator → NetworkTables**. Expand `Telemetry → Vision`.
5. Select an AprilTag pipeline and show the camera a tag. `Connected` should stay true, `HasTarget` should become true, and `TagID` should match the tag.

When returning the camera to a robot, restore **Custom NT Server IP** to `0.0.0.0` (the previous default) and restart the vision client so it uses the team configuration again.

### What to display in AdvantageScope

All example topics live under `/Telemetry/Vision/`:

| Field | Display / meaning |
| --- | --- |
| `RobotPose` | Drag onto a **2D Field** as a robot. A `Pose2d[]` in the blue-origin field frame; empty when invalid or stale. |
| `X_m`, `Y_m`, `Heading_deg` | Line graphs showing the measured robot pose. |
| `Tx_deg`, `Ty_deg` | Line graphs showing target offset in the camera image. |
| `Connected`, `HasTarget`, `PoseValid`, `Status` | Connection, detection, and pose are separate checks. |
| `TagID`, `TagCount`, `AverageTagDistance_m` | Which tag is targeted and how many tags contributed to the pose. |
| `Latency_ms`, `MeasurementAge_s`, `HeartbeatAge_s` | Camera processing latency and data freshness. |

Hide the tag: `Connected` stays true, `HasTarget` becomes false, and the field robot disappears. Disconnect the camera: `Connected` becomes false after 0.5 seconds. An old measurement must not look like a live position.

### What the pose means

This uses **MegaTag1**, which does not require a robot gyro input. Set the camera's robot-space mounting transform and AprilTag field map in the Limelight UI before treating the result as robot position. Select the same field in AdvantageScope. A screen-displayed tag works for detection tests, but distance is only meaningful if the physical black-square width matches the configured tag size (currently 165.1 mm). Moving that screen also violates the assumption that tags are fixed in the field.

The example deliberately displays vision separately from drivetrain odometry: the physical camera and simulated chassis do not move together. `PoseValid` means fresh, finite data with at least one tag, **not** approval to fuse that measurement. Real-robot fusion also needs appropriate ambiguity/distance checks, uncertainty estimates, and matching camera/gyro/field frames. MegaTag2 should receive a real, correctly aligned robot heading, not an unrelated simulated heading.

### 2027 compatibility

The helper retains the upstream v1.14 API, with this project's `first.robot` package and `org.wpilib` imports. Jackson 2 is explicitly declared for its JSON API. WPILib 2027 NetworkTables timestamps are **nanoseconds**: the helper converts them to seconds before subtracting the camera latency in milliseconds. Tests cover that conversion and absent, stale, future, and nonfinite poses.

References: [Limelight MegaTag setup](https://docs.limelightvision.io/docs/docs-limelight/pipeline-apriltag/apriltag-robot-localization), [official AprilTag images](https://github.com/AprilRobotics/apriltag-imgs).
