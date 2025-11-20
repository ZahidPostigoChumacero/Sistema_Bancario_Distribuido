package com.banknode.ra;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ra")
public class RicartAgrawalaController {

    private final RicartAgrawalaService raService;

    public RicartAgrawalaController(RicartAgrawalaService raService) {
        this.raService = raService;
    }

    @PostMapping("/request")
    @ResponseStatus(HttpStatus.OK)
    public void handleRequest(@RequestBody RaMessage msg) {
        raService.onRequest(msg);
    }

    @PostMapping("/reply")
    @ResponseStatus(HttpStatus.OK)
    public void handleReply(@RequestBody RaMessage msg) {
        raService.onReply(msg);
    }
}
