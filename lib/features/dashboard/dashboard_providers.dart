import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../data/models/summary.dart';
import '../../data/repositories/dashboard_repository.dart';

final dashboardRepositoryProvider = Provider<DashboardRepository>((ref) {
  return DashboardRepository();
});

final dashboardSummaryProvider = FutureProvider<DashboardSummary>((ref) {
  return ref.read(dashboardRepositoryProvider).fetchSummary();
});
