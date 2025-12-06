package com.sealease.user.controller;

import com.sealease.user.model.response.ApiResponse;
import com.sealease.user.util.ResponseUtility;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.HashMap;
import java.util.Map;


@RestController
@EnableWebMvc
public class PingController {

    @RequestMapping(path = "/ping", method = RequestMethod.GET)
    public ResponseEntity<ApiResponse<Map<String, String>>> ping() {
        Map<String, String> pong = new HashMap<>();
        pong.put("status", "Application Running");
        pong.put("message", "This is Sea Lease Application");
        return ResponseEntity.ok(ResponseUtility.ok("Ping successful", pong));
    }
}
