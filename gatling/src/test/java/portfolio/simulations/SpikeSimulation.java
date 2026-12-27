package portfolio.simulations;

public class SpikeSimulation extends BaseSimulation {
    {
        run(ramp(0, 10, 10), hold(10, 30),
            ramp(10, 150, 5), hold(150, 30),
            ramp(150, 10, 5), hold(10, 60));
    }
}
