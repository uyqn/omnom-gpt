package no.uyqn.json;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tools.jackson.databind.exc.MismatchedInputException;

@Provider
class InvalidJsonMapper implements ExceptionMapper<MismatchedInputException> {

    @Override
    public Response toResponse(MismatchedInputException exception) {
        var path = exception.getPath();
        var field = path.isEmpty() ? "" : path.getLast().getPropertyName();
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Violations.constraintViolations(Violation.notAValidValue(field)))
                .build();
    }
}
