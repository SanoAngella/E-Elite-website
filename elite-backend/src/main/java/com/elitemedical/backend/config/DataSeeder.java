package com.elitemedical.backend.config;

import com.elitemedical.backend.entity.Availability;
import com.elitemedical.backend.entity.Category;
import com.elitemedical.backend.entity.Product;
import com.elitemedical.backend.repository.CategoryRepository;
import com.elitemedical.backend.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Seeds the local demo catalogue on its first run. */
@Component
@org.springframework.context.annotation.Profile("local & !prod")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    public DataSeeder(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        seedCategoriesAndProducts();
    }

    private void seedCategoriesAndProducts() {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category mis = save("MIS Solutions",
                "Minimally invasive surgery equipment and systems.",
                "mis-solutions");
        Category imaging = save("Imaging and Diagnostics",
                "X-ray, ultrasound and other diagnostic imaging equipment.",
                "imaging-and-diagnostics");
        Category theater = save("Hospital and Theater Equipment",
                "Operating theater and general hospital equipment.",
                "hospital-and-theater-equipment");
        Category laboratory = save("Laboratory Equipment",
                "Analyzers and instruments for clinical laboratories.",
                "laboratory-equipment");
        Category consumables = save("Surgical Consumables",
                "Single-use surgical and clinical consumables.",
                "surgical-consumables");
        Category furniture = save("Furniture and Hospital Supplies",
                "Beds, seating and general hospital furniture.",
                "furniture-and-hospital-supplies");
        Category spareParts = save("Spare Parts and Accessories",
                "Replacement parts and accessories for existing equipment.",
                "spare-parts-and-accessories");

        product("Laparoscopic Tower System",
                "Complete laparoscopic tower with monitor, light source and camera control unit.",
                mis, "CE Marked", Availability.ORDER_ON_REQUEST,
                "https://images.unsplash.com/photo-1580420768674-7078c2bebec6?auto=format&fit=max&w=1600&q=90");
        product("Endoscopy Camera Unit",
                "High-definition camera unit for flexible and rigid endoscopy.",
                mis, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1581595220975-119360b1c63f?auto=format&fit=max&w=1600&q=90");
        product("CO2 Insufflator System",
                "Automatic CO2 insufflator for laparoscopic procedures.",
                mis, "FDA Approved", Availability.ORDER_ON_REQUEST,
                "https://images.unsplash.com/photo-1606206848010-83949917a080?auto=format&fit=max&w=1600&q=90");

        product("Digital X-Ray Machine",
                "Fixed digital radiography system for general diagnostic imaging.",
                imaging, "FDA Approved", Availability.ORDER_ON_REQUEST,
                "https://images.unsplash.com/photo-1559000357-f6b52ddfbe37?auto=format&fit=max&w=1600&q=90");
        product("Portable Ultrasound Scanner",
                "Compact, battery-powered ultrasound scanner for bedside and field use.",
                imaging, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1691933880096-4046bc9e2fa0?auto=format&fit=max&w=1600&q=90");
        product("12-Lead ECG Machine",
                "Digital electrocardiograph with automatic interpretation.",
                imaging, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1630531210784-21e457d5bd55?auto=format&fit=max&w=1600&q=90");

        product("Operating Theater Table",
                "Electro-hydraulic operating table with multi-position control.",
                theater, "CE Marked", Availability.ORDER_ON_REQUEST,
                "https://images.unsplash.com/photo-1579154491915-611e891d3a5b?auto=format&fit=max&w=1600&q=90");
        product("LED Surgical Light",
                "Ceiling-mounted LED surgical light with shadow-free illumination.",
                theater, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1734094546615-045bf5f7ea0e?auto=format&fit=max&w=1600&q=90");
        product("Anesthesia Machine",
                "Integrated anesthesia delivery and ventilation system.",
                theater, "FDA Approved", Availability.ORDER_ON_REQUEST,
                "https://images.unsplash.com/photo-1630128295920-627fb9aff5a4?auto=format&fit=max&w=1600&q=90");

        product("Automated Hematology Analyzer",
                "Bench-top analyzer for full blood count testing.",
                laboratory, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1602052577122-f73b9710adba?auto=format&fit=max&w=1600&q=90");
        product("Biochemistry Analyzer",
                "Automated clinical chemistry analyzer for routine biochemistry panels.",
                laboratory, "CE Marked", Availability.ORDER_ON_REQUEST,
                "https://images.unsplash.com/photo-1583912372059-83f2d324c524?auto=format&fit=max&w=1600&q=90");
        product("Laboratory Centrifuge",
                "Variable-speed benchtop centrifuge for sample preparation.",
                laboratory, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1707944745824-c038557dfd7c?auto=format&fit=max&w=1600&q=90");

        product("Disposable Surgical Gloves (Box of 100)",
                "Powder-free latex surgical gloves, sterile, box of 100.",
                consumables, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1584820927498-cfe5211fd8bf?auto=format&fit=max&w=1600&q=90");
        product("Surgical Suture Kit",
                "Assorted absorbable and non-absorbable sutures kit.",
                consumables, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1564732122118-d9584c2b66dc?auto=format&fit=max&w=1600&q=90");
        product("Disposable Surgical Drapes",
                "Sterile, fluid-resistant single-use surgical drapes.",
                consumables, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1606431424031-dbdedefc5bb0?auto=format&fit=max&w=1600&q=90");

        product("Adjustable Hospital Bed",
                "Electric, height-adjustable hospital bed with side rails.",
                furniture, "CE Marked", Availability.ORDER_ON_REQUEST,
                "https://images.unsplash.com/photo-1614101062781-09a8dfb90dce?auto=format&fit=max&w=1600&q=90");
        product("Patient Wheelchair",
                "Foldable, lightweight steel-frame patient wheelchair.",
                furniture, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1593086586362-d83c6bf009b3?auto=format&fit=max&w=1600&q=90");
        product("Bedside Cabinet",
                "Stainless-steel bedside cabinet with drawer and shelf.",
                furniture, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1710698936989-500f359c6482?auto=format&fit=max&w=1600&q=90");

        product("Ultrasound Probe Replacement",
                "Compatible replacement transducer probe for portable ultrasound scanners.",
                spareParts, "CE Marked", Availability.ORDER_ON_REQUEST,
                "https://images.unsplash.com/photo-1691933880037-ce9d151ab922?auto=format&fit=max&w=1600&q=90");
        product("X-Ray Tube Replacement",
                "Replacement X-ray tube assembly for digital radiography systems.",
                spareParts, "CE Marked", Availability.ORDER_ON_REQUEST,
                "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=max&w=1600&q=90");
        product("Patient Monitor Battery Pack",
                "Rechargeable lithium-ion battery pack for patient monitors.",
                spareParts, "CE Marked", Availability.IN_STOCK,
                "https://images.unsplash.com/photo-1670322196746-e8c6ea72ab90?auto=format&fit=max&w=1600&q=90");

        log.info("Seeded categories and sample products.");
    }

    private Category save(String name, String description, String slug) {
        return categoryRepository.save(new Category(name, description, slug));
    }

    private void product(String name, String description, Category category, String certification,
                          Availability availability, String imageUrl) {
        productRepository.save(new Product(name, description, category, imageUrl, certification, availability, null));
    }
}
