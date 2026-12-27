package portfolio.simulations;

public class StressSimulation extends BaseSimulation {
    {
        run(ramp(0, 40, 20), hold(40, 30),
            ramp(40, 80, 20), hold(80, 30),
            ramp(80, 150, 20), hold(150, 30),
            ramp(150, 0, 10));
    }
}
