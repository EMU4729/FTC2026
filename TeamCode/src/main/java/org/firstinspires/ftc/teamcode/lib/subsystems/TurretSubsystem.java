package org.firstinspires.ftc.teamcode.lib.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class TurretSubsystem implements Subsystem {
    private static final double SHOOT_PID_P = 1;
    private static final double SHOOT_PID_I = 0;
    private static final double SHOOT_PID_D = 0;
    private static final double SHOOT_PID_F = 0;

    //    private final NormalizedColorSensor colorSensorLeft;
    //    private final NormalizedColorSensor colorSensorRight;
    private final DcMotorEx shootMotorPrimary;
    private final DcMotorEx shootMotorSecondary;
    private final Telemetry telemetry;

    public TurretSubsystem(HardwareMap hardwareMap, Telemetry telemetry) {
//        colorSensorLeft = hardwareMap.get(NormalizedColorSensor.class, "turretColorSensorLeft");
//        colorSensorRight = hardwareMap.get(NormalizedColorSensor.class, "turretColorSensorRight");
        shootMotorPrimary = hardwareMap.get(DcMotorEx.class, "turretShootPrimaryMotor");
        shootMotorSecondary = hardwareMap.get(DcMotorEx.class, "turretShootSecondaryMotor");

//        shootMotorPrimary.setVelocityPIDFCoefficients(SHOOT_PID_P, SHOOT_PID_I, SHOOT_PID_D, SHOOT_PID_F);
//        shootMotorSecondary.setVelocityPIDFCoefficients(SHOOT_PID_P, SHOOT_PID_I, SHOOT_PID_D, SHOOT_PID_F);
        shootMotorPrimary.setDirection(DcMotorSimple.Direction.FORWARD);
        shootMotorSecondary.setDirection(DcMotorSimple.Direction.FORWARD);

        this.telemetry = telemetry;
    }

    /**
     * Turns on the shooting motor.
     *
     * @param speed Desired shooting speed, in ticks/s. (With the shooter's effective 1:1 gear ratio, this is effectively equivalent to rot/s)
     */
    public void shoot(double speed) {
        shootMotorPrimary.setPower(speed);
        shootMotorSecondary.setPower(speed);
    }

    /**
     * Turns off the shooting motor.
     */
    public void off() {
        shootMotorPrimary.setPower(0);
        shootMotorSecondary.setPower(0);
    }


    @Override
    public void periodic() {
        telemetry.addData("Turret Power", shootMotorPrimary.getPower());
    }
}
