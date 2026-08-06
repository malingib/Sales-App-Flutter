import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/theme/app_tokens.dart';
import '../../core/widgets/coming_soon.dart';
import '../../core/widgets/section_header.dart';
import '../../core/widgets/stat_card.dart';
import '../../data/models/summary.dart';
import 'dashboard_providers.dart';
import 'widgets/dashboard_skeleton.dart';
import 'widgets/empty_notifications.dart';
import 'widgets/empty_transactions.dart';
import 'widgets/hero_revenue_card.dart';

class DashboardScreen extends ConsumerWidget {
  const DashboardScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final summary = ref.watch(dashboardSummaryProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Dashboard'),
        actions: [
          IconButton(
            icon: const Icon(Icons.notifications_outlined),
            tooltip: 'Notifications',
            onPressed: () => showComingSoon(context, 'Notifications'),
          ),
          const SizedBox(width: AppSpacing.sm),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () => ref.refresh(dashboardSummaryProvider.future),
        color: AppColors.navyTeal,
        child: summary.when(
          loading: () => const DashboardSkeleton(),
          error: (_, _) => const _DashboardError(),
          data: (data) => _DashboardContent(summary: data),
        ),
      ),
    );
  }
}

class _DashboardContent extends StatelessWidget {
  final DashboardSummary summary;

  const _DashboardContent({required this.summary});

  @override
  Widget build(BuildContext context) {
    return ListView(
      physics: const AlwaysScrollableScrollPhysics(),
      padding: const EdgeInsets.all(AppSpacing.lg),
      children: [
        const SectionHeader(title: 'Today'),
        const SizedBox(height: AppSpacing.md),
        HeroRevenueCard(
          value: '\$${summary.revenue}',
          changeLabel: '+${summary.revenueChangePct}% vs yesterday',
        ),
        const SizedBox(height: AppSpacing.md),
        Row(
          children: [
            Expanded(
              child: StatCard(
                label: 'Deals',
                value: '${summary.deals}',
                icon: Icons.shopping_bag_outlined,
              ),
            ),
            const SizedBox(width: AppSpacing.md),
            Expanded(
              child: StatCard(
                label: 'Avg Deal',
                value: '\$${summary.avgDeal}',
                icon: Icons.trending_up,
              ),
            ),
          ],
        ),
        const SizedBox(height: AppSpacing.xl),
        const SectionHeader(title: 'Recent Transactions'),
        const SizedBox(height: AppSpacing.md),
        const EmptyTransactions(),
        const SizedBox(height: AppSpacing.xl),
        const SectionHeader(title: 'Notifications'),
        const SizedBox(height: AppSpacing.md),
        const EmptyNotifications(),
      ],
    );
  }
}

class _DashboardError extends ConsumerWidget {
  const _DashboardError();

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
              'Could not load dashboard',
              style: theme.textTheme.bodyLarge?.copyWith(fontWeight: FontWeight.w600),
            ),
            const SizedBox(height: AppSpacing.md),
            TextButton(
              onPressed: () => ref.invalidate(dashboardSummaryProvider),
              child: const Text('Retry'),
            ),
          ],
        ),
      ),
    );
  }
}
