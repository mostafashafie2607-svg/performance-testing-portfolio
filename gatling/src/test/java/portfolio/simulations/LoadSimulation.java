package portfolio.simulations;

public class LoadSimulation extends BaseSimulation {
    {
        run(ramp(0, 20, 30), hold(20, 120), ramp(20, 0, 10));
    }
}
