import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../data/models/sale.dart';
import '../../data/models/summary.dart';
import '../../data/repositories/sales_repository.dart';

final salesRepositoryProvider = Provider<SalesRepository>((ref) {
  return SalesRepository();
});

final salesSummaryProvider = FutureProvider<SalesSummary>((ref) {
  return ref.read(salesRepositoryProvider).fetchSummary();
});

final transactionsProvider = FutureProvider<List<Sale>>((ref) {
  return ref.read(salesRepositoryProvider).fetchTodaysTransactions();
});
