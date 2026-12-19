package spaceport.patterns.abstractfactory;

public final class HardenedTransceiver implements Comms {

    @Override
    public Site site() {
        return Site.EUROPA;
    }

    @Override
    public String description() {
        return "radiation-hardened transceiver";
    }
}
