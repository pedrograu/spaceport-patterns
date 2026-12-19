package spaceport.patterns.command;

public final class Thrusters {

    private int speed;

    public void fire(int seconds) {
        speed += seconds;
    }

    public void fireReverse(int seconds) {
        speed -= seconds;
    }

    public int speed() {
        return speed;
    }
}
