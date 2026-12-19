package spaceport.patterns.mvc;

import java.util.List;

public interface Panel {

    List<String> render(List<ShipStatus> ships);
}
