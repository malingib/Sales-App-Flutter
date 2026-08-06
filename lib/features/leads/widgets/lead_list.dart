import 'package:flutter/material.dart';

import '../../../core/theme/app_tokens.dart';
import '../../../data/models/lead.dart';
import 'lead_item.dart';

class LeadList extends StatelessWidget {
  final List<Lead> leads;

  const LeadList({super.key, required this.leads});

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Container(
      decoration: BoxDecoration(
        color: theme.colorScheme.surface,
        borderRadius: BorderRadius.circular(AppRadius.md),
        border: Border.all(color: AppColors.borderLight),
      ),
      child: Column(
        children: [
          for (var i = 0; i < leads.length; i++) ...[
            if (i > 0) const Divider(height: 1),
            LeadItem(lead: leads[i]),
          ],
        ],
      ),
    );
  }
}
