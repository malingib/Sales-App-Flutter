import '../models/summary.dart';

class DashboardRepository {
  Future<DashboardSummary> fetchSummary() async {
    await Future<void>.delayed(const Duration(milliseconds: 600));
    return const DashboardSummary(
      revenue: 1920,
      revenueChangePct: 12,
      deals: 3,
      avgDeal: 640,
    );
  }
}
