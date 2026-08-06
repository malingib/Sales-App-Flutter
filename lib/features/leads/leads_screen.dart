import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/theme/app_tokens.dart';
import '../../core/widgets/empty_state.dart';
import '../../core/widgets/section_header.dart';
import '../../core/widgets/stat_card.dart';
import '../../data/models/lead.dart';
import 'leads_providers.dart';
import 'widgets/filter_chips.dart';
import 'widgets/lead_list.dart';
import 'widgets/leads_widgets.dart';

class LeadsScreen extends ConsumerStatefulWidget {
  const LeadsScreen({super.key});

  @override
  ConsumerState<LeadsScreen> createState() => _LeadsScreenState();
}

class _LeadsScreenState extends ConsumerState<LeadsScreen> {
  int _filterIndex = 0;

  static const _filters = ['All', 'HOT', 'WARM', 'NEW', 'COLD'];

  void _addLead() {
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Theme.of(context).colorScheme.surface,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(AppRadius.md)),
      ),
      builder: (sheetContext) => const NewLeadSheet(),
    );
  }

  List<Lead> _filter(List<Lead> leads) {
    if (_filterIndex == 0) return leads;
    final filter = _filters[_filterIndex];
    return leads.where((l) => l.status.label == filter).toList();
  }

  @override
  Widget build(BuildContext context) {
    final leadsAsync = ref.watch(leadsProvider);

    return Scaffold(
      appBar: AppBar(title: const Text('Leads'), centerTitle: true),
      body: leadsAsync.when(
        loading: () => const LeadsSkeleton(),
        error: (_, _) => const _LeadsError(),
        data: (allLeads) {
          final filtered = _filter(allLeads);
          return ListView(
            padding: const EdgeInsets.all(AppSpacing.lg),
            children: [
              const Row(
                children: [
                  Expanded(child: StatCard(label: 'New Leads', value: '12', icon: Icons.person_add_alt)),
                  SizedBox(width: AppSpacing.md),
                  Expanded(child: StatCard(label: 'Open Pipeline', value: '\$24k', icon: Icons.track_changes)),
                ],
              ),
              const SizedBox(height: AppSpacing.xl),
              const SectionHeader(title: 'Lead Pipeline'),
              const SizedBox(height: AppSpacing.md),
              FilterChips(
                filters: _filters,
                selectedIndex: _filterIndex,
                onSelected: (i) => setState(() => _filterIndex = i),
              ),
              const SizedBox(height: AppSpacing.lg),
              LeadList(leads: filtered),
              if (filtered.isEmpty) ...[
                const SizedBox(height: AppSpacing.lg),
                EmptyState(
                  icon: Icons.person_off_outlined,
                  iconColor: AppColors.slate,
                  title: 'No ${_filters[_filterIndex]} leads',
                  message: 'Try another filter or add a new lead',
                ),
              ],
            ],
          );
        },
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _addLead,
        tooltip: 'Add lead',
        backgroundColor: AppColors.navyTeal,
        foregroundColor: AppColors.white,
        child: const Icon(Icons.add),
      ),
    );
  }
}

class _LeadsError extends ConsumerWidget {
  const _LeadsError();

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
              'Could not load leads',
              style: theme.textTheme.bodyLarge?.copyWith(fontWeight: FontWeight.w600),
            ),
            const SizedBox(height: AppSpacing.md),
            TextButton(
              onPressed: () => ref.invalidate(leadsProvider),
              child: const Text('Retry'),
            ),
          ],
        ),
      ),
    );
  }
}
