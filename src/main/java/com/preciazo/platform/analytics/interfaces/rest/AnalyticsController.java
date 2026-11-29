package com.preciazo.platform.analytics.interfaces.rest;

import com.preciazo.platform.merchant.application.internal.MerchantManagementService;
import com.preciazo.platform.merchant.infrastructure.persistence.jpa.entities.MerchantPromotionEntity;
import com.preciazo.platform.iam.interfaces.rest.security.MerchantPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;

@RestController
@RequestMapping(value = "/api/v1/analytics", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Analytics & Engagement", description = "Merchant dashboard metrics and platform engagement indicators")
public class AnalyticsController {
    private final MerchantManagementService merchantService;

    public AnalyticsController(MerchantManagementService merchantService) {
        this.merchantService = merchantService;
    }

    public record MerchantAnalyticsResource(
            String storeName,
            int totalInventoryItems,
            long availableItems,
            long outOfStockItems,
            int activePromotions,
            int totalPromotionConsults,
            Long pendingCommunityVerifications,
            int estimatedMonthlyVisits
    ) { }

    @GetMapping("/merchant-summary")
    @Operation(summary = "Get merchant analytics summary", description = "Aggregates inventory availability and promotion engagement for the caller’s store.")
    public MerchantAnalyticsResource getMerchantSummary(Principal principal) {
        String ownerEmail = MerchantPrincipal.requireOwnerEmail(principal);
        var store = merchantService.getStore(ownerEmail);
        var inv = merchantService.listInventory(ownerEmail);
        var promos = merchantService.listPromotions(ownerEmail);

        long available = inv.stream().filter(i -> "AVAILABLE".equals(i.getStatus())).count();
        long outOfStock = inv.size() - available;
        int activePromos = (int) promos.stream().filter(p -> "ACTIVE".equals(p.getStatus())).count();
        int totalConsults = promos.stream().mapToInt(MerchantPromotionEntity::getConsultsCount).sum();

        return new MerchantAnalyticsResource(
                store.getBusinessName(),
                inv.size(),
                available,
                outOfStock,
                activePromos,
                totalConsults,
                null,
                340 + totalConsults
        );
    }
}
