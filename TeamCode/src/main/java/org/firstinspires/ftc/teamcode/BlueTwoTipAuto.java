package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "Blue Two Tip Auto")
public class BlueTwoTipAuto extends TwoTipAuto {
    @Override
    public boolean isRedAlliance() {
        return false;
    }
}
