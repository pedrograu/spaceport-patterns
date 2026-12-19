package spaceport.patterns.abstractfactory;

public final class ShieldedEngine implements Engine {

    @Override
    public Site site() {
        return Site.EUROPA;
    }

    @Override
    public String description() {
        return "radiation-shielded ion engine";
    }
}
