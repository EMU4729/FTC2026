package org.firstinspires.ftc.teamcode.lib.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

public class VisionSubsystem implements Subsystem {
    private final AprilTagProcessor aprilTag;

    private final VisionPortal visionPortal;
    private final Telemetry telemetry;
    private final boolean isRedAlliance;

    public VisionSubsystem(HardwareMap hardwareMap, Telemetry telemetry, boolean isRedAlliance) {
        aprilTag = AprilTagProcessor.easyCreateWithDefaults();
        visionPortal = VisionPortal.easyCreateWithDefaults(hardwareMap.get(WebcamName.class, "turretCamera"), aprilTag);
        this.telemetry = telemetry;
        this.isRedAlliance = isRedAlliance;
    }

    /**
     * @return The bearing to the closest appropriate cell in radians. 0 if no cell apriltags detected.
     */
    public double getAdjustmentAngle() {
        List<AprilTagDetection> detections = aprilTag.getDetections();

        telemetry.addData("Turret # AprilTags Detections", detections.size());

        AprilTagDetection targetDetection = null;
        for (AprilTagDetection detection : detections) {
            if (!(detection instanceof AprilTagClusterDetection)) continue;
            AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;

            // same approach as in https://ftc-docs.firstinspires.org/en/latest/tech_tips/tech-tips/tech-tip-apriltag-clusters/tech-tip-apriltag-clusters.html#determining-if-a-cluster-should-be-targeted
            boolean tagIsRedAlliance = cluster.metadata.name.startsWith("R");
            boolean isFacingUp = Math.abs(cluster.ftcPose.roll) < 90;
            if (tagIsRedAlliance != isRedAlliance || !isFacingUp) continue;

            targetDetection = detection;
            break;
        }

        // if we don't see an apriltag, we can't do anything
        // TODO: in this case, use the pedro data to point to the closest cell of our colour
        if (targetDetection == null) return 0;

        // otherwise, PID on the target X and heading (we want both to be 0)
        telemetry.addData("Turret Auto Aim Target Bearing", targetDetection.ftcPose.bearing);
        return Math.toRadians(targetDetection.ftcPose.bearing);
    }
}
