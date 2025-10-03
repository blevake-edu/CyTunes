package coms309;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
class WelcomeController {
    // I couldn't find a way to see the logger request's
    private final Logger logger = LoggerFactory.getLogger(WelcomeController.class);

    @GetMapping("/")
    public String welcome() {
        logger.info("Received request for welcome");
        return "Hello and welcome to CyTunes";
    }

    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        logger.info("Received request for welcome with name: " + name);
        return "Hello and welcome to CyTunes: " + name;
    }

    @GetMapping("/goodbye")
    public ResponseEntity<String> goodbye() {
        // Setting status 200 OK and returning "Goodbye!"
        return new ResponseEntity<>("Goodbye!", HttpStatus.OK);
    }


    @GetMapping("/goodbye/{name}")
    public ResponseEntity<String> goodbye(@PathVariable String name) {
        if (name == null) {
            // If the name is empty, return 400 Bad Request
            return new ResponseEntity<>("Name cannot be empty", HttpStatus.BAD_REQUEST);
        }
        // Otherwise, return 200 OK with goodbye message
        return new ResponseEntity<>("Goodbye, " + name + "!", HttpStatus.OK);
    }

    // Domain would look like this: http://localhost:8080/custom?name=Steve&greeting=Hi
    @GetMapping("/custom")
    public String customWelcome(@RequestParam String name, @RequestParam String greeting) {
        logger.info("Received request for custom with name: " + name + "and greeting: " + greeting);
        return greeting + " " + name + ", welcome to CyTunes!"; }
}
