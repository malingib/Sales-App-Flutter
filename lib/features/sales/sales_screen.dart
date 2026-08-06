import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/theme/app_tokens.dart';
import '../../core/widgets/app_form_field.dart';
import '../../core/widgets/section_header.dart';
import '../../core/widgets/stat_card.dart';
import 'sales_providers.dart';
import 'widgets/hero_sale_summary.dart';
import 'widgets/sales_widgets.dart';
import 'widgets/transaction_list.dart';

class SalesScreen extends ConsumerWidget {
  const SalesScreen({super.key});

  void _showNewSale(BuildContext context) {
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Theme.of(context).colorScheme.surface,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(AppRadius.md)),
      ),
      builder: (sheetContext) => const NewSaleSheet(),
    );
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final summary = ref.watch(salesSummaryProvider);
    final transactions = ref.watch(transactionsProvider);

    return Scaffold(
      appBar: AppBar(title: const Text('Sales'), centerTitle: true),
      body: summary.when(
        loading: () => const SalesSkeleton(),
        error: (_, _) => const _SalesError(),
        data: (data) {
          return ListView(
            padding: const EdgeInsets.all(AppSpacing.lg),
            children: [
              HeroSaleSummary(
                value: '\$${data.monthToDate}',
                changeLabel: '${data.monthChangePct}% vs last month',
              ),
              const SizedBox(height: AppSpacing.md),
              Row(
                children: [
                  Expanded(
                    child: StatCard(
                      label: 'Commissions',
                      value: '\$${data.commissions}',
                      icon: Icons.percent,
                    ),
                  ),
                  const SizedBox(width: AppSpacing.md),
                  Expanded(
                    child: StatCard(
                      label: 'Avg Sale',
                      value: '\$${data.avgSale}',
                      icon: Icons.trending_up,
                    ),
                  ),
                ],
              ),
              const SizedBox(height: AppSpacing.xl),
              const SectionHeader(title: "Today's Transactions"),
              const SizedBox(height: AppSpacing.md),
              transactions.when(
                loading: () => const Center(child: CircularProgressIndicator()),
                error: (_, _) => const SizedBox.shrink(),
                data: (list) => TransactionList(transactions: list),
              ),
              const SizedBox(height: AppSpacing.lg),
              PrimaryButton(
                onPressed: () => _showNewSale(context),
                icon: Icons.add,
                label: 'New Sale',
              ),
            ],
          );
        },
      ),
    );
  }
}

class _SalesError extends ConsumerWidget {
  const _SalesError();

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
              'Could not load sales',
              style: theme.textTheme.bodyLarge?.copyWith(fontWeight: FontWeight.w600),
            ),
            const SizedBox(height: AppSpacing.md),
            TextButton(
              onPressed: () => ref.invalidate(salesSummaryProvider),
              child: const Text('Retry'),
            ),
          ],
        ),
      ),
    );
  }
}
