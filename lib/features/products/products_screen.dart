import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/theme/app_tokens.dart';
import '../../core/widgets/coming_soon.dart';
import '../../core/widgets/section_header.dart';
import '../../core/widgets/stat_card.dart';
import 'products_providers.dart';
import 'widgets/product_grid.dart';
import 'widgets/products_skeleton.dart';

class ProductsScreen extends ConsumerWidget {
  const ProductsScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final summary = ref.watch(productSummaryProvider);
    final products = ref.watch(productsProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Products'),
        centerTitle: true,
        actions: [
          IconButton(
            icon: const Icon(Icons.search),
            tooltip: 'Search products',
            onPressed: () => showComingSoon(context, 'Product search'),
          ),
          const SizedBox(width: AppSpacing.sm),
        ],
      ),
      body: summary.when(
        loading: () => const ProductsSkeleton(),
        error: (_, _) => const _ProductsError(),
        data: (data) {
          return ListView(
            padding: const EdgeInsets.all(AppSpacing.lg),
            children: [
              Row(
                children: [
                  Expanded(
                    child: StatCard(
                      label: 'In Stock',
                      value: '${data.inStock}',
                      icon: Icons.inventory_2,
                    ),
                  ),
                  const SizedBox(width: AppSpacing.md),
                  Expanded(
                    child: StatCard(
                      label: 'Low Stock',
                      value: '${data.lowStock}',
                      icon: Icons.warning_amber,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: AppSpacing.xl),
              const SectionHeader(title: 'Catalog'),
              const SizedBox(height: AppSpacing.md),
              products.when(
                loading: () => const Center(child: CircularProgressIndicator()),
                error: (_, _) => const SizedBox.shrink(),
                data: (list) => ProductGrid(products: list),
              ),
            ],
          );
        },
      ),
    );
  }
}

class _ProductsError extends ConsumerWidget {
  const _ProductsError();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final theme = Theme.of(context);
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(AppSpacing.xl),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            const Icon(Icons.error_outline, color: AppColors.coral, size: 40),
            const SizedBox(height: AppSpacing.md),
            Text(
              'Could not load products',
              style: theme.textTheme.bodyLarge?.copyWith(fontWeight: FontWeight.w600),
            ),
            const SizedBox(height: AppSpacing.md),
            TextButton(
              onPressed: () => ref.invalidate(productsProvider),
              child: const Text('Retry'),
            ),
          ],
        ),
      ),
    );
  }
}
