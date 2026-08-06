import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../data/models/product.dart';
import '../../data/models/summary.dart';
import '../../data/repositories/products_repository.dart';

final productsRepositoryProvider = Provider<ProductsRepository>((ref) {
  return ProductsRepository();
});

final productSummaryProvider = FutureProvider<ProductSummary>((ref) {
  return ref.read(productsRepositoryProvider).fetchSummary();
});

final productsProvider = FutureProvider<List<Product>>((ref) {
  return ref.read(productsRepositoryProvider).fetchProducts();
});
