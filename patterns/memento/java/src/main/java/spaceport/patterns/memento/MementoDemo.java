package spaceport.patterns.memento;

public final class MementoDemo {

    public static void main(String[] args) {
        var swift = new NavigationComputer("Luna-Mars transfer", 90, 120);
        var recorder = new FlightRecorder(swift, System.out::println);

        report(swift);
        recorder.save();

        System.out.println("Crew:     correction to heading 135, burning 50 t");
        swift.correctCourse(135, 50);
        report(swift);

        recorder.restoreLast();
        report(swift);
    }

    private static void report(NavigationComputer swift) {
        System.out.println("Swift:    " + swift.status());
    }
}
