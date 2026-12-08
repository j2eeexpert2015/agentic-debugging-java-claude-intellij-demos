package org.learningfromexperience.backoffice.shipping;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QuoteController {

    private final QuoteService quotes;

    public QuoteController(QuoteService quotes) {
        this.quotes = quotes;
    }

    @PostMapping("/api/quotes")
    public Quote quote(@RequestBody QuoteRequest request) {
        return quotes.quote(request);
    }
}
