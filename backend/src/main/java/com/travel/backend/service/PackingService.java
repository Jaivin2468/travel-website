package com.travel.backend.service;

import com.travel.backend.dto.TripDtos.*;
import com.travel.backend.entity.*;
import com.travel.backend.repository.*;
import com.travel.backend.service.ComfortCalculator.RawDay;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PackingService {
    private final PackingRuleRepository rules;
    private final DestinationRepository destinations;

    @Transactional(readOnly = true)
    public PackingGuide buildGuide(Long destinationId, List<RawDay> days, Set<PlaceCategory> categories) {
        double maxHigh = days.stream().mapToDouble(RawDay::feelsHighC).max().orElse(25);
        double minLow = days.stream().mapToDouble(RawDay::lowC).min().orElse(15);
        double avgHumidity = days.stream().mapToInt(RawDay::humidity).average().orElse(50);
        double maxRain = days.stream().mapToInt(RawDay::rainChance).max().orElse(0);

        Set<String> wear = new LinkedHashSet<>();
        Set<String> carry = new LinkedHashSet<>();
        Set<String> avoid = new LinkedHashSet<>();
        for (PackingRule r : rules.findByDestinationIsNullOrDestinationId(destinationId)) {
            if (!matches(r, maxHigh, minLow, avgHumidity, maxRain, categories)) continue;
            switch (r.getKind()) {
                case WEAR -> wear.add(r.getText());
                case CARRY -> carry.add(r.getText());
                case AVOID -> avoid.add(r.getText());
            }
        }
        return new PackingGuide(List.copyOf(wear), List.copyOf(carry), List.copyOf(avoid));
    }

    private static boolean matches(PackingRule r, double high, double low, double humidity, double rain,
                                   Set<PlaceCategory> categories) {
        return switch (r.getMetric()) {
            case ALWAYS -> true;
            case HIGH -> inRange(high, r);
            case LOW -> inRange(low, r);
            case HUMIDITY -> inRange(humidity, r);
            case RAIN -> inRange(rain, r);
            case PLACE_CATEGORY -> r.getPlaceCategory() != null && categories.contains(r.getPlaceCategory());
        };
    }

    private static boolean inRange(double value, PackingRule r) {
        return (r.getMinValue() == null || value >= r.getMinValue())
                && (r.getMaxValue() == null || value <= r.getMaxValue());
    }

    // ---------- admin editing ----------
    @Transactional(readOnly = true)
    public List<PackingRuleResponse> listRules() {
        return rules.findAll().stream().map(PackingRuleResponse::from).toList();
    }

    @Transactional
    public PackingRuleResponse createRule(PackingRuleRequest r) {
        PackingRule rule = new PackingRule();
        apply(rule, r);
        return PackingRuleResponse.from(rules.save(rule));
    }

    @Transactional
    public PackingRuleResponse updateRule(Long id, PackingRuleRequest r) {
        PackingRule rule = rules.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rule not found"));
        apply(rule, r);
        return PackingRuleResponse.from(rules.save(rule));
    }

    @Transactional
    public void deleteRule(Long id) {
        if (!rules.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rule not found");
        rules.deleteById(id);
    }

    private void apply(PackingRule rule, PackingRuleRequest r) {
        if (r.metric() == PackingMetric.PLACE_CATEGORY && r.placeCategory() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a place category for this rule");
        }
        rule.setDestination(r.destinationId() == null ? null : destinations.findById(r.destinationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination not found")));
        rule.setKind(r.kind());
        rule.setMetric(r.metric());
        rule.setMinValue(r.minValue());
        rule.setMaxValue(r.maxValue());
        rule.setPlaceCategory(r.placeCategory());
        rule.setText(r.text().trim());
    }
}