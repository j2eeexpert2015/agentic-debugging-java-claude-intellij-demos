package org.learningfromexperience.backoffice.demo;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Loads the demo data at start-up. */
@Component
public class DemoDataLoader implements ApplicationRunner {

    private final DemoDataService demoData;

    public DemoDataLoader(DemoDataService demoData) {
        this.demoData = demoData;
    }

    @Override
    public void run(ApplicationArguments args) {
        demoData.reset();
    }
}
