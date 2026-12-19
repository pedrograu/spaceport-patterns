package spaceport.patterns.decorator;

public final class DecoratorDemo {

    public static void main(String[] args) {
        Cargo basic = new BasicShipment(12);
        Cargo insured = new Insurance(basic);
        Cargo fullService = new PriorityHandling(new Insurance(new CryoStorage(basic)));
        Cargo insuredBeforeCryo = new CryoStorage(new Insurance(basic));

        print(basic);
        print(insured);
        print(fullService);
        print(insuredBeforeCryo);
    }

    private static void print(Cargo cargo) {
        System.out.printf("%s: %d cr%n", cargo.description(), cargo.price());
    }
}
