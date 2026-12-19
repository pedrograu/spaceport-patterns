package spaceport.patterns.abstractfactory;

public final class AbstractFactoryDemo {

    public static void main(String[] args) {
        var marsHauler = new ShipAssembly(new MarsModules()).buildHauler();
        var europaHauler = new ShipAssembly(new EuropaModules()).buildHauler();

        print("Mars hauler", marsHauler);
        print("Europa hauler", europaHauler);
    }

    private static void print(String name, Hauler hauler) {
        System.out.println(name);
        System.out.printf("  Engine:       %s%n", hauler.engine().description());
        System.out.printf("  Life support: %s%n", hauler.lifeSupport().description());
        System.out.printf("  Comms:        %s%n", hauler.comms().description());
    }
}
