package ir.platform.bootstrap.config;

import ir.platform.shared.kernel.i18n.Messages;

import ir.platform.catalog.application.CatalogService;
import ir.platform.catalog.contracts.dto.AddImageRequest;
import ir.platform.catalog.contracts.dto.BrandResponse;
import ir.platform.catalog.contracts.dto.CategoryResponse;
import ir.platform.catalog.contracts.dto.CreateBrandRequest;
import ir.platform.catalog.contracts.dto.CreateCategoryRequest;
import ir.platform.catalog.contracts.dto.CreateProductRequest;
import ir.platform.catalog.contracts.dto.CreateVariantRequest;
import ir.platform.catalog.contracts.dto.ProductDetail;
import ir.platform.inventory.application.InventoryService;
import ir.platform.inventory.contracts.dto.CreateStockItemRequest;
import ir.platform.inventory.contracts.dto.CreateWarehouseRequest;
import ir.platform.inventory.contracts.dto.StockItemResponse;
import ir.platform.inventory.contracts.dto.WarehouseResponse;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(prefix = "app.demo", name = "seed", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private static final String BRAND_SLUG = "local-brand";
    private static final String WAREHOUSE_NAME = Messages.get("demo.warehouse.name");

    private final CatalogService catalogService;
    private final InventoryService inventoryService;

    public DemoDataSeeder(CatalogService catalogService, InventoryService inventoryService) {
        this.catalogService = catalogService;
        this.inventoryService = inventoryService;
    }

    @Override
    public void run(ApplicationArguments args) {
        BrandResponse brand = ensureBrand();
        CategoryResponse mens = ensureCategory(Messages.get("demo.category.mens"), "mens", 1);
        CategoryResponse womens = ensureCategory(Messages.get("demo.category.womens"), "womens", 2);
        CategoryResponse kids = ensureCategory(Messages.get("demo.category.kids"), "kids", 3);
        WarehouseResponse warehouse = ensureWarehouse();

        seedProduct(mens, brand, Messages.get("demo.product.cottonTshirt.title"), "cotton-tshirt",
                Messages.get("demo.product.cottonTshirt.description"), "/gallery/look-08.jpg",
                "TSHIRT-BLK-M", Map.of("color", Messages.get("demo.color.black"), "size", "M"), "450000", warehouse);
        seedProduct(mens, brand, Messages.get("demo.product.menClassicTshirt.title"), "men-classic-tshirt",
                Messages.get("demo.product.menClassicTshirt.description"), "/gallery/look-08.jpg",
                "MEN-TSHIRT-M", Map.of("color", Messages.get("demo.color.lightBlue"), "size", "M"), "890000", warehouse);
        seedProduct(mens, brand, Messages.get("demo.product.mensShirt.title"), "mens-shirt",
                Messages.get("demo.product.mensShirt.description"), "/gallery/look-10.jpg",
                "MEN-SHIRT-M", Map.of("color", Messages.get("demo.color.white"), "size", "M"), "1290000", warehouse);
        seedProduct(mens, brand, Messages.get("demo.product.mensJeans.title"), "mens-jeans",
                Messages.get("demo.product.mensJeans.description"), "/gallery/look-11.jpg",
                "MEN-JEANS-32", Map.of("color", Messages.get("demo.color.blue"), "size", "32"), "1490000", warehouse);
        seedProduct(womens, brand, Messages.get("demo.product.womensBlouse.title"), "womens-blouse",
                Messages.get("demo.product.womensBlouse.description"), "/gallery/look-01.jpg",
                "WOMEN-BLOUSE-S", Map.of("color", Messages.get("demo.color.pink"), "size", "S"), "1190000", warehouse);
        seedProduct(womens, brand, Messages.get("demo.product.womensDress.title"), "womens-dress",
                Messages.get("demo.product.womensDress.description"), "/gallery/look-02.jpg",
                "WOMEN-DRESS-M", Map.of("color", Messages.get("demo.color.mustard"), "size", "M"), "1890000", warehouse);
        seedProduct(womens, brand, Messages.get("demo.product.womensCoat.title"), "womens-coat",
                Messages.get("demo.product.womensCoat.description"), "/gallery/look-03.jpg",
                "WOMEN-COAT-M", Map.of("color", Messages.get("demo.color.purple"), "size", "M"), "2490000", warehouse);
        seedProduct(kids, brand, Messages.get("demo.product.kidsTshirt.title"), "kids-tshirt",
                Messages.get("demo.product.kidsTshirt.description"), "/gallery/look-16.jpg",
                "KIDS-TSHIRT-6", Map.of("color", Messages.get("demo.color.orange"), "size", Messages.get("demo.size.6years")), "590000", warehouse);
        seedProduct(kids, brand, Messages.get("demo.product.kidsOverall.title"), "kids-overall",
                Messages.get("demo.product.kidsOverall.description"), "/gallery/look-17.jpg",
                "KIDS-OVERALL-4", Map.of("color", Messages.get("demo.color.blue"), "size", Messages.get("demo.size.4years")), "690000", warehouse);

        log.info("Demo data ready: categories=mens/womens/kids, warehouse={}", warehouse.name());
    }

    private CategoryResponse ensureCategory(String name, String slug, int order) {
        return catalogService.listCategories().stream()
                .filter(category -> slug.equals(category.slug()))
                .findFirst()
                .orElseGet(() -> catalogService.createCategory(new CreateCategoryRequest(null, name, slug, order)));
    }

    private BrandResponse ensureBrand() {
        return catalogService.listBrands().stream()
                .filter(brand -> BRAND_SLUG.equals(brand.slug()))
                .findFirst()
                .orElseGet(() -> catalogService.createBrand(new CreateBrandRequest(Messages.get("demo.brand.name"), BRAND_SLUG, null)));
    }

    private WarehouseResponse ensureWarehouse() {
        return inventoryService.listWarehouses().stream()
                .filter(warehouse -> WAREHOUSE_NAME.equals(warehouse.name()))
                .findFirst()
                .orElseGet(() -> inventoryService.createWarehouse(
                        new CreateWarehouseRequest(WAREHOUSE_NAME, Messages.get("demo.warehouse.city"), Messages.get("demo.warehouse.address"))));
    }

    private void seedProduct(CategoryResponse category,
                             BrandResponse brand,
                             String title,
                             String slug,
                             String description,
                             String imageUrl,
                             String sku,
                             Map<String, String> attributes,
                             String price,
                             WarehouseResponse warehouse) {
        ProductDetail product = existing(slug);
        if (product == null) {
            product = catalogService.createProduct(new CreateProductRequest(
                    category.id(), brand.id(), null, title, slug, description, "DRAFT"));
        }
        if (product.variants().isEmpty()) {
            catalogService.addVariant(product.id(), new CreateVariantRequest(
                    sku, attributes, new BigDecimal(price), "IRR"));
        }
        if (product.images().isEmpty()) {
            catalogService.addImage(product.id(), new AddImageRequest(imageUrl, 0, true));
        }
        product = catalogService.getById(product.id());
        if (!"PUBLISHED".equalsIgnoreCase(product.status())) {
            catalogService.publish(product.id());
        }
        ensureStockItem(warehouse, sku);
    }

    private ProductDetail existing(String slug) {
        try {
            return catalogService.getBySlug(slug);
        } catch (ResourceNotFoundException exception) {
            return null;
        }
    }

    private void ensureStockItem(WarehouseResponse warehouse, String sku) {
        List<StockItemResponse> existingItems = inventoryService.listStockItems(null, sku);
        if (!existingItems.isEmpty()) {
            return;
        }
        inventoryService.createStockItem(new CreateStockItemRequest(warehouse.id(), sku, 25, 5));
    }
}
