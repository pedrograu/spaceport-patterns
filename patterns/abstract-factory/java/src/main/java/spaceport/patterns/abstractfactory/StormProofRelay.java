package spaceport.patterns.abstractfactory;

public final class StormProofRelay implements Comms {

    @Override
    public Site site() {
        return Site.MARS;
    }

    @Override
    public String description() {
        return "storm-proof relay";
    }
}
