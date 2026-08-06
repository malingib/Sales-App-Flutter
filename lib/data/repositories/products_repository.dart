import 'package:flutter/material.dart';

import '../models/product.dart';
import '../models/summary.dart';

class ProductsRepository {
  Future<ProductSummary> fetchSummary() async {
    await Future<void>.delayed(const Duration(milliseconds: 600));
    return const ProductSummary(inStock: 86, lowStock: 3);
  }

  Future<List<Product>> fetchProducts() async {
    await Future<void>.delayed(const Duration(milliseconds: 600));
    return const [
      Product(
        id: 'p1',
        name: 'iPhone 15 Pro',
        price: 899,
        stock: 24,
        icon: Icons.phone_iphone,
      ),
      Product(
        id: 'p2',
        name: 'Galaxy S24',
        price: 799,
        stock: 3,
        icon: Icons.phone_android,
        lowStock: true,
      ),
      Product(
        id: 'p3',
        name: 'Buds Pro 2',
        price: 129,
        stock: 45,
        icon: Icons.headphones,
      ),
      Product(
        id: 'p4',
        name: 'Watch 9',
        price: 399,
        stock: 14,
        icon: Icons.watch,
      ),
    ];
  }
}
