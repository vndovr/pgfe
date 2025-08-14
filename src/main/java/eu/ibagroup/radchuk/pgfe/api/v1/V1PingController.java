package eu.ibagroup.radchuk.pgfe.api.v1;

import io.pgfe.PgfeEventBus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ping/v1")
@Tag(name = "Testing API", description = "Test API controller")
@RequiredArgsConstructor
public class V1PingController {

    private final PgfeEventBus pgfeEventBus;

    @Schema(description = "Test API call")
    @Operation(
            summary = "Call test API function",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successful", content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "204", description = "Successful. No currencies registered.", content = @Content),
                    @ApiResponse(responseCode = "500", description = "System error", content = @Content)})
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> ping() {
        pgfeEventBus.publish("topic1", "Hello, world1");
        pgfeEventBus.publish("topic2", "Hello, world2");
        return ResponseEntity.ok("Successfull");
    }
}
