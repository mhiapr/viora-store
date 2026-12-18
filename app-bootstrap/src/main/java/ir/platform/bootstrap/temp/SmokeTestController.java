package ir.platform.bootstrap.temp;

import ir.platform.shared.kernel.i18n.Messages;

import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import ir.platform.shared.kernel.web.ApiResponse;
import ir.platform.shared.kernel.web.PageMetadata;
import ir.platform.shared.kernel.web.PagedResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/test")
public class SmokeTestController {

    private static final Logger log = LoggerFactory.getLogger(SmokeTestController.class);

    @GetMapping("/not-found")
    public void triggerNotFound() {
        throw new ResourceNotFoundException(Messages.get("smoke.notFound"));
    }

    @PostMapping("/validation")
    public void triggerValidation(@Valid @RequestBody SmokeTestRequest request) {

    }

    @GetMapping("/paged-sample")
    public PagedResponse<String> pagedSample() {
        List<String> items = List.of("Item 1", "Item 2", "Item 3", "Item 4", "Item 5");
        PageMetadata metadata = new PageMetadata(0, 20, items.size(), 1, false, false);
        return PagedResponse.of(items, metadata);
    }

    @PostMapping("/custom-validation")
    public ApiResponse<String> customValidation(@Valid @RequestBody SmokeCustomValidationRequest request) {

        return ApiResponse.of(Messages.get("smoke.validInput", request.getPhoneNumber(), request.getCurrencyCode()));
    }

    @GetMapping("/logging-sample")
    public ApiResponse<String> loggingSample() {
        log.debug(Messages.get("smoke.log.debug"));
        log.info(Messages.get("smoke.log.info"));
        log.warn(Messages.get("smoke.log.warn"));
        return ApiResponse.of(Messages.get("smoke.log.result"));
    }
}
