package no.uyqn.json;

import org.jboss.resteasy.reactive.RestResponse;

record Violations(String title, int status, Violation[] violations) {
    static Violations constraintViolations(Violation... violations) {
        return new Violations("Constraint Violation", RestResponse.StatusCode.BAD_REQUEST, violations);
    }
}
