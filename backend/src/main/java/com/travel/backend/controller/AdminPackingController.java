package com.travel.backend.controller;

import com.travel.backend.dto.TripDtos.PackingRuleRequest;
import com.travel.backend.dto.TripDtos.PackingRuleResponse;
import com.travel.backend.service.PackingService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/packing-rules")
@RequiredArgsConstructor
public class AdminPackingController {
    private final PackingService packing;

    @GetMapping
    public List<PackingRuleResponse> list() {
        return packing.listRules();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PackingRuleResponse create(@Valid @RequestBody PackingRuleRequest r) {
        return packing.createRule(r);
    }

    @PutMapping("/{id}")
    public PackingRuleResponse update(@PathVariable Long id, @Valid @RequestBody PackingRuleRequest r) {
        return packing.updateRule(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        packing.deleteRule(id);
    }
}