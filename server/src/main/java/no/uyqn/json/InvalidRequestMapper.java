package no.uyqn.json;

import io.quarkus.hibernate.validator.runtime.jaxrs.ResteasyReactiveViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
class InvalidRequestMapper implements ExceptionMapper<ResteasyReactiveViolationException> {
    @Override
    public Response toResponse(ResteasyReactiveViolationException exception) {
        var violations =
                exception.getConstraintViolations().stream().map(Violation::of).toArray(Violation[]::new);
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Violations.constraintViolations(violations))
                .build();
    }
}
