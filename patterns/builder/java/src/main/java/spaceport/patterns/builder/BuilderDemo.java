package spaceport.patterns.builder;

public final class BuilderDemo {

    public static void main(String[] args) {
        var swift = Ship.builder()
                .name("Swift")
                .engine(Engine.CHEMICAL)
                .cargoBay(20)
                .crew(2)
                .lifeSupport()
                .build();
        var lookout = Ship.builder()
                .name("Lookout")
                .comms(Comms.DEEP_SPACE)
                .build();

        print(swift);
        print(lookout);

        System.out.println("Ordering Ore Mule with a crew of 4 and no life support...");
        try {
            Ship.builder().name("Ore Mule").cargoBay(300).crew(4).build();
        } catch (IllegalStateException rejection) {
            System.out.println("Rejected: " + rejection.getMessage());
        }
    }

    private static void print(Ship ship) {
        System.out.printf("%-8s %s engine, %d t cargo, crew %d, %s, %s comms%n",
                ship.name(), ship.engine().label(), ship.cargoTonnes(), ship.crew(),
                ship.hasLifeSupport() ? "life support" : "no life support", ship.comms().label());
    }
}
