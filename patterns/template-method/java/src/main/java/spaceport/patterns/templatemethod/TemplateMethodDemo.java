package spaceport.patterns.templatemethod;

import java.util.List;

public final class TemplateMethodDemo {

    public static void main(String[] args) {
        List<PreflightChecklist> checklists = List.of(
                new HaulerPreflight(System.out::println),
                new ProbePreflight(System.out::println));

        for (var checklist : checklists) {
            checklist.run();
        }
    }
}
