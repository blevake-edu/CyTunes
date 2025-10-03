package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@RestController
class WelcomeController {

    private static LocalTime currentTime;

    public WelcomeController(){
        startScheduler();
    }
    private void startScheduler() {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm:ss a");

        Runnable task = () -> {
            try {
                currentTime = LocalTime.now();

            } catch (Exception e) {
                e.printStackTrace();
            }
        };

        scheduler.scheduleAtFixedRate(task, 0, 1, TimeUnit.SECONDS);
    }

    public static LocalTime getCurrentTime() {
        return currentTime;
    }

    @GetMapping("/")
    public String welcome() {
        LocalTime time = getCurrentTime();
        if (time == null) {
            return "Hello and welcome to COMS 309! <br> The current time is not available yet.";
        }
        return "Hello and welcome to COMS 309! <br> It's " + time.format(DateTimeFormatter.ofPattern("hh:mm:ss a"));
    }

    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        return "Hello and welcome to COMS 309: " + name;
    }


}
