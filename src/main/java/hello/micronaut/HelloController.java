package hello.micronaut;

import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.rules.SecurityRule;

// The simplest possible Micronaut controller: @Controller sets the base path,
// each @Get/@Post/etc. method maps to a route. No servlet container, no XML —
// routes are just annotated methods, resolved at compile time (not reflection).
//
// Once micronaut-security is on the classpath, everything requires a valid JWT
// by default — @Secured(IS_ANONYMOUS) explicitly opts this controller back out,
// unlike TaskController which requires IS_AUTHENTICATED.
@Controller("/hello")
@Secured(SecurityRule.IS_ANONYMOUS)
public class HelloController {

    @Get
    public String index() {
        return "Hello, Micronaut!";
    }

    // {name} in the path binds to the "name" method parameter automatically.
    @Get("/{name}")
    public String greet(@PathVariable String name) {
        return "Hello, " + name + "!";
    }
}
