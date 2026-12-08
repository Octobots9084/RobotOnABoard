package frc.robot.subsystems;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class WinchSubsystem extends SubsystemBase {

  public WinchStates currentState;
  public WinchStates wantedState;

  /** Creates a new ExampleSubsystem. */
  public WinchSubsystem() {}


  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    log();
    handleStateTransitions(wantedState);
    applyStates();
  }

  public void applyStates() {
    switch (currentState) {
      case EXTENDING:
        // turn reverse
        break;
      case PULLING:
        // turn forward
        break;
      case IDLE:
        //stop turning
        break;
    }
  }

  public void handleStateTransitions(WinchStates requestedState) {
    switch (requestedState) {
      case EXTENDING:
        currentState = WinchStates.EXTENDING;
        break;
      case PULLING:
        currentState = WinchStates.PULLING;
        break;
      case IDLE:
        currentState = WinchStates.IDLE;
        break;
    }
  }

  public void log() {

  }

  @Override
  public void simulationPeriodic() {
    // This method will be called once per scheduler run during simulation
  }
}
