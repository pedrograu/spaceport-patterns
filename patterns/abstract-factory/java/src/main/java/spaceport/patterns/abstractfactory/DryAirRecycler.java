package spaceport.patterns.abstractfactory;

public final class DryAirRecycler implements LifeSupport {

    @Override
    public Site site() {
        return Site.MARS;
    }

    @Override
    public String description() {
        return "dry-air recycler";
    }
}
