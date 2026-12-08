package org.learningfromexperience.backoffice.productcodes;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FulfilmentController {

    private final FulfilmentService fulfilment;

    public FulfilmentController(FulfilmentService fulfilment) {
        this.fulfilment = fulfilment;
    }

    @PostMapping("/api/pick-requests")
    public FulfilmentService.PickRequest pick(@RequestBody PickRequestBody body) {
        return fulfilment.accept(body.productCode(), body.quantity());
    }

    public record PickRequestBody(String productCode, int quantity) {
    }
}
