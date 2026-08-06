class DashboardSummary {
  final double revenue;
  final double revenueChangePct;
  final int deals;
  final double avgDeal;

  const DashboardSummary({
    required this.revenue,
    required this.revenueChangePct,
    required this.deals,
    required this.avgDeal,
  });
}

class SalesSummary {
  final double monthToDate;
  final double monthChangePct;
  final double commissions;
  final double avgSale;

  const SalesSummary({
    required this.monthToDate,
    required this.monthChangePct,
    required this.commissions,
    required this.avgSale,
  });
}

class ProductSummary {
  final int inStock;
  final int lowStock;

  const ProductSummary({
    required this.inStock,
    required this.lowStock,
  });
}
