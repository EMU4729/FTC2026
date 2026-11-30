package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "Red Two Tip Auto")
public class RedTwoTipAuto extends TwoTipAuto {
    @Override
    public boolean isRedAlliance() {
        return true;
    }
}
