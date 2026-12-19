package spaceport.patterns.memento;

public final class NavigationComputer {

    private String position;
    private int heading;
    private int fuel;

    public NavigationComputer(String position, int heading, int fuel) {
        checkHeading(heading);
        if (fuel < 0) {
            throw new IllegalArgumentException("Fuel cannot be negative, was " + fuel + " t");
        }
        this.position = position;
        this.heading = heading;
        this.fuel = fuel;
    }

    public void correctCourse(int newHeading, int burnTonnes) {
        checkHeading(newHeading);
        if (burnTonnes < 1) {
            throw new IllegalArgumentException("A burn must use at least 1 t of fuel, was " + burnTonnes + " t");
        }
        if (burnTonnes > fuel) {
            throw new IllegalArgumentException(
                    "Not enough fuel for a " + burnTonnes + " t burn: " + fuel + " t left");
        }
        heading = newHeading;
        fuel -= burnTonnes;
    }

    public String status() {
        return "%s, heading %03d, fuel %d t".formatted(position, heading, fuel);
    }

    public CourseSnapshot save() {
        return new CourseSnapshot(position, heading, fuel);
    }

    public void restore(CourseSnapshot snapshot) {
        position = snapshot.position;
        heading = snapshot.heading;
        fuel = snapshot.fuel;
    }

    private static void checkHeading(int heading) {
        if (heading < 0 || heading > 359) {
            throw new IllegalArgumentException("Heading must be between 0 and 359, was " + heading);
        }
    }

    public static final class CourseSnapshot {

        private final String position;
        private final int heading;
        private final int fuel;

        private CourseSnapshot(String position, int heading, int fuel) {
            this.position = position;
            this.heading = heading;
            this.fuel = fuel;
        }
    }
}
