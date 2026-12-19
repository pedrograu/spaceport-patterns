package spaceport.patterns.abstractfactory;

public final class DustFilteredEngine implements Engine {

    @Override
    public Site site() {
        return Site.MARS;
    }

    @Override
    public String description() {
        return "dust-filtered ion engine";
    }
}
