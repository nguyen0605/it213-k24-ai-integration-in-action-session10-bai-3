package com.example.promptregistry.controller;

import com.example.promptregistry.dto.TransferRequest;
import com.example.promptregistry.service.TransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfer")
public class TransferController {

    private final TransferService transferService;

    @Autowired
    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> executeTransfer(@RequestBody TransferRequest request) {
        String jsonResult = transferService.processTransfer(
                request.getSenderName(),
                request.getCurrentBalance(),
                request.getUserInput()
        );
        return ResponseEntity.ok(jsonResult);
    }
}