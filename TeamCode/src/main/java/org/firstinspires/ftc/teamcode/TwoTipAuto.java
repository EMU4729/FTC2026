package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.lib.pedro.Constants;
import org.firstinspires.ftc.teamcode.lib.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.lib.subsystems.TurretSubsystem;

public abstract class TwoTipAuto extends OpMode {
    private Follower drive;
    private TurretSubsystem turret;
    private IntakeSubsystem intake;

    private final Pose start;
    private final Pose point1;
    private final Pose point1Control1;
    private final Pose point2Start;
    private final Pose point2;
    private final Pose point2Control1;
    private final Pose point2Control2;
    private final Pose point3Start;
    private final Pose point3;
    private final Pose point3Control1;
    private final Pose point4Start;
    private final Pose point4;
    private final Pose point4Control1;
    private final Pose point5;
    private final Pose point5Control1;

    abstract boolean isRedAlliance();

    public TwoTipAuto() {
        PoseFactory poseFactory = PoseFactory.degrees();

        if (!isRedAlliance()) {
            poseFactory = poseFactory.mirrorAroundPoint(new Pose(70.75, 70.75));
        }

        start = poseFactory.of(56, 8, 270);
        point1 = poseFactory.of(8.2126, 46.6239, 180);
        point1Control1 = poseFactory.of(38.6947, 50.5102, 0);
        point2Start = poseFactory.of(8.2126, 46.6239, 180);
        point2 = poseFactory.of(61.6195, 131.6272, 90);
        point2Control1 = poseFactory.of(32.9914, 60.7358, 0);
        point2Control2 = poseFactory.of(11.5982, 86.997, 0);
        point3Start = poseFactory.of(61.6195, 131.6272, 90);
        point3 = poseFactory.of(46.8592, 132.0871, 90);
        point3Control1 = poseFactory.of(53.9159, 114.6952, 0);
        point4Start = poseFactory.of(46.8592, 132.0871, 90);
        point4 = poseFactory.of(61.359, 131.4175, 90);
        point4Control1 = poseFactory.of(53.7811, 115.5112, 0);
        point5 = poseFactory.of(9.2914, 112.2407, -1.9014);
        point5Control1 = poseFactory.of(60.9932, 110.5243, 0);
    }

    public Path startToFirstFlower() {
        return Paths.curve(start, point1Control1, point1).linear(start, point1);
    }

    public Path firstFlowerToSecondShoot() {
        return Paths.curve(point2Start, point2Control1, point2Control2, point2).linear(point2Start, point2);
    }

    public Path secondShootToSecondFlower() {
        return Paths.curve(point3Start, point3Control1, point3).linear(point3Start, point3);
    }

    public Path secondFlowerToThirdShoot() {
        return Paths.curve(point4Start, point4Control1, point4).linear(point4Start, point4);
    }

    public Path thirdShootToPark() {
        return Paths.curve(point4, point5Control1, point5).reverseTangent();
    }

    @Override
    public void init() {
        drive = Constants.create(hardwareMap);
        turret = new TurretSubsystem(hardwareMap, telemetry);
        intake = new IntakeSubsystem(hardwareMap, telemetry);
        intake.setIdleRaised(true);
        drive.setPose(start);
        drive.update();
        Scheduler.reset();
    }

    @Override
    public void start() {
        schedule(
                sequential(
                        // 1. shoot preload
                        instant(() -> turret.shoot(1)),
                        waitMs(2000),
                        instant(() -> intake.setFlower()),
                        waitMs(2000),
                        instant(() -> turret.off()),

                        // 2. intake from first flower
                        race(follow(drive, startToFirstFlower()), waitMs(3000)),
                        waitMs(2000),
                        instant(() -> intake.reverse()),
                        waitMs(200),
                        instant(() -> intake.off()),

                        // 3. shoot from opposite end
                        race(follow(drive, firstFlowerToSecondShoot()), waitMs(3000)),
                        instant(() -> turret.shoot(1)),
                        waitMs(2000),
                        instant(() -> intake.setFlower()),
                        waitMs(2000),
                        instant(() -> turret.off()),

                        // 4. intake from second flower
                        race(follow(drive, secondShootToSecondFlower()), waitMs(3000)),
                        waitMs(2000),
                        instant(() -> intake.reverse()),
                        waitMs(200),
                        instant(() -> intake.off()),

                        // 5. shoot again
                        race(follow(drive, secondFlowerToThirdShoot()), waitMs(3000)),
                        instant(() -> turret.shoot(1)),
                        waitMs(2000),
                        instant(() -> intake.setFlower()),
                        waitMs(2000),
                        instant(() -> {
                            turret.off();
                            intake.off();
                        }),

                        // 6. park
                        follow(drive, thirdShootToPark())
                )
        );
    }

    @Override
    public void loop() {
        drive.update();
        Scheduler.execute();
        Globals.lastSavedPose = drive.pose();

        telemetry.addData("x", drive.pose().x());
        telemetry.addData("y", drive.pose().y());
        telemetry.addData("heading", drive.pose().heading());

        if (drive.currentPath() != null) {
            telemetry.addData("Current path distance remaining", drive.distanceToEndpoint());
            telemetry.addData("Path number", drive.pathIndex());
        }

        turret.periodic();
        intake.periodic();
        telemetry.update();
    }
}
