package spaceport.patterns.abstractfactory;

public final class HeatedAirRecycler implements LifeSupport {

    @Override
    public Site site() {
        return Site.EUROPA;
    }

    @Override
    public String description() {
        return "heated air recycler";
    }
}
