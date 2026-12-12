package com.travel.backend.config;

import static com.travel.backend.entity.PackingKind.*;
import static com.travel.backend.entity.PackingMetric.*;
import static com.travel.backend.entity.PlaceCategory.*;

import com.travel.backend.entity.*;
import com.travel.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(2)
@Component
@RequiredArgsConstructor
public class PackingSeeder implements CommandLineRunner {
    private final PackingRuleRepository rules;
    private final DestinationRepository destinations;

    @Override
    public void run(String... args) {
        if (rules.count() > 0) return;
        seedGlobalRules();
        for (Destination d : destinations.findAll()) {
            if (d.getName().equals("Dubai")) seedDubai(d);
            if (d.getName().equals("Manali")) seedManali(d);
        }
    }

    private void seedGlobalRules() {
        // what to wear, by weather
        rule(null, WEAR, HIGH, 33, null, null, "Light, loose, breathable cotton or linen clothes in light colours");
        rule(null, WEAR, HIGH, 33, null, null, "Cap or wide-brim hat and sunglasses");
        rule(null, WEAR, HIGH, 26, 32, null, "Light cotton clothes, plus a thin layer for air-conditioned places");
        rule(null, WEAR, HIGH, null, 25, null, "Light layers: t-shirts with a light jacket or sweater");
        rule(null, WEAR, LOW, 3, 12, null, "Warm jacket and a sweater or fleece, plus closed shoes");
        rule(null, WEAR, LOW, null, 2, null, "Thermal innerwear, a heavy winter jacket, woollen cap, gloves and thick socks");
        rule(null, WEAR, RAIN, 40, null, null, "Light waterproof jacket or poncho and quick-dry clothes");
        rule(null, WEAR, ALWAYS, null, null, null, "Comfortable, broken-in walking shoes");

        // what to carry
        rule(null, CARRY, HIGH, 33, null, null, "Reusable water bottle and ORS or electrolyte sachets");
        rule(null, CARRY, HIGH, 30, null, null, "Sunscreen (SPF 30 or higher) and lip balm");
        rule(null, CARRY, LOW, null, 10, null, "Moisturiser and lip balm for dry, cold air");
        rule(null, CARRY, LOW, null, 10, null, "Power bank, as cold weather drains phone batteries faster");
        rule(null, CARRY, RAIN, 40, null, null, "Compact umbrella and a waterproof cover for your phone and bags");
        rule(null, CARRY, HUMIDITY, 70, null, null, "A small towel and a spare change of clothes");
        rule(null, CARRY, ALWAYS, null, null, null, "Passport or ID, printed bookings and travel insurance papers");
        rule(null, CARRY, ALWAYS, null, null, null, "Universal travel adapter (check the plug type of your destination)");
        rule(null, CARRY, ALWAYS, null, null, null, "Your regular medicines in original packaging, with the prescription");

        // what to avoid
        rule(null, AVOID, HIGH, 35, null, null, "Dark, heavy or tight clothes and synthetic fabrics");
        rule(null, AVOID, HIGH, 35, null, null, "Long outdoor sightseeing between about 12:00 and 16:00");
        rule(null, AVOID, HUMIDITY, 70, null, null, "Heavy fabrics like denim, which stay damp");
        rule(null, AVOID, LOW, null, 5, null, "Wearing only cotton outdoors in snow or wet cold, as it stays damp");
        rule(null, AVOID, RAIN, 40, null, null, "Suede or non-waterproof shoes");
        rule(null, AVOID, ALWAYS, null, null, null, "Carrying large amounts of cash or keeping all documents in one bag");

        // by type of place
        rule(null, WEAR, PLACE_CATEGORY, null, null, BEACH, "Swimwear, plus a cover-up for when you leave the beach");
        rule(null, CARRY, PLACE_CATEGORY, null, null, BEACH, "Beach towel, flip-flops and a waterproof pouch for your phone");
        rule(null, WEAR, PLACE_CATEGORY, null, null, DESERT, "Closed shoes, as sand gets very hot");
        rule(null, CARRY, PLACE_CATEGORY, null, null, DESERT, "A scarf to cover your face from dust and sun");
        rule(null, AVOID, PLACE_CATEGORY, null, null, DESERT, "Wandering off alone in the dunes");
        rule(null, WEAR, PLACE_CATEGORY, null, null, MOUNTAIN, "Sturdy shoes with a good grip");
        rule(null, CARRY, PLACE_CATEGORY, null, null, MOUNTAIN, "An extra warm layer, as it gets colder with height");
        rule(null, AVOID, PLACE_CATEGORY, null, null, MOUNTAIN, "Mountain roads in bad weather without checking road status first");
        rule(null, WEAR, PLACE_CATEGORY, null, null, TEMPLE, "Modest clothes covering shoulders and knees for temples and religious places");
        rule(null, CARRY, PLACE_CATEGORY, null, null, TEMPLE, "A pair of socks, as shoes are removed at temples");
        rule(null, WEAR, PLACE_CATEGORY, null, null, THEME_PARK, "Quick-dry clothes and slip-resistant footwear for water rides");
        rule(null, CARRY, PLACE_CATEGORY, null, null, THEME_PARK, "A change of clothes and a waterproof phone pouch");
        rule(null, CARRY, PLACE_CATEGORY, null, null, MARKET, "Some small cash for markets and street stalls");
        rule(null, WEAR, PLACE_CATEGORY, null, null, ADVENTURE, "Comfortable sports clothes and closed shoes");
    }

    private void seedDubai(Destination d) {
        rule(d, WEAR, ALWAYS, null, null, null, "Modest clothes (shoulders and knees covered) in malls, souks and religious places; swimwear only at beaches and pools");
        rule(d, CARRY, ALWAYS, null, null, null, "A printed copy of your hotel booking and return ticket");
        rule(d, CARRY, ALWAYS, null, null, null, "Check the latest visa and entry rules on the official UAE government website before you travel");
        rule(d, AVOID, ALWAYS, null, null, null, "Flying a drone without official permission");
        rule(d, AVOID, ALWAYS, null, null, null, "Bringing medicines without the doctor's prescription, because some medicines are controlled in the UAE; check the official rules first");
        rule(d, AVOID, ALWAYS, null, null, null, "Photographing people, especially women and families, without asking");
    }

    private void seedManali(Destination d) {
        rule(d, CARRY, ALWAYS, null, null, null, "Some cash, as ATMs and mobile networks can be unreliable in the hills");
        rule(d, CARRY, ALWAYS, null, null, null, "Check road and pass status (for example Rohtang) before you plan a day trip there");
        rule(d, AVOID, ALWAYS, null, null, null, "Driving mountain roads at night or in snow if you are not used to them");
    }

    private void rule(Destination d, PackingKind kind, PackingMetric metric, Integer min, Integer max,
                      PlaceCategory category, String text) {
        PackingRule r = new PackingRule();
        r.setDestination(d);
        r.setKind(kind);
        r.setMetric(metric);
        r.setMinValue(min);
        r.setMaxValue(max);
        r.setPlaceCategory(category);
        r.setText(text);
        rules.save(r);
    }
}