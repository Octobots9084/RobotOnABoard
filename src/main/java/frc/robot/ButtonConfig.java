package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;

public class ButtonConfig {
    public static CommandXboxController driverController = new CommandXboxController(0);
    public static CommandXboxController coDriverController = new CommandXboxController(1);

    public void initTeleop() {
        
    }

}
